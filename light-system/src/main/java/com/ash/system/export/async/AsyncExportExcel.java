package com.ash.system.export.async;

import com.ash.common.core.domain.Progress;
import com.ash.common.mybatis.page.PageQuery;

import javax.servlet.http.HttpServletResponse;

/**
 * 异步导出接口
 * @author wuzw
 * @since 2025/12/11
 */
public interface AsyncExportExcel<Q extends PageQuery> {
    /**
     * 正在执行导出
     */
    public final String RUNNING_FLAG = "running";
    
    /**
     * 导出完成
     */
    public final String FINISH_FLAG = "finish";
    
    /**
     * 导出失败
     */
    public final String FIAL_FLAG = "fail";
    
    /**
     * 异步导出
     * @param query
     * @return
     */
    String asyncExport(Q query);
    
    /**
     * 获取进度信息
     * @param taskId
     * @return
     */
    Progress getProgress(String taskId);
    
    /**
     * 下载excel
     * @param response
     * @param taskId
     * @throws Exception
     */
    void downLoadExcel(HttpServletResponse response, String taskId) throws Exception;
}
