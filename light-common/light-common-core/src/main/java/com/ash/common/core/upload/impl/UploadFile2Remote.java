package com.ash.common.core.upload.impl;

import cn.hutool.core.io.FileUtil;
import com.aliyun.oss.HttpMethod;
import com.aliyun.oss.OSS;
import com.aliyun.oss.model.GeneratePresignedUrlRequest;
import com.aliyun.oss.model.ObjectMetadata;
import com.ash.common.core.upload.UploadFile;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.Date;

/**
 * 上传到远程服务器中
 * @author wuzw
 * @since 2025/1/20
 */
@Slf4j
public class UploadFile2Remote implements UploadFile {

    /**
     * 阿里云 oss bucket
     */
    private final String bucket;

    /**
     * 阿里云 oss 客户端
     */
    private final OSS ossClient;

    /**
     * 初始化
     * @param bucket
     * @param ossClient
     */
    public UploadFile2Remote(String bucket, OSS ossClient) {
        this.bucket = bucket;
        this.ossClient = ossClient;
    }

    @Override
    public String upload(InputStream in, String fileName) {
        String suffix = FileUtil.getSuffix(fileName);
        return upload2Oss(in, suffix);
    }

    @Override
    public String upload(File file) throws IOException {
        String suffix = FileUtil.getSuffix(file);
        return upload2Oss(new FileInputStream(file), suffix);
    }

    @Override
    public String upload(MultipartFile file) throws IOException {
        String originalFilename = file.getOriginalFilename();
        String suffix = FileUtil.getSuffix(originalFilename);

        return upload2Oss(new ByteArrayInputStream(file.getBytes()), suffix);
    }

    /**
     * 上传文件到 OSS
     * @param in 输入流
     * @param fileSuffix 文件后缀（不带 . 号）
     * @return
     */
    private String upload2Oss(InputStream in, String fileSuffix) {
        String fileUrl = "";
        try {
            String filePath = getFilePath(fileSuffix);
            ObjectMetadata omd = new ObjectMetadata();

            ossClient.putObject(bucket, filePath, in, omd);

            // 路径
            GeneratePresignedUrlRequest urlRequest = new GeneratePresignedUrlRequest(bucket, filePath, HttpMethod.GET);
            Date date = new Date(System.currentTimeMillis() + (long) (Math.pow(10, 10)));
            urlRequest.setExpiration(date);
            URL url = ossClient.generatePresignedUrl(urlRequest);
            fileUrl = url.toString().split("\\?")[0];
        } catch (Exception e) {
            log.error("上传文件失败", e);
            throw new RuntimeException("上传文件失败");
        } finally {
            try {
                if (in != null) {
                    in.close();
                }
            } catch (Exception e) {
                log.error("上传文件时关闭流失败", e);
            }
        }

        return fileUrl;
    }
}
