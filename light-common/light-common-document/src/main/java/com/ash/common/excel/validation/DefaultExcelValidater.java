package com.ash.common.excel.validation;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.exception.ExcelDataConvertException;
import com.alibaba.excel.metadata.data.CellData;
import com.ash.common.core.annotation.ExcelNotNullColumn;
import com.ash.common.excel.enums.ExlImportErrorEnum;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.Field;

/**
 * 默认的 excel 校验器
 * @author wuzw
 * @since 2025/2/19
 */
@Slf4j
public class DefaultExcelValidater implements ExcelValidater{
    
    /**
     * 校验数据
     * @param obj excel 数据
     * @param <T>
     */
    @Override
    public <T> void validate(T obj, AnalysisContext analysisContext) {
        //根据注解判断指定字段是否为null
        Field[] fields = obj.getClass().getDeclaredFields();
        for (Field field : fields) {
            ExcelNotNullColumn notNullColumn = field.getAnnotation(ExcelNotNullColumn.class);
            if (notNullColumn != null) {
                field.setAccessible(true);
                ExcelProperty excelProperty = field.getAnnotation(ExcelProperty.class);
                try {
                    if (field.get(obj) == null) {
                        int columnIndex = excelProperty.index();
                        int rowIndex = analysisContext.readRowHolder().getRowIndex() + 1;
                        
                        // 抛出 ExcelDataConvertException 异常后，监听器在 onException 方法中捕获
                        throw new ExcelDataConvertException(
                                rowIndex,
                                columnIndex,
                                new CellData(),
                                null,
                                ExlImportErrorEnum.FIELD_EMPTY.getLabel()
                        );
                    }
                } catch (IllegalAccessException e) {
                    log.error(e.getMessage(), e);
                }
            }
        }
    }
}
