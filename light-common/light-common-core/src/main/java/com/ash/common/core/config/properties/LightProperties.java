package com.ash.common.core.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * 自定义 web 参数
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "light")
public class LightProperties {

    private WebProperties web = new WebProperties();

    private UserProperties user = new UserProperties();

    private UploadProperties upload = new UploadProperties();

    @Data
    public static class WebProperties {
        private Boolean enableLog;
        private List<String> ignorePath;
    }

    @Data
    public static class UserProperties {
        private String defaultPassword;
    }
    
    /**
     * 上传文件相关
     */
    @Data
    public static class UploadProperties {
        /**
         * 存储路径
         * <p>不填默认为工作目录霞 upload 文件夹</p>
         */
        private String dir = System.getProperty("user.dir") + "/upload";
        
        /**
         * 运行上传的文件类型
         */
        private List<String> allowType;
        
        /**
         * 是否启用远程上传到文件服务器（需要配置 oss）
         */
        private Boolean enableRemote = false;
        
        /**
         * 阿里云配置
         */
        private OssProperties oss = new OssProperties();
    }
    
    /**
     * 阿里云相关
     */
    @Data
    public static class OssProperties {
        /**
         * 服务器地址
         */
        private String endpoint;
        
        /**
         * accessKeyId
         */
        private String accessKeyId;
        
        /**
         * 密钥
         */
        private String secretAccessKey;
        
        /**
         * bucket
         */
        private String bucket;
    }

}



