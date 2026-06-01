package com.ash.common.mqtt.config;

import com.ash.common.mqtt.properties.MqttProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.integration.mqtt.core.MqttPahoClientFactory;
import org.springframework.integration.mqtt.outbound.MqttPahoMessageHandler;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageHandler;

/**
 * MQTT 消息生产者配置（发送消息）
 * @author wuzw
 * @since 2025/10/20
 */
@Configuration
public class MqttProductorConfig {
    
    @Autowired
    private MqttPahoClientFactory clientFactory;  // mqtt 配置中的连接工厂
    
    @Autowired
    private MqttProperties mqttProperties; // mqtt 配置参数
    
    /**
     * 发送消息的通道
     */
    @Bean(name = "mqttOutboundChannel")
    public MessageChannel mqttOutboundChannel() {
        return new DirectChannel();
    }
    
    /**
     * 发送消息的处理器
     */
    @Bean
    public MessageHandler mqttOutbound() {
        // 第一个参数为 clientId 必须和接收消息的 clientId 不同
        String clientId = mqttProperties.getClientId();
        MqttPahoMessageHandler messageHandler = new MqttPahoMessageHandler(clientId + "_out", clientFactory);
        
        // 是否异步发送消息
        messageHandler.setAsync(false);
        
        // 设置发布消息的默认主题
        messageHandler.setDefaultTopic(mqttProperties.getDefaultTopic());
        return messageHandler;
    }
}
