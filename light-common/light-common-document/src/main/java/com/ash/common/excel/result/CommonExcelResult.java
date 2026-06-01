package com.ash.common.excel.result;

import cn.hutool.core.util.StrUtil;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * 默认excel返回对象
 * @author wuzw
 */
public class CommonExcelResult<T> implements ExcelResult<T> {

    /**
     * 数据对象list
     */
    @Setter
    private List<T> list;

    /**
     * 错误信息列表
     */
    @Setter
    private List<ExcelErrorMsg> errorList;
    
    /**
     * 初始化excel返回对象
     */
    public CommonExcelResult() {
        this.list = new ArrayList<>();
        this.errorList = new ArrayList<>();
    }
    
    /**
     * 初始化excel返回对象
     * @param list 数据列表
     * @param errorList 导入错误信息列表
     */
    public CommonExcelResult(List<T> list, List<ExcelErrorMsg> errorList) {
        this.list = list;
        this.errorList = errorList;
    }
    
    /**
     * 初始化excel返回对象
     * @param excelResult 另一个excel返回对象
     */
    public CommonExcelResult(ExcelResult<T> excelResult) {
        this.list = excelResult.getList();
        this.errorList = excelResult.getErrorList();
    }
    
    /**
     * 获取导入数据列表
     * @return
     */
    @Override
    public List<T> getList() {
        return list;
    }
    
    /**
     * 获取导入错误信息列表
     * @return
     */
    @Override
    public List<ExcelErrorMsg> getErrorList() {
        return errorList;
    }

    /**
     * 获取导入回执
     *
     * @return 导入回执
     */
    @Override
    public String getAnalysis() {
        int successCount = list.size();
        int errorCount = errorList.size();
        if (successCount == 0) {
            return "读取失败，未解析到数据";
        } else {
            if (errorCount == 0) {
                return StrUtil.format("恭喜您，全部读取成功！共{}条", successCount);
            } else {
                return "";
            }
        }
    }
}
