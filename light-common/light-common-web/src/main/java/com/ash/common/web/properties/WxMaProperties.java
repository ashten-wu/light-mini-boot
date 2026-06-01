package com.ash.common.web.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 微信配置类
 * @author wuzw
 * @since 2025/4/9
 */
@ConfigurationProperties(prefix = "wx.miniapp.config")
@Setter
@Getter
public class WxMaProperties {
    
    /**
     * 微信小程序的 appid
     */
    private String appid;
    
    /**
     * 微信小程序的密钥
     */
    private String secret;
}
