package com.ash.common.excel.listener;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.enums.CellDataTypeEnum;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.excel.exception.ExcelDataConvertException;
import com.alibaba.excel.metadata.data.CellData;
import com.ash.common.excel.data.BaseExcelData;
import com.ash.common.excel.result.CommonExcelResult;
import com.ash.common.excel.result.ExcelErrorMsg;
import com.ash.common.excel.result.ExcelResult;
import com.ash.common.excel.validation.ExcelValidater;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;

/**
 * 默认 Excel 导入监听器
 * @author wuzw
 * @since 2025/2/10
 */
@Slf4j
public class CommonExcelListener<T extends BaseExcelData> extends AnalysisEventListener<T> implements ExcelListener<T> {
    
    /**
     * 是否校验，默认不校验
     */
    private Boolean isValidate = Boolean.FALSE;
    
    /**
     * 校验者
     */
    private ExcelValidater validater;
    
    /**
     * 导入的数据
     */
    private ExcelResult<T> result;
    
    /**
     * excel 表头数据
     */
    private Map<Integer, String> headMap;
    
    /**
     * 初始化监听器
     */
    public CommonExcelListener() {
        this.result = new CommonExcelResult<>();
    }
    
    /**
     * 初始化监听器
     * @param isValidate 是否校验数据
     * @param validater 校验器
     */
    public CommonExcelListener(Boolean isValidate, ExcelValidater validater) {
        this.isValidate = isValidate; // 是否校验
        this.validater = validater; // 校验器
        this.result = new CommonExcelResult<>();
    }
    
    /**
     * 解析数据
     * @param t
     * @param analysisContext
     */
    @Override
    public void invoke(T t, AnalysisContext analysisContext) {
        // 判断是否校验数据
        if(isValidate && validater != null) {
            validater.validate(t, analysisContext);
        }
        
        // 设置行号
        int rowIndex = analysisContext.readRowHolder().getRowIndex() + 1;
        t.setRowIndex(rowIndex);
        
        // 保存数据
        List<T> list = this.result.getList();
        list.add(t);
    }
    
    /**
     * 解析表头数据
     * @param headMap
     * @param context
     */
    @Override
    public void invokeHeadMap(Map<Integer, String> headMap, AnalysisContext context) {
        this.headMap = headMap;
    }
    
    /**
     * 异常处理
     * @param exception
     * @param context
     * @throws Exception
     */
    @Override
    public void onException(Exception exception, AnalysisContext context) throws Exception {
        // 处理解析异常
        if (exception instanceof ExcelDataConvertException) {
            ExcelDataConvertException excelDataConvertException = (ExcelDataConvertException) exception;
            
            // 如果是某一个单元格的转换异常 能获取到具体行号
            Integer rowIndex = excelDataConvertException.getRowIndex();
            Integer columnIndex = excelDataConvertException.getColumnIndex();
            CellData<?> cellData = excelDataConvertException.getCellData();
            Object colValue = null;
            String message = null;
            if (cellData != null) {
                if (cellData.getType() != null) {
                    if (cellData.getType().equals(CellDataTypeEnum.STRING)) {
                        colValue = cellData.getStringValue();
                    } else if (cellData.getType().equals(CellDataTypeEnum.NUMBER)) {
                        colValue = cellData.getNumberValue();
                    }
                }
            }
            Throwable cause = excelDataConvertException.getCause();
            if (cause != null) {
                message = cause.getMessage();
            } else {
                message = excelDataConvertException.getMessage();
            }
            
            // 组装错误信息
            ExcelErrorMsg errorMsg = new ExcelErrorMsg();
            errorMsg.setLineNum(rowIndex + 1);
            if (colValue != null) {
                errorMsg.setColValue(String.valueOf(colValue));
            }
            errorMsg.setColName(headMap.get(columnIndex));
            errorMsg.setReason(message);
            
            this.result.getErrorList().add(errorMsg); // 保存到错误结果集中
        } else {
            throw exception;
        }
    }
    
    /**
     * 解析完成后处理
     * @param analysisContext
     */
    @Override
    public void doAfterAllAnalysed(AnalysisContext analysisContext) {
        log.debug("解析完成");
    }
    
    /**
     * 设置校验者
     * @param validater
     */
    public void setValidater(ExcelValidater validater) {
        this.validater = validater;
    }
    
    /**
     * 获取导入结果
     * @return
     */
    public ExcelResult<T> getExcelResult() {
        return result;
    }
    
    /**
     * 获取导入数据
     * @return
     */
    public List<T> getDatas() {
        return this.result.getList();
    }
    
    /**
     * 获取导入错误信息列表
     * @return
     */
    public List<ExcelErrorMsg> getErroMsgList() {
        return this.result.getErrorList();
    }
    
    /**
     * 获取表头数据
     * @return
     */
    public Map<Integer, String> getHeadMap() {
        return headMap;
    }
}
