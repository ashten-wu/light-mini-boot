package com.ash.common.mqtt.recevier;

import lombok.extern.slf4j.Slf4j;
import org.springframework.integration.mqtt.inbound.MqttPahoMessageDrivenChannelAdapter;

import java.util.Arrays;
import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * MQTT 动态订阅管理器
 * 支持在运行时动态订阅/取消订阅主题，无需重启应用
 *
 * @author wuzw
 * @since 2025/10/20
 */
@Slf4j
public class MqttDynamicSubscriber {

    private final MqttPahoMessageDrivenChannelAdapter adapter;

    private final Set<String> subscribedTopics = ConcurrentHashMap.newKeySet();

    public MqttDynamicSubscriber(MqttPahoMessageDrivenChannelAdapter adapter) {
        this.adapter = adapter;
    }

    /**
     * 初始化已订阅主题集合（由 MqttReceiverConfig 调用）
     */
    public void initSubscribedTopics(String... topics) {
        subscribedTopics.addAll(Arrays.asList(topics));
    }

    /**
     * 动态订阅一个或多个主题（其他服务类通过 bean 调用）
     * @param topics 主题列表
     */
    public void subscribe(String... topics) {
        Arrays.stream(topics).forEach(topic -> {
            if (subscribedTopics.add(topic)) {
                adapter.addTopic(topic);
                log.info("订阅主题: {}", topic);
            } else {
                log.debug("当前主题已存在: {}", topic);
            }
        });
    }

    /**
     * 动态取消订阅一个或多个主题（其他服务类通过 bean 调用）
     * @param topics 主题列表
     */
    public void unsubscribe(String... topics) {
        Arrays.stream(topics).forEach(topic -> {
            if (subscribedTopics.remove(topic)) {
                adapter.removeTopic(topic);
                log.info("取消主题: {}", topic);
            } else {
                log.debug("当前主题不在主题列表中: {}", topic);
            }
        });
    }

    /**
     * 获取当前已订阅的主题列表
     */
    public Set<String> getSubscribedTopics() {
        return Collections.unmodifiableSet(subscribedTopics);
    }

    /**
     * 判断某个主题是否已订阅
     */
    public boolean isSubscribed(String topic) {
        return subscribedTopics.contains(topic);
    }
}
