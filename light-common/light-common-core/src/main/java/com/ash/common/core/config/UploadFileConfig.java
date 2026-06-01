package com.ash.common.core.config;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.ash.common.core.config.properties.LightProperties;
import com.ash.common.core.upload.UploadFile;
import com.ash.common.core.upload.impl.UploadFile2Local;
import com.ash.common.core.upload.impl.UploadFile2Remote;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 上传文件配置类
 * @author wuzw
 * @since 2025/2/8
 */
@Configuration
public class UploadFileConfig {
    
    /**
     * 注入上传类
     * @param properties
     * @return
     */
    @Bean
    public UploadFile uploadFile(LightProperties properties) {
        Boolean enableRemote = properties.getUpload().getEnableRemote();
        if(enableRemote) {
            String bucket = properties.getUpload().getOss().getBucket();
            return new UploadFile2Remote(bucket, getOssClient(properties));
        } else {
            LightProperties.UploadProperties uploadProperties = properties.getUpload();
            return new UploadFile2Local(uploadProperties.getDir());
        }
    }
    
    /**
     * 获取 OSS 客户端
     * @param ossProperties
     * @return
     */
    private OSS getOssClient(LightProperties properties) {
        LightProperties.OssProperties ossProperties = properties.getUpload().getOss();
        return new OSSClientBuilder().build(ossProperties.getEndpoint(), ossProperties.getAccessKeyId(), ossProperties.getSecretAccessKey());
    }
}
