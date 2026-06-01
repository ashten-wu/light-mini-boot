package com.ash.word;

import com.ash.common.word.util.WordToPdfUtil;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Word 工具测试类
 * @author wuzw
 * @since 2025/8/19
 */
@SpringBootTest
public class WordUtilTest {
    
    @Test
    public void testWordToPdf() throws Exception {
        String wordPath = "D:/Test/test.docx";
        String pdfPath = "D:/Test/test.pdf";
        
        WordToPdfUtil.wordToPdf(wordPath, pdfPath);
    }
}
