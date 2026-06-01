package com.ash.system.util;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.ash.common.core.config.properties.LightProperties;
import com.ash.common.core.domain.Progress;
import com.ash.common.core.exception.TipException;
import com.ash.common.redis.RedisCache;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.FileInputStream;
import java.net.URLEncoder;
import java.util.concurrent.TimeUnit;

/**
 * 异步导出excel工具类
 * @author wuzw
 * @since 2025/12/11
 */
@Component
@Slf4j
public class AsyncExportExcelUtil {
    
    @Autowired
    private RedisCache redisCache; // redis 工具类
    
    /**
     * 删除execel 文件和任务信息
     * @param taskId
     * @param dirPath 存储导出文件的路径
     */
    public void deleteExcelDir(String taskId, String dirPath) {
        FileUtil.del(dirPath);
        
        // 删除任务信息
        // TODO: 最好用一个表来存储异步导出文件的路径信息，防止系统崩溃定时线程没有删除导出的临时文件
    }
    
    /**
     * 保存进度信息
     * @param percentage 进度百分比
     * @param log 日志信息
     * @param resultKey 存储结果的 redis key
     */
    public void saveProgress(Progress progress, Integer percentage, String log, String RESULT_KEY) {
        if (progress == null) {
            return;
        }
        String resultKey = StrUtil.format(RESULT_KEY, progress.getTaskId()); // redis 中存储结果的 key
        if (percentage != null) {
            progress.setPercentage(percentage);
        }
        
        if (StrUtil.isNotBlank(log)) {
            progress.addLog(log);
        }
        redisCache.set(resultKey, JSONUtil.toJsonStr(progress), 30, TimeUnit.MINUTES);
    }
    
    /**
     * 保存完成状态的进度信息
     * @param progress
     * @param log
     * @param resultKey
     */
    public void saveCompleteProgress(Progress progress, String log, String status, String RESULT_KEY) {
        if (progress == null) {
            return;
        }
        String resultKey = StrUtil.format(RESULT_KEY, progress.getTaskId()); // redis 中存储结果的 key
        progress.setStatus(status);
        progress.setPercentage(100);
        progress.addLog(log);
        redisCache.set(resultKey, JSONUtil.toJsonStr(progress), 30, TimeUnit.MINUTES);
    }
    
    /**
     * 获取状态信息
     * @param taskId
     * @return
     */
    public Progress getProgress(String taskId, String RESULT_KEY, String FINISH_FLAG, String FIAL_FLAG) {
        String resultKey = StrUtil.format(RESULT_KEY, taskId);
        
        if (redisCache.hasKey(resultKey)) {
            Progress progress = JSONUtil.toBean((String) redisCache.get(resultKey), Progress.class);
            
            String status = progress.getStatus();
            if (StrUtil.equals(status, FINISH_FLAG) || StrUtil.equals(status, FIAL_FLAG)) {
                // 如果处于完成状态的删除缓存
                redisCache.delete(resultKey);
            }
            return progress;
        } else {
            throw new TipException("任务超时或者不存在");
        }
    }
    
    /**
     * 下载文件
     * @param response
     * @param filePath
     * @throws Exception
     */
    public void downLoadExcel(HttpServletResponse response, String filePath) throws Exception {
        if (FileUtil.exist(filePath)) {
            String fileName = FileUtil.getName(filePath);
            fileName = URLEncoder.encode(fileName, "UTF-8");
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment;filename=\"" + fileName + "\"");
            response.setHeader("Access-Control-Expose-Headers", "Content-Disposition");
            
            ServletOutputStream out = response.getOutputStream();
            try {
                FileInputStream in = new FileInputStream(filePath);
                try {
                    byte[] bytes = new byte[1024];
                    int len = 0;
                    while ((len = in.read(bytes)) != -1) {
                        out.write(bytes, 0, len);
                    }
                    out.flush();
                } finally {
                    in.close();
                }
            } finally {
                out.close();
            }
        } else {
            throw new TipException("文件已过期");
        }
    }
}
