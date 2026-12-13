package com.machine.starter.mq.constant;

/**
 * 业务消息主题与消费组
 */
public class MqBusinessTopicConstant {

    /**
     * 业务消息主题 【TRANSACTION】
     */
    public static final String TOPIC_BUSINESS_MESSAGE = "business-message-topic";

    /**
     * 业务消息消费组
     */
    public static final String GROUP_BUSINESS_MESSAGE = "business-message-group";

    /**
     * 品牌索引同步主题 【TRANSACTION】
     */
    public static final String TOPIC_BRAND_INDEX_SYNC = "brand-index-sync-topic";

    /**
     * 品牌索引同步消费组
     */
    public static final String GROUP_BRAND_INDEX_SYNC = "search-brand-index-group";

}
