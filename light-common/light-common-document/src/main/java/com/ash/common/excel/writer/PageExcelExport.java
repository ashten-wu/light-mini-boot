package com.ash.common.excel.writer;

import java.io.OutputStream;
import java.util.List;

/**
 * 分页导出接口
 * @author wuzw
 * @since 2025/12/8
 */
public interface PageExcelExport<T> {
    /**
     * 构建 excel 写对象
     * @param out
     * @param sheetName
     * @param topTitle
     * @param headerClass
     * @param <T>
     */
    public void build(OutputStream out, String sheetName, String topTitle, Class<T> headerClass, String exprotUser);
    
    /**
     * 执行导出
     * @param out
     * @param sheetName
     * @param topTitle
     * @param excelWriter
     * @param headerClass
     * @param <T>
     */
    public void export(List<T> datas);
    
    /**
     * 结束后清除
     */
    public void finish();
}
