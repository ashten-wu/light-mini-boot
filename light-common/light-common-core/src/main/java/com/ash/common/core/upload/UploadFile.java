package com.ash.common.core.upload;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Date;

/**
 * 上传文件抽象
 * @author wuzw
 * @since 2025/1/20
 */
public interface UploadFile {

    /**
     * 上传文件
     * @param in 输入流
     * @param fileName 文件名（带后缀）
     * @return 返回文件地址
     */
    public String upload(InputStream in, String fileName);

    /**
     * 上传文件
     * @param file 文件对象
     * @return 返回文件地址
     */
    public String upload(File file) throws IOException;

    /**
     * 上传文件
     * @param file 上传文件对象
     * @return 返回文件地址
     */
    public String upload(MultipartFile file) throws IOException;

    /**
     * 获取文件相对路径
     * @param fileSuffix 文件后缀（不带 . 号）
     * @return
     */
    public default String getFilePath(String fileSuffix) {
        StringBuffer path = new StringBuffer();
        Date nowDate = new Date();
        path.append(DateUtil.format(nowDate, "yyyy"));
        path.append("/");
        path.append(DateUtil.format(nowDate, "MM"));
        path.append("/");
        path.append(DateUtil.format(nowDate, "dd"));
        path.append("/");
        path.append(IdUtil.simpleUUID());
        path.append(".");
        path.append(fileSuffix);

        return path.toString();
    }
}
