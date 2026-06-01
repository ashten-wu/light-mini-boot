package com.ash.system.export.async;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.ash.common.core.config.properties.LightProperties;
import com.ash.common.core.domain.Progress;
import com.ash.common.excel.writer.CommonPageExcelExport;
import com.ash.common.mybatis.page.PageData;
import com.ash.common.satoken.domain.LoginHelper;
import com.ash.system.export.execel.UserExcel;
import com.ash.system.pojo.query.UserQuery;
import com.ash.system.pojo.vo.UserVO;
import com.ash.system.service.UserService;
import com.ash.system.util.AsyncExportExcelUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.task.TaskExecutor;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * 用户数据导出实现类
 * @author wuzw
 * @since 2025/12/11
 */
@Component
@Slf4j
public class UserExportExcel implements AsyncExportExcel<UserQuery> {
    
    /**
     * 导出结果的路径key:ageExcel:result:{taskID}
     */
    private final String RESULT_KEY = "userex:result:{}";
    
    private final String EXPORT_FILE_NAME = "用户数据.xlsx";
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private AsyncExportExcelUtil asyncExportExcelUtil;
    
    @Autowired
    private TaskExecutor taskExecutor;
    
    @Autowired
    private LightProperties lightProperties;
    
    /**
     * 执行异步导出
     * @param query
     * @return 返回线程ID
     */
    @Override
    public String asyncExport(UserQuery query) {
        // 导出任务的ID
        String taskId = IdUtil.getSnowflakeNextIdStr();
        
        // 创建临时文件夹来存储导出的文件
        String tempDirPath = lightProperties.getUpload().getDir() + File.separator + "exceltemp" + File.separator + taskId;
        FileUtil.mkdir(tempDirPath);
        try {
            // 创建临时文件
            String tempFile = tempDirPath + File.separator + EXPORT_FILE_NAME;
            FileUtil.touch(tempFile);
            
            String username = LoginHelper.getUsername();
            
            // 创建进度对象
            Progress progress = new Progress();
            progress.setTaskId(taskId);
            progress.setStatus(RUNNING_FLAG);
            asyncExportExcelUtil.saveProgress(progress, 1, "开始导出", RESULT_KEY);
            
            // 异步执行导出
            taskExecutor.execute(() -> {
                try {
                    long startTime = System.currentTimeMillis();
                    
                    // 执行导出
                    exportExcel(query, tempFile, tempDirPath, taskId, username, progress);
                    
                    long endTime = System.currentTimeMillis();
                    
                    // 记录进度
                    asyncExportExcelUtil.saveCompleteProgress(progress, StrUtil.format("导出完成，共耗时：{}ms", endTime - startTime), FINISH_FLAG, RESULT_KEY);
                } catch (Exception e) {
                    log.error("导出报错：", e);
                    
                    // 记录进度
                    asyncExportExcelUtil.saveCompleteProgress(progress, StrUtil.format("导出失败：{}", e.getMessage()), FIAL_FLAG, RESULT_KEY);
                    asyncExportExcelUtil.deleteExcelDir(taskId, tempDirPath);
                }
            });
        } catch (Exception e){
            log.error("导出报错：", e);
            asyncExportExcelUtil.deleteExcelDir(taskId, tempDirPath);
        }
        
        // 返回唯一的任务ID
        return taskId;
    }
    
