package com.ash.common.excel.result;

import java.util.List;

/**
 * excel 导入结果
 * <P>包括解析的数据和解析错误信息</P>
 * @author wuzw
 * @since 2025/2/19
 */
public interface ExcelResult<T> {
    
    /**
     * 获取excel数据列表
     */
    List<T> getList();
    
    /**
     * 获取导入错误信息列表
     */
    List<ExcelErrorMsg> getErrorList();
    
    /**
     * 获取导入回执
     */
    String getAnalysis();
}
