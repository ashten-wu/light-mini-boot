package com.ash.common.mqtt.sender;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 消息发送者示例
 * @author wuzw
 * @since 2025/10/20
 */
@Component
public class MqttSender {
    
    @Autowired
    private MqttGateway mqttGateway;
    
    /**
     * 发送消息
     * @param topic
     * @param message
     */
    public void send(String topic, String message) {
        mqttGateway.sendToMqtt(message, topic);
    }
}
