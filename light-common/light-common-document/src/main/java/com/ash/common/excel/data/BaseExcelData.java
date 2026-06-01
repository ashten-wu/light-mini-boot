package com.ash.common.excel.data;

import com.alibaba.excel.annotation.ExcelIgnore;
import lombok.Data;

/**
 * 基础 excel数据
 * @author wuzw
 * @since 2025/2/21
 */
@Data
public class BaseExcelData {
    
    /**
     * 行号
     */
    @ExcelIgnore
    private Integer rowIndex;
}
