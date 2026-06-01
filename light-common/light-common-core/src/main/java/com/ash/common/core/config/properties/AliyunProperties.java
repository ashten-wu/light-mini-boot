package com.ash.common.core.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * @author Create by whz at 2024/3/5
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "aliyun")
public class AliyunProperties {

    private OssProperties oss = new OssProperties();

    @Data
    public static class OssProperties {
        private String[] allowFileType;
        private String endpoint;
        private String accessKeyId;
        private String secretAccessKey;
        private String bucket;
    }
}
