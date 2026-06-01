package com.ash.common.mqtt.sender;

import org.springframework.integration.annotation.MessagingGateway;
import org.springframework.integration.mqtt.support.MqttHeaders;
import org.springframework.messaging.handler.annotation.Header;

/**
 * MQTT 消息生产者
 * @author wuzw
 * @since 2025/10/20
 */
@MessagingGateway(defaultRequestChannel = "mqttOutboundChannel")
public interface MqttGateway {
    
    /**
     * 发送消息，请求头为 mqtt_topic=订阅的主题
     * @param data 消息内容
     * @param topic 消息主题
     */
    void sendToMqtt(String data, @Header(MqttHeaders.TOPIC) String topic);
    
    /**
     * 发送消息，请求头为 mqtt_topic=订阅的主题、mqtt_qos=消息质量（0-最多一次，1-至少一次，2-仅一次）
     * @param data 消息内容
     * @param topic 消息主题
     * @param qos 消息服务质量
     */
    void sendToMqtt(String data, @Header(MqttHeaders.TOPIC) String topic, @Header(MqttHeaders.QOS) int qos);
}
