package com.ash.pdf;

import com.ash.common.pdf.SimplePdfUtil;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * PDF 工具测试
 * @author wuzw
 * @since 2025/10/16
 */
@SpringBootTest
public class PdfUtilTest {
    
    @Test
    public void testSimpleWrite() {
        String pdfPath = "E:\\upload\\temp\\test.pdf";
        String textContent = "支持中文、英文、数字混排：Hello 123 中文测试。";
        
        try {
            SimplePdfUtil.writeSimplePdf(pdfPath, textContent);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
