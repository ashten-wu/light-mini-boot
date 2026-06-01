package com.ash.common.excel.writer;

import com.ash.common.core.domain.login.LoginUser;

import java.io.OutputStream;
import java.util.List;

/**
 * 默认的根据模板导出excel
 * @author wuzw
 * @since 2025/6/10
 */
public class CommonTemplateExcelExport implements ExcelExport {
    
    private final String TEMPLATE_PATH = "defalut_template.xlsx";
    
    @Override
    public <T> void export(OutputStream out, String sheetName, String topTitle, List<T> datas, Class<T> headerClass, LoginUser loginUser) {
    
    }
}
