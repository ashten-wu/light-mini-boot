package com.ash.common.word.util;

import com.aspose.words.Document;
import com.aspose.words.License;
import com.aspose.words.SaveFormat;
import org.springframework.core.io.ClassPathResource;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * word 转 pdf 工具
 */
public class WordToPdfUtil {
    
    private static boolean license = false;
    
    /**
     * word 转 pdf
     * @param wordPath word 文件路径
     * @param pdfPath pdf 文件路径
     * @throws Exception
     */
    public static void wordToPdf(String wordPath, String pdfPath) throws Exception {
        FileOutputStream os = null;
        try {
            // 从classpath中加载Apose的License文件，以启用无水印转换。
            // 凭证 不然切换后有水印
            InputStream is = new ClassPathResource("/license/license.xml").getInputStream();
            try {
                License aposeLic = new License();
                aposeLic.setLicense(is);
                license = true;
            } catch (Exception e) {
                throw new RuntimeException("读取pdf 转换器证书失败，请联系管理员");
            } finally {
                is.close();
            }
            
            // 创建一个空的PDF文件，准备写入转换后的内容。
            File file = new File(pdfPath);
            os = new FileOutputStream(file);
            
            // 创建一个Document对象，指定要转换的Word文档路径。
            //要转换的word文件
            Document doc = new Document(wordPath);
            
            // 将Word文档保存为PDF格式，写入到之前创建的PDF文件中。
            doc.save(os, SaveFormat.PDF);
        }  finally {
            // 确保关闭文件输出流。
            if (os != null) {
                try {
                    os.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }
    
    /**
     * word 转 pdf
     * @param wordPath word 文件路径
     * @param pfgOs pdf 输出流
     * @throws Exception
     */
    public static void wordToPdf(String wordPath, OutputStream pfgOs) throws Exception {
        // 从classpath中加载Apose的License文件，以启用无水印转换。
        // 凭证 不然切换后有水印
        InputStream is = new ClassPathResource("/license/license.xml").getInputStream();
        try {
            License aposeLic = new License();
            aposeLic.setLicense(is);
            license = true;
        } catch (Exception e) {
            throw new RuntimeException("读取pdf 转换器证书失败，请联系管理员");
        } finally {
            is.close();
        }
        
        // 创建一个Document对象，指定要转换的Word文档路径。
        //要转换的word文件
        Document doc = new Document(wordPath);
        
        // 将Word文档保存为PDF格式，写入到之前创建的PDF文件中。
        doc.save(pfgOs, SaveFormat.PDF);
    }
    
    
    /**
     * word 转 pdf
     * @param docInputStream
     * @param pdfPath
     * @throws Exception
     */
    public static void wordToPdf(InputStream docInputStream, String pdfPath) throws Exception {
        FileOutputStream os = null;
        try {
            // 从classpath中加载Apose的License文件，以启用无水印转换。
            // 凭证 不然切换后有水印
            InputStream is = new ClassPathResource("/license/license.xml").getInputStream();
            try {
                License aposeLic = new License();
                aposeLic.setLicense(is);
                license = true;
            } catch (Exception e) {
                throw new RuntimeException("读取pdf 转换器证书失败，请联系管理员");
            } finally {
                is.close();
            }
            
            // 创建一个空的PDF文件，准备写入转换后的内容。
            //生成一个空的PDF文件
            File file = new File(pdfPath);
            os = new FileOutputStream(file);
            
            // 创建一个Document对象，指定要转换的Word文档路径。
            //要转换的word文件
            Document doc = new Document(docInputStream);
            
            // 将Word文档保存为PDF格式，写入到之前创建的PDF文件中。
            doc.save(os, SaveFormat.PDF);
        } finally {
            // 确保关闭文件输出流。
            if (os != null) {
                try {
                    os.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}

