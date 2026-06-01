package com.ash.common.excel.validation;

import com.alibaba.excel.context.AnalysisContext;

/**
 * excel 数据校验接口
 * @author wuzw
 * @since 2025/2/19
 */
public interface ExcelValidater {
    
    /**
     * 对数据进行校验，校验不同过抛出异常
     * <p>实现时必须抛出 </p>
     * @param obj excel 数据
     * @param <T> 数据类型
     */
    <T> void validate(T obj, AnalysisContext analysisContext);
}
