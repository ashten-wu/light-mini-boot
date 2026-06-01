package com.ash.common.excel.writer;

import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.write.metadata.style.WriteCellStyle;
import com.alibaba.excel.write.metadata.style.WriteFont;
import com.alibaba.excel.write.style.HorizontalCellStyleStrategy;
import com.ash.common.core.domain.login.LoginUser;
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
 * 默认导出excel 实现
 * @author wuzw
 * @since 2025/2/19
 */
public class CommonExcelExport implements ExcelExport {
    
    /**
     * 执行导出
     * @param out 输出流
     * @param sheetName sheet名称
     * @param topTitle 主标题名
     * @param datas 数据集合
     * @param headerClass 表头对象
     * @param loginUser 登录用户
     * @param <T>
     */
    @Override
    public <T> void export(OutputStream out, String sheetName, String topTitle, List<T> datas, Class<T> headerClass, LoginUser loginUser) {
        Field[] henderField = headerClass.getDeclaredFields();
        int colSize = 0; // 表头列数
        
        for (Field field : henderField) {
            // 统计excel 列数
            if(field.isAnnotationPresent(ExcelProperty.class)) {
                colSize++;
            }
        }
        
        // 构建除了固定表头的主副标题（主标题为第一行且只有一个）
        List<String> titles = new ArrayList<>();
        titles.add(topTitle);
        
        String exprotUser = "";
        if(loginUser != null) {
            exprotUser = loginUser.getUserName(); // 导出人为当前用户
        }
        String subTitile = StrUtil.format("导出人：{}", exprotUser);
        titles.add(subTitile);
        
        // 判断sheet页标题是否为空
        if(StrUtil.isBlank(sheetName)) {
            sheetName = "sheet1";
        }
        
        // 判断表格数据是否为空
        if(datas == null) {
            datas = new ArrayList<>(); // 为空即创建模板
        }
        
        // 执行导出
        EasyExcel.write(out, headerClass)
                .sheet(sheetName)
                .registerWriteHandler(new TopTileHandler(titles, colSize)) // 注册标题控制
                .registerWriteHandler(new HorizontalCellStyleStrategy(getFixedHeaderStyle(), getCellConetentStyle())) // 注册固定表头和内容样式
                .relativeHeadRowIndex(titles.size()) // 固定表头开始的行下标
                .doWrite(datas);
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
}
