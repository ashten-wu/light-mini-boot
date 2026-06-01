package com.ash.common.mqtt.recevier;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * MQTT 消息分发器
 * 从 mqttInboundChannel 接收所有消息，按主题模式匹配后分发给对应的 MqttMessageHandler
 *
 * @author wuzw
 * @since 2025/10/20
 */
@Component
@Slf4j
public class MqttMessageDispatcher {

    @Autowired(required = false)
    private List<MqttMessageHandler> handlers;

    @ServiceActivator(inputChannel = "mqttInboundChannel")
    public void dispatch(Message<?> message) {
        String topic = message.getHeaders().get("mqtt_receivedTopic", String.class);
        String payload = message.getPayload().toString();

        log.debug("MQTT received: topic={}, payload={}", topic, payload);

        if (handlers == null || handlers.isEmpty()) {
            log.warn("No MqttMessageHandler registered, message ignored: topic={}", topic);
            return;
        }

        // 遍历所有实现 MqttMessageHandler 接口的处理器
        for (MqttMessageHandler handler : handlers) {
            // 判断当前处理器的匹配模式是否匹配当前主题
            if (matchTopic(handler.getTopicPattern(), topic)) {
                try {
                    handler.handleMessage(topic, payload);
                } catch (Exception e) {
                    log.error("Handler error: pattern={}, topic={}", handler.getTopicPattern(), topic, e);
                }
            }
        }
    }

    /**
     * MQTT 主题通配符匹配
     * + 匹配单层, # 匹配多层（必须在末尾）
     * @param pattern 通配符模式
     * @param topic 主题
     */
    private boolean matchTopic(String pattern, String topic) {
        if (pattern.equals(topic)) {
            return true;
        }

        String[] patternParts = pattern.split("/");
        String[] topicParts = topic.split("/");

        for (int i = 0; i < patternParts.length; i++) {
            if ("#".equals(patternParts[i])) {
                return true;
            }
            if (i >= topicParts.length) {
                return false;
            }
            if (!"+".equals(patternParts[i]) && !patternParts[i].equals(topicParts[i])) {
                return false;
            }
        }

        return patternParts.length == topicParts.length;
    }
}
