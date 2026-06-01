package com.ash.common.web.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 微信开放平台配置
 * @author wuzw
 * @since 2026/3/18
 */
@ConfigurationProperties(prefix = "wx.open.config")
@Setter
@Getter
public class WxOpenProperties {
    
    /**
     * 微信开放平台 appid
     */
    private String appid;
    
    /**
     * 微信开放平台 secret
     */
    private String secret;
    
    /**
     * 微信开放平台回调地址
     */
    private String redirectUrl;
}
