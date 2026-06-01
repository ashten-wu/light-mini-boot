package com.ash.common.core.util;

import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.sax.BodyContentHandler;

import java.io.InputStream;
import java.math.BigDecimal;

/**
 * 音频文件工具类
 * @author wuzw
 * @since 2025/3/28
 */
public class AudioUtil {
    
    /**
     * 获取音频文件时长（秒）
     * @param input 音频文件输入流
     */
    public static Double getDuration(InputStream input) throws Exception {
        try {
            // 1. 创建处理器（用于提取文本内容）
            BodyContentHandler handler = new BodyContentHandler();
            
            // 2. 创建元数据对象
            Metadata metadata = new Metadata();
            
            // 3. 创建自动解析器
            AutoDetectParser parser = new AutoDetectParser();
            
            parser.parse(input, handler, metadata, new ParseContext());
            
            // 提取时长（单位：秒）
            String durationMs = metadata.get("xmpDM:duration");
            if (durationMs != null) {
                BigDecimal decimal = new BigDecimal(durationMs);
                decimal = decimal.setScale(0, BigDecimal.ROUND_HALF_UP);// 四舍五入保留2位小数
                return decimal.doubleValue();
            } else {
                return null;
            }
        } finally {
            if (input != null) {
                input.close();
            }
        }
    }
}
