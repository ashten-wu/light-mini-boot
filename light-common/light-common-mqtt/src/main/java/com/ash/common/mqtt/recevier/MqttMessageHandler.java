package com.ash.common.mqtt.recevier;

/**
 * MQTT 消息处理器接口
 * 实现此接口并注册为 Spring Bean，即可自动接收匹配主题的消息
 * 后续需要处理信息都实现这个接口
 * @author wuzw
 * @since 2025/10/20
 */
public interface MqttMessageHandler {

    /**
     * 返回要匹配的主题模式（表示当前想要匹配获取到消息的主题），支持 MQTT 通配符：
     * <P>精确匹配: "device/001/data"</P>
     * <P>单层通配: "device/+/data"  匹配 device/任意单层/data</P>
     * <P>多层通配: "device/#"       匹配 device/所有子级</P>
     */
    String getTopicPattern();

    /**
     * 处理消息（真正开始消费消息）
     * @param topic   消息来源主题
     * @param payload 消息内容
     */
    void handleMessage(String topic, String payload);
}
