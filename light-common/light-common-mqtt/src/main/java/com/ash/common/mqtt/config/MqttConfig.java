package com.ash.common.mqtt.config;

import com.ash.common.mqtt.properties.MqttProperties;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.mqtt.core.DefaultMqttPahoClientFactory;
import org.springframework.integration.mqtt.core.MqttPahoClientFactory;

/**
 * MQTT 配置类
 * @author wuzw
 * @since 2025/10/17
 */
@Configuration
public class MqttConfig {
    
    @Autowired
    private MqttProperties mqttProperties;
    
    /**
     * 获取 MQTT 连接选项
     * @return
     */
    @Bean
    public MqttConnectOptions getMqttConnectOptions() {
        MqttConnectOptions options = new MqttConnectOptions();
        
        // 设置是否清空session,这里如果设置为false表示服务器会保留客户端的连接记录，
        // 这里设置为true表示每次连接到服务器都以新的身份连接
        options.setCleanSession(mqttProperties.getCleanSession());
        
        // 设置连接的用户名
        options.setUserName(mqttProperties.getUsername());
        
        // 设置连接的密码
        options.setPassword(mqttProperties.getPassword().toCharArray());
        
        // Broker 地址
        options.setServerURIs(new String[]{mqttProperties.getServer()});
        
        // 设置超时时间 单位为秒
        options.setConnectionTimeout(mqttProperties.getConnectionTimeout());
        
        // 设置会话心跳时间 单位为秒，向客户端发送心跳判断客户端是否在线，但这个方法并没有重连的机制
        options.setKeepAliveInterval(mqttProperties.getKeepAliveInterval());
        
        // 设置“遗嘱”消息的话题，若客户端与服务器之间的连接意外中断，服务器将发布客户端的“遗嘱”消息。
        //options.setWill("willTopic", WILL_DATA, 2, false);
        return options;
    }
    
    /**
     * 连接工厂
     * @return
     */
    @Bean
    public MqttPahoClientFactory mqttClientFactory() {
        DefaultMqttPahoClientFactory factory = new DefaultMqttPahoClientFactory();
        factory.setConnectionOptions(getMqttConnectOptions());
        return factory;
    }
}
