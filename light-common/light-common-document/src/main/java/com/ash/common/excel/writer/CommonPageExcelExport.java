package com.ash.common.excel.writer;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.excel.write.metadata.style.WriteCellStyle;
import com.alibaba.excel.write.metadata.style.WriteFont;
import com.alibaba.excel.write.style.HorizontalCellStyleStrategy;
import com.ash.common.excel.handler.TopTileHandler;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.VerticalAlignment;

import java.io.OutputStream;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * 分页导出默认实现
 * @author wuzw
 * @since 2025/12/8
 */
public class CommonPageExcelExport<T> implements PageExcelExport<T> {
    
    /**
     * 内容单元格样式
     */
    protected List<WriteCellStyle> contentWriteCellStyleList;
    
    /**
     * 表头样式
     */
    protected WriteCellStyle headerWriteCellStyle;
    
    /**
     * 写对象
     */
    private ExcelWriter excelWriter;
    
    /**
     * sheet 对象
     */
    private WriteSheet writeSheet;
    
    /**
     * 构造 ExcelWrite 和 WriteSheet 对象，之后数据都写入同一个 sheet 页对象中
     * @param out
     * @param sheetName sheet 页名称
     * @param topTitle 表头标题名称
     * @param headerClass
     * @param exprotUser
     */
    @Override
    public void build(OutputStream out, String sheetName, String topTitle, Class<T> headerClass, String exprotUser) {
        Field[] henderField = headerClass.getDeclaredFields();
        int colSize = 0; // 表头列数
        
        // 解决不是单元格的字段也计算为列数
        for (Field field : henderField) {
            if (field.isAnnotationPresent(ExcelProperty.class)) {
                colSize ++;
            }
        }
        
        // 构建除了固定表头的主副标题（主标题为第一行且只有一个）
        List<String> titles = new ArrayList<>();
        titles.add(topTitle);
        
        String subTitile = StrUtil.format("导出人：{}", exprotUser);
        titles.add(subTitile);
        
        // 判断sheet页标题是否为空
        if(StrUtil.isBlank(sheetName)) {
            sheetName = "sheet1";
        }
        
        // 表头样式
        if (this.headerWriteCellStyle == null) {
            this.headerWriteCellStyle = getFixedHeaderStyle();
        }
        
        // 内容样式
        if (CollectionUtil.isEmpty(this.contentWriteCellStyleList)) {
            this.contentWriteCellStyleList = new ArrayList<>();
            this.contentWriteCellStyleList.add(getCellConetentStyle());
        }
        
        /*
         * 先构建 ExcelWrite
         * 再构建 WriteSheet
         * 否则导致读取不到表头对象，导致数据写不进去
         */
        this.excelWriter = EasyExcel.write(out, headerClass)
                .registerWriteHandler(new TopTileHandler(titles, colSize)) // 注册标题控制
                .registerWriteHandler(new HorizontalCellStyleStrategy(this.headerWriteCellStyle, this.contentWriteCellStyleList))
                .relativeHeadRowIndex(titles.size()) // 固定表头开始的行下标
                .build();
        
        this.writeSheet = EasyExcel.writerSheet(sheetName)
                .build();
    }
    
    /**
     * 执行导出，通过 ExcelWrite 对象写到 WriteSheet 中
     * @param datas
     */
    @Override
    public void export(List<T> datas) {
        this.excelWriter.write(datas, this.writeSheet);
    }
    
    /**
     * 清除 ExcelWrite 数据
     */
    @Override
    public void finish() {
        this.excelWriter.finish();
    }
    
    /**
     * 获取固定表头样式
     * @return
     */
    private WriteCellStyle getFixedHeaderStyle() {
        // 表头样式
        WriteCellStyle headCellStyle = new WriteCellStyle();
        //headCellStyle.setFillForegroundColor(IndexedColors.WHITE.getIndex()); // 背景颜色
        headCellStyle.setFillPatternType(FillPatternType.NO_FILL); // 不填充颜色
        
        WriteFont headFont = new WriteFont();
        headFont.setBold(true);
        headFont.setFontHeightInPoints((short)10);
        headFont.setFontName("Times New Roman");
        headCellStyle.setWriteFont(headFont);
        
        return headCellStyle;
    }
    
    /**
     * 获取内容样式
     * @return
     */
    private WriteCellStyle getCellConetentStyle() {
        WriteCellStyle contentCellStyle = new WriteCellStyle();
        contentCellStyle.setFillForegroundColor(IndexedColors.WHITE.getIndex()); // // 背景色
        contentCellStyle.setHorizontalAlignment(HorizontalAlignment.LEFT);
        contentCellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        contentCellStyle.setBorderTop(BorderStyle.THIN);
        contentCellStyle.setBorderBottom(BorderStyle.THIN);
        contentCellStyle.setBorderLeft(BorderStyle.THIN);
        contentCellStyle.setBorderRight(BorderStyle.THIN);
        contentCellStyle.setWrapped(true); // 自动换行
        
        // 字体大小
        WriteFont contentFont = new WriteFont();
        contentFont.setFontHeightInPoints((short)11);
        contentFont.setFontName("方正仿宋_GBK");
        contentCellStyle.setWriteFont(contentFont);
        
        return contentCellStyle;
    }
    
    /**
     * 设置单元格内容样式
     * @param contentWriteCellStyleList
     */
    public void setContentWriteCellStyleList(List<WriteCellStyle> contentWriteCellStyleList) {
        this.contentWriteCellStyleList = contentWriteCellStyleList;
    }
    
    /**
     * 设置表头单元格样式
     * @param headerWriteCellStyle
     */
    public void setHeaderWriteCellStyle(WriteCellStyle headerWriteCellStyle) {
        this.headerWriteCellStyle = headerWriteCellStyle;
    }
}
