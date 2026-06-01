package com.ash.common.core.util;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import com.ash.common.core.config.properties.LightProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Random;

/**
 * 图片工具类
 * @author wuzw
 * @since 2025/4/7
 */
@Component
public class ImageUtil {
    
    @Autowired
    private LightProperties lightProperties;
    
    /**
     * 根据首个汉字构建头像文件
     * @param text 汉字
     * @return
     * @throws Exception
     */
    public File buildAvatarImage4Text(String text) throws Exception {
        String dir = lightProperties.getUpload().getDir();
        String dirPath = dir.replace("/", File.separator) + File.separator + "temp";
        
        String snowflakeNextIdStr = IdUtil.getSnowflakeNextIdStr();
        String tempFilePath = dirPath + File.separator + snowflakeNextIdStr + ".png";
        File file = new File(tempFilePath);
        FileUtil.touch(file); // 创建临时文件夹
        
        // 创建一个宽高为60×60的图片
        BufferedImage image = new BufferedImage(120, 120, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = image.createGraphics();
        try {
            
            // 设置背景颜色，背景颜色随机
            Color color = generateSafeBgColor();
            g2d.setColor(color);
            g2d.fillRect(0, 0, 120, 120);
            
            // 设置字体和颜色
            g2d.setFont(new Font("宋体", Font.BOLD, 80));
            g2d.setColor(Color.WHITE);
            
            // 获取图片尺寸
            int imgWidth = image.getWidth();
            int imgHeight = image.getHeight();
            
            // 获取字体度量
            FontMetrics fontMetrics = g2d.getFontMetrics();
            int textWidth = fontMetrics.stringWidth(text);
            int textHeight = fontMetrics.getHeight();
            
            /*
             * 水平居中：(图片宽度 - 文字宽度)/2
             * 垂直居中：(图片高度 - 字体总高度)/2 + 字体ascent值
             * 需要先设置字体才能获取准确的 FontMetrics (字体度量)
             */
            int x = (imgWidth - textWidth) / 2;
            int y = (imgHeight - textHeight) / 2 + fontMetrics.getAscent();
            g2d.drawString(text, x, y); // 绘制文字
            
            // 保存图片
            ImageIO.write(image, "PNG", file);
        } finally {
            // 释放资源
            g2d.dispose();
        }
        
        return file;
    }
    
    /**
     * 颜色生成方法
     */
    private Color generateSafeBgColor() {
        Random rand = new Random();
        int maxTime = 100; // 随机最大循环次数
        while(true) {
            // 生成随机色（排除过亮颜色）
            int r = rand.nextInt(220); // 限制红色通道<220
            int g = rand.nextInt(220); // 限制绿色通道<220
            int b = rand.nextInt(220); // 限制蓝色通道<220
            
            // 计算颜色亮度（YUV亮度公式）
            double luminance = 0.299*r + 0.587*g + 0.114*b;
            if(luminance < 180) { // 控制整体亮度不超过阈值
                return new Color(r, g, b);
            }
            
            if (maxTime == 0) {
                // 如果达到最大次数，且没有找到符合的颜色，则默认返回蓝色
                return Color.BLUE;
            }
            
            maxTime --;
        }
    }
}
