package com.ash.common.excel.writer;

import com.ash.common.core.domain.login.LoginUser;

import java.io.OutputStream;
import java.util.List;

/**
 * Excel 导出接口
 * @author wuzw
 * @since 2025/2/19
 */
public interface ExcelExport {
    
    /**
     * 执行导出excel
     * @param out 输出流
     * @param sheetName sheet名称
     * @param topTitle 主标题名
     * @param datas 数据集合
     * @param headerClass 表头对象
     * @param loginUser 登录用户
     * @param <T>
     */
    <T> void export(OutputStream out, String sheetName, String topTitle, List<T> datas, Class<T> headerClass, LoginUser loginUser);
}
