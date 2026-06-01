package com.ash.common.mqtt.config;

import com.ash.common.mqtt.properties.MqttProperties;
import com.ash.common.mqtt.recevier.MqttDynamicSubscriber;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.integration.mqtt.core.MqttPahoClientFactory;
import org.springframework.integration.mqtt.inbound.MqttPahoMessageDrivenChannelAdapter;
import org.springframework.integration.mqtt.support.DefaultPahoMessageConverter;
import org.springframework.messaging.MessageChannel;

/**
 * 消息接收者配置
 * @author wuzw
 * @since 2025/10/17
 */
@Configuration
public class MqttReceiverConfig {
    
    @Autowired
    private MqttPahoClientFactory clientFactory;  // mqtt 配置中的连接工厂
    
    @Autowired
    private MqttProperties mqttProperties; // mqtt 配置参数
    
    /**
     * MQTT信息通道（消费者）
     */
    @Bean(name = "mqttInboundChannel")
    public MessageChannel mqttInboundChannel() {
        return new DirectChannel();
    }
    
    /**
     * 配置MQTT订阅适配器，接收消息
     * 使用 MqttDynamicSubscriber 进行动态主题管理
     */
    @Bean
    public MqttPahoMessageDrivenChannelAdapter mqttInbound() {
        // 注意：入站客户端的 ID 必须唯一，不能和发送消息客户端 ID 重复
        MqttPahoMessageDrivenChannelAdapter adapter =
                new MqttPahoMessageDrivenChannelAdapter(mqttProperties.getClientId() + "_in", clientFactory);

        // 设置默认主题，后续可通过 MqttDynamicSubscriber 动态增减
        adapter.addTopic(mqttProperties.getDefaultTopic());

        // 设置服务质量
        adapter.setQos(1); // QoS=1（至少一次送达，确保消息不丢失）

        // 消息转换器：将MQTT消息转换为String（方便解析）
        adapter.setConverter(new DefaultPahoMessageConverter());

        // 消费者消息通道
        adapter.setOutputChannel(mqttInboundChannel());
        return adapter;
    }

    /**
     * 初始化动态订阅器，注册默认主题到已订阅集合
     */
    @Bean
    public MqttDynamicSubscriber mqttDynamicSubscriber(MqttPahoMessageDrivenChannelAdapter adapter) {
        MqttDynamicSubscriber subscriber = new MqttDynamicSubscriber(adapter);
        subscriber.initSubscribedTopics(mqttProperties.getDefaultTopic());
        return subscriber;
    }
}
