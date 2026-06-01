package com.ash.common.core.upload.impl;

import cn.hutool.core.io.FileUtil;
import com.ash.common.core.upload.UploadFile;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * 上传文件到本地的实现类
 * @author wuzw
 * @since 2025/1/20
 */
@Slf4j
public class UploadFile2Local implements UploadFile {

    /**
     * 本地存储文件的文件夹
     */
    private final String localPath;

    /**
     * 初始化
     * @param localPath 本地存储文件的文件夹
     */
    public UploadFile2Local(String localPath) {
        this.localPath = localPath;
    }

    @Override
    public String upload(InputStream in, String fileName) {
        return upload2local(in, FileUtil.getSuffix(fileName));
    }

    @Override
    public String upload(File file) throws IOException {
        return upload2local(new FileInputStream(file), FileUtil.getSuffix(file));
    }

    @Override
    public String upload(MultipartFile file) {
        String originalFilename = file.getOriginalFilename();
        String suffix = FileUtil.getSuffix(originalFilename);
        String relativePath = getFilePath(suffix); // 获取文件存储的相对路径

        File uFile = createFile(relativePath);
        FileUtil.touch(uFile);
        try {
            file.transferTo(uFile);
        } catch (Exception e) {
            log.error("上传文件到本地失败", e);
            throw new RuntimeException("上传文件到本地失败");
        }

        return relativePath;
    }

    private String upload2local(InputStream in, String fileSuffix) {
        String url = "";
        try {
            String relativePath = getFilePath(fileSuffix);
            url = relativePath;
            File file = createFile(relativePath);
            FileUtil.touch(file);
            FileUtil.writeFromStream(in, file, false);
        } catch (Exception e) {
            log.error("上传文件到本地失败", e);
            throw new RuntimeException("上传文件到本地失败");
        } finally {
            try {
                if (in != null) {
                    in.close();
                }
            } catch (Exception e) {
                log.error("上传文件时关闭流失败", e);
            }
        }

        return url;
    }

    /**
     * 构建存储到本地文件的路径
     * @param relativePath 文件存储得相对路径（相对于存储文件夹的路径）
     * @return
     */
    private File createFile(String relativePath) {
        String filePath = localPath + File.separator + relativePath;

        filePath = filePath.replace("/", File.separator); // 兼容 windows 和 linux
        File file = new File(filePath);

        return file;
    }
}
