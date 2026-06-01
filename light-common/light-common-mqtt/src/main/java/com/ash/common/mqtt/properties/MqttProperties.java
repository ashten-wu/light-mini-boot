package com.ash.common.mqtt.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * MQTT 参数类
 * @author wuzw
 * @since 2025/10/17
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "mqtt")
public class MqttProperties {
    
    private String server; // mqtt Broker 地址
    
    private String username; // mqtt Broker 账号
    
    private String password; // mqtt Broker 密码
    
    private String defaultTopic; // 默认主题
    
    private String clientId; // 客户端ID
    
    private Integer connectionTimeout; // 连接超时时间，单位为秒
    
    private Integer keepAliveInterval; // 会话心跳时间，单位为秒
    
    /**
     * 是否清空session，这里如果设置为false表示服务器会保留客户端的连接记录
     */
    private Boolean cleanSession;
    
}
