package com.ash.common.excel.listener;


import com.ash.common.excel.result.ExcelErrorMsg;
import com.ash.common.excel.result.ExcelResult;

import java.util.List;

/**
 * excel 导入监听器接口
 * @author wuzw
 * @since 2025/2/19
 */
public interface ExcelListener<T> {
    
    /**
     * 获取导入结果
     * @return
     */
    ExcelResult<T> getExcelResult();
    
    /**
     * 获取导入报错信息
     * @return
     */
    List<ExcelErrorMsg> getErroMsgList();
}
