package com.ash.common.excel.handler;

import com.alibaba.excel.write.handler.SheetWriteHandler;
import com.alibaba.excel.write.metadata.holder.WriteSheetHolder;
import com.alibaba.excel.write.metadata.holder.WriteWorkbookHolder;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;

import java.util.List;

/**
 * 默认主标题样式控制
 * @author wuzw
 * @since 2025/2/19
 */
public class TopTileHandler implements SheetWriteHandler {
    
    /**
     * 所有标题
     */
    private final List<String> titles;
    
    /**
     * 标题合并列数
     */
    private final int mergeColSize;
    
    /**
     * 主标题样式
     */
    private CellStyle mainTitleStyle;
    
    /**
     * 副标题样式
     */
    private CellStyle subTitleStyle;
    
    public TopTileHandler(List<String> titles, int mergeColSize) {
        this.titles = titles;
        this.mergeColSize = mergeColSize;
    }
    
    
    /**
     * 构建标题
     * @param writeWorkbookHolder
     * @param writeSheetHolder
     */
    @Override
    public void afterSheetCreate(WriteWorkbookHolder writeWorkbookHolder, WriteSheetHolder writeSheetHolder) {
        Workbook workbook = writeWorkbookHolder.getWorkbook(); // excel 工作簿对象
        
        Sheet sheet = workbook.getSheet(writeSheetHolder.getSheetName()); // 一个sheet 页对象
        
        // 创建标题
        for (int i=0; i<titles.size(); i++) {
            Row row = sheet.getRow(i); // 获取一行
            if(row == null) {
                // 如果行为空则创建
                row = sheet.createRow(i);
            }
            
            
            Cell cell = row.getCell(0); // 获取一个单元格
            if(cell == null) {
                // 如果单元格为空则创建
                cell = row.createCell(0);
            }
            cell.setCellValue(titles.get(i)); // 放入标题
            
            // 根据实际表头列数合并单元格
            sheet.addMergedRegionUnsafe(new CellRangeAddress(i, i, 0, mergeColSize-1));
            
            // 设置主副标题样式
            if(i == 0) {
                CellStyle cellStyle = getMainTitleStyle(workbook);
                cell.setCellStyle(cellStyle);
            } else {
                CellStyle cellStyle = getSubTitleStyle(workbook);
                cell.setCellStyle(cellStyle);
            }
        }
    }
    
    /**
     * 获取主标题样式
     * @param workbook 工作簿对象
     * @return
     */
    private CellStyle getMainTitleStyle(Workbook workbook) {
        if (mainTitleStyle == null) {
            // 字体样式
            Font font = workbook.createFont();
            font.setBold(true);
            font.setFontHeightInPoints((short) 15);
            font.setFontName("宋体");
            
            // 单元格样式
            CellStyle headStyle = workbook.createCellStyle();
            headStyle.setFont(font);
            headStyle.setAlignment(HorizontalAlignment.CENTER);
            headStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            
            // 设置表头背景色为灰色
            headStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            
            mainTitleStyle = headStyle;
        }
        
        return mainTitleStyle;
    }
    
    /**
     * 获取副标题样式
     * @param workbook
     * @return
     */
    private CellStyle getSubTitleStyle(Workbook workbook) {
        if (subTitleStyle == null) {
            // 字体样式
            Font font = workbook.createFont();
            font.setFontHeightInPoints((short) 10);
            font.setFontName("宋体");
            
            // 单元格样式
            CellStyle headStyle = workbook.createCellStyle();
            headStyle.setFont(font);
            headStyle.setAlignment(HorizontalAlignment.LEFT);
            headStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            
            subTitleStyle = headStyle;
        }
        
        return subTitleStyle;
    }
}
