package com.ash.common.word;

import com.deepoove.poi.XWPFTemplate;

import java.io.InputStream;
import java.io.OutputStream;
import java.util.Map;

/**
 * 简单的 word 文档填充类
 * @author wuzw
 * @since 2025/8/14
 */
public class SimpleWordWriter {
    
    /**
     * 将数据填充到 word 模板，然后写入 word 文件
     * @param wordFilePath word 文件路径
     * @param templateIn word 模板
     * @param data 需要填充的数据
     * @throws Exception
     */
    public static void writeWord(String wordFilePath, InputStream templateIn, Map<String, Object> data) throws Exception {
        XWPFTemplate template = null;
        try {
            template = XWPFTemplate.compile(templateIn).render(data);
            template.writeToFile(wordFilePath);
        } finally {
            if (template != null) {
                template.close();
            }
        }
    }
    
    /**
     * 将数据填充到 word 模板，然后写入 word 文件 （会自动关闭输出流）
     * @param wordOs word 文件输出流
     * @param templateIn word 模板
     * @param data 需要填充的数据
     * @throws Exception
     */
    public static void writeWord(OutputStream wordOs, InputStream templateIn, Map<String, Object> data) throws Exception {
        try {
            XWPFTemplate template = null;
            try {
                template = XWPFTemplate.compile(templateIn).render(data);
                template.write(wordOs);
            } finally {
                if (template != null) {
                    template.close();
                }
            }
        } finally {
            wordOs.close();
        }
    }
    
    /**
     * 将数据填充到 word 模板，然后写入 word 文件 (数据可以是自定义对象)
     * @param wordFilePath word 文件路径
     * @param templateIn word 模板
     * @param data 需要填充的数据
     * @throws Exception
     */
    public static void writeWord(String wordFilePath, InputStream templateIn, Object data) throws Exception {
        XWPFTemplate template = null;
        try {
            template = XWPFTemplate.compile(templateIn).render(data);
            template.writeToFile(wordFilePath);
        } finally {
            if (template != null) {
                template.close();
            }
        }
    }
}
