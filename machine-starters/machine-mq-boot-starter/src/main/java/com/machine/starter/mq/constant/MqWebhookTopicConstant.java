package com.machine.starter.mq.constant;

/**
 * Webhook 相关主题与消费组
 */
public final class MqWebhookTopicConstant {

    /**
     * Webhook 事件主题【TRANSACTION】
     */
    public static final String WEBHOOK_EVENT_TOPIC = "webhook-event-topic";

    /**
     * Webhook 投递主题【DELAY】
     */
    public static final String WEBHOOK_DELIVERY_TOPIC = "webhook-delivery-topic";

    /**
     * Webhook 事件分发消费组
     */
    public static final String WEBHOOK_EVENT_GROUP = "webhook-event-group";

    /**
     * Webhook 投递消费组
     */
    public static final String WEBHOOK_DELIVERY_GROUP = "webhook-delivery-group";

}
