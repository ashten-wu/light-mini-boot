package com.ash.common.excel.exception;


import com.ash.common.excel.result.ExcelErrorMsg;

/**
 * excel 数据校验异常类
 * @author wuzw
 * @since 2025/2/19
 */
public class ExcelValidationException extends RuntimeException{
    
    private static final long serialVersionUID = -7440089678222569906L;
    
    private final ExcelErrorMsg excelErrorMsg;
    
    /**
     * excel 数据校验异常类
     * @param excelErrorMsg excel 数据校验异常信息
     */
    public ExcelValidationException(ExcelErrorMsg excelErrorMsg) {
        super("excel 数据校验异常：" + excelErrorMsg.getReason());
        this.excelErrorMsg = excelErrorMsg;
    }
    
    /**
     * 获取数据校验异常信息对象
     * @return
     */
    public ExcelErrorMsg getExcelErrorMsg() {
        return excelErrorMsg;
    }
}
