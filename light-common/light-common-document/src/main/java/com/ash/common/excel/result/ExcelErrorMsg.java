package com.ash.common.excel.result;

import lombok.Data;

/**
 * Excel 导入错误信息
 * @author wuzw
 * @since 2025/2/19
 */
@Data
public class ExcelErrorMsg {
    
    /**
     * 行号
     */
    private Integer lineNum;
    
    /**
     * 出问题列名
     */
    private String colName;
    
    /**
     * 出问题列值
     */
    private String colValue;
    
    /**
     * 问题原因
     */
    private String reason;
}
