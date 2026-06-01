package com.ash.common.pdf;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import com.itextpdf.io.font.PdfEncodings;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.borders.SolidBorder;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.itextpdf.layout.properties.VerticalAlignment;

import java.util.Arrays;
import java.util.List;

/**
 * 简单的 PDF 操作工具
 * @author wuzw
 * @since 2025/10/16
 */
public class SimplePdfUtil {
    
    /**
     * 写简单的文本到 PDF 中
     * @param filePath
     * @param textContent
     * @throws Exception
     */
    public static void writeSimplePdf(String filePath, String textContent) throws Exception {
        String suffix = FileUtil.getSuffix(filePath);
        if (!StrUtil.equals(suffix, "pdf")) {
            throw new RuntimeException("请传入pdf文件路径");
        }
        
        // 创建 pdf 流对象
        // 自动调用 Document.close() 关闭资源，会同时关闭 PdfDocument、PdfWriter
        try (PdfWriter pdfWriter = new PdfWriter(filePath);
             PdfDocument pdfDoc = new PdfDocument(pdfWriter);
             Document doc = new Document(pdfDoc)) {
            
            // 字体路径 src/main/resources/font/simsun.ttc
            String fontPath = SimplePdfUtil.class.getClassLoader().getResource("font/simsun.ttc").getPath();
            
            // 默认 iText 不支持中文，需要引入中文字体
            // 如果是 ttc 字体，路径后面要加 ",0" 表示使用第一个子字体
            PdfFont font = PdfFontFactory.createFont(fontPath + ",0", PdfEncodings.IDENTITY_H);
            doc.setFont(font);
            
            // 创建文本块对象
            Paragraph paragraph = new Paragraph(textContent);
            doc.add(paragraph); // 添加进 pdf 中
        }
        
    }
    
    public void createTablePdf(String filePath) throws Exception {
        // 1. 创建 PDF 文档
        try (PdfWriter writer = new PdfWriter(filePath);
             PdfDocument pdf = new PdfDocument(writer);
             Document document = new Document(pdf)) {
            
            // 2. 加载中文字体（推荐使用项目内或系统字体）
            String fontPath = SimplePdfUtil.class
                    .getClassLoader()
                    .getResource("font/simsun.ttc")
                    .getPath();
            PdfFont font = PdfFontFactory.createFont(fontPath + ",0", PdfEncodings.IDENTITY_H);
            document.setFont(font);
            
            // 3. 添加标题
            Paragraph title = new Paragraph("设备安全检查表")
                    .setFont(font) // 设置字体
                    .setFontSize(18) // 字体大小
                    .setBold() // 加粗
                    .setTextAlignment(TextAlignment.CENTER) // 文本居中
                    .setMarginBottom(20); // 底部段落间距
            document.add(title);
            
            // 4. 构建表格头（4列）
            float[] columnWidths = {50f, 200f, 100f, 150f}; // 表头宽度
            Table table = new Table(UnitValue.createPercentArray(columnWidths))
                    .useAllAvailableWidth();
            
            // 表头单元格
            addHeaderCell(table, "序号", font);
            addHeaderCell(table, "检查项目", font);
            addHeaderCell(table, "检查结果", font);
            addHeaderCell(table, "备注", font);
            
            // 5. 模拟数据
            List<String[]> rows = Arrays.asList(
                    new String[]{"1", "设备电源指示灯是否正常", "正常", ""},
                    new String[]{"2", "紧急停止按钮是否灵敏", "正常", ""},
                    new String[]{"3", "安全防护装置是否完好", "异常", "右侧护栏松动"},
                    new String[]{"4", "操作界面是否响应", "正常", ""},
                    new String[]{"5", "环境温湿度是否达标", "正常", ""}
            );
            
            // 6. 填充表格内容
            for (String[] row : rows) {
                for (String value : row) {
                    // 单元格内文本
                    Paragraph paragraph = new Paragraph(value)
                            .setFont(font); // 设置字体
                    
                    // 单元格
                    Cell cell = new Cell()
                            .add(paragraph) // 添加文本
                            .setTextAlignment(TextAlignment.CENTER) // 文本水平居中
                            .setVerticalAlignment(VerticalAlignment.MIDDLE) // 文本垂直居中
                            .setFontSize(10) // 字体大小
                            .setPadding(5); // 单元格内间距
                    
                    table.addCell(cell); // 添加单元格
                }
            }
            
            // 7. 添加表格
            document.add(table);
            
            // 8. 添加签名区
            Paragraph signPh = new Paragraph("\n检查人：___________    日期：___________")
                    .setFont(font)
                    .setFontSize(12)
                    .setTextAlignment(TextAlignment.RIGHT) // 文本水平靠右
                    .setMarginTop(30); // 顶部段落间距
            
            document.add(signPh);
        }
    }
    
    private static void addHeaderCell(Table table, String text, PdfFont font) {
        // 文本
        Paragraph paragraph = new Paragraph(text)
                .setFont(font);
        
        // 单元格
        Cell cell = new Cell()
                .add(paragraph) // 添加文本
                .setBackgroundColor(ColorConstants.LIGHT_GRAY) // 背景颜色
                .setTextAlignment(TextAlignment.CENTER) // 文本水平居中
                .setBold() // 加粗
                .setFontSize(11) // 字体大小
                .setBorder(Border.NO_BORDER) // 移除边框
                .setBorderBottom(new SolidBorder(1)); // 添加下边框
        
        table.addCell(cell);
    }
}