    /**
     * 执行分页导出
     * @param query 查询参数
     * @param filePath 导出文件路径
     * @param tempDirPath 导出文件夹路径
     * @param taskId 线程ID
     * @param exprotUser 导出用户名称
     * @param progress 进度条对象
     * @throws Exception
     */
    private void exportExcel(UserQuery query, String filePath, String tempDirPath, String taskId, String exprotUser, Progress progress) throws Exception {
        FileOutputStream out = new FileOutputStream(filePath);
        try {
            CommonPageExcelExport<UserExcel> pageExcelExport = new CommonPageExcelExport<>();
            pageExcelExport.build(out, "用户数据", "用户数据", UserExcel.class, exprotUser);
            try {
                // 查询导出的总数
                long total = userService.count(userService.handleQueryWrapper(query));
                if (total > 0) {
                    int pageSize = 2000; // 每页数目
                    int pageCount = (int) (total + pageSize - 1) / pageSize; // 一共要进度多少次查询
                    
                    // 导出进度记录
                    String message = StrUtil.format("一共查询{}条数据，开始分页导出，每页{}条数据，共{}页", total, pageSize, pageCount);
                    asyncExportExcelUtil.saveProgress(progress, 9, message, RESULT_KEY);
                    
                    // 计算每页的进度增量
                    int pageProgressIncrement = Math.max(1, (80 / pageCount)); // 每页进度增量，预留20%给最后的处理
                    
                    // 进行多次分页查询导出
                    for (int i = 1; i <= pageCount; i++) {
                        message = StrUtil.format("第{}页开始查询", i);
                        asyncExportExcelUtil.saveProgress(progress, null, message, RESULT_KEY);
                        
                        long startTime = System.currentTimeMillis();
                        
                        // 分页导出
                        query.setCurPage(i);
                        query.setPageSize(pageSize);
                        PageData<UserVO> pageData = userService.page(query);
                        List<UserExcel> excelDatas = BeanUtil.copyToList(pageData.getList(), UserExcel.class);
                        
                        long endTime = System.currentTimeMillis();
                        message = StrUtil.format("第{}页查询完成，耗时{}ms", i, endTime - startTime);
                        asyncExportExcelUtil.saveProgress(progress, null, message, RESULT_KEY);
                        
                        message = StrUtil.format("第{}页写入 excel", i);
                        asyncExportExcelUtil.saveProgress(progress, null, message, RESULT_KEY);
                        startTime = System.currentTimeMillis();
                        
                        // 写入 Excel
                        pageExcelExport.export(excelDatas);
                        
                        endTime = System.currentTimeMillis();
                        message = StrUtil.format("第{}页写入完成，耗时{}ms", i, endTime - startTime);
                        
                        // 计算当前页的进度百分比
                        int currentPageProgress = Math.min(89, 9 + (i * pageProgressIncrement));
                        asyncExportExcelUtil.saveProgress(progress, currentPageProgress, message, RESULT_KEY);
                    }
                } else {
                    asyncExportExcelUtil.saveProgress(progress, 50, "无数据", RESULT_KEY);
                    
                    // 导出空数据的 excel
                    pageExcelExport.export(new ArrayList<>());
                }
            } finally {
                pageExcelExport.finish(); // 释放资源
            }
        } finally {
            out.close(); // 释放资源
            
            // 加入定时任务删除文件，6分钟后执行删除
            ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);
            scheduler.schedule(() -> {
                try {
                    // 删除文件夹
                    asyncExportExcelUtil.deleteExcelDir(taskId, tempDirPath);
                } catch (Exception e) {
                    log.error("删除文件失败：", e);
                }
            }, 6, TimeUnit.MINUTES);
        }
    }
    
    /**
     * 根据线程ID，获取进度信息
     * @param taskId
     * @return
     */
    @Override
    public Progress getProgress(String taskId) {
        return asyncExportExcelUtil.getProgress(taskId, RESULT_KEY, FINISH_FLAG, FIAL_FLAG);
    }
    
    /**
     * 根据线程ID下载导出的文件
     * @param response
     * @param taskId
     * @throws Exception
     */
    @Override
    public void downLoadExcel(HttpServletResponse response, String taskId) throws Exception {
        String filePath = lightProperties.getUpload().getDir() + File.separator + "exceltemp" +
                File.separator + taskId + File.separator + EXPORT_FILE_NAME;
        asyncExportExcelUtil.downLoadExcel(response, filePath);
    }
}
