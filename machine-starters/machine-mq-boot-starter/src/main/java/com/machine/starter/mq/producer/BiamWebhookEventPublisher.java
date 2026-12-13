package com.machine.starter.mq.producer;

import cn.hutool.json.JSONUtil;
import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.sdk.base.model.dto.biam.identity.BIamOAuth2RegisteredClientDto;
import com.machine.sdk.base.tool.UUIDv7;
import com.machine.sdk.self.domain.WebhookEventRequestBody;
import com.machine.sdk.self.envm.EventTypeEnum;
import com.machine.starter.mq.constant.MqWebhookTopicConstant;
import com.machine.starter.redis.caffeine.CaffeineCacheRegisteredClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.skywalking.apm.toolkit.trace.TraceContext;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;

@Slf4j
public class BiamWebhookEventPublisher {

    private final CustomerRocketMqPublisher customerRocketMqPublisher;

    private final CaffeineCacheRegisteredClient caffeineCacheRegisteredClient;

    public BiamWebhookEventPublisher(CustomerRocketMqPublisher customerRocketMqPublisher,
                                     CaffeineCacheRegisteredClient caffeineCacheRegisteredClient) {
        this.customerRocketMqPublisher = customerRocketMqPublisher;
        this.caffeineCacheRegisteredClient = caffeineCacheRegisteredClient;
    }

    public <T> void sendWebhookEvent(EventTypeEnum eventType,
                                     T data) {
        WebhookEventRequestBody<T> messageBody = buildMessageBody(eventType, data);
        customerRocketMqPublisher.sendInTransaction(MqWebhookTopicConstant.WEBHOOK_EVENT_TOPIC, messageBody);
    }

    /**
     * 向指定应用发送 Webhook 事件消息
     */
    public <T> void sendWebhookEvent(String clientId,
                                     EventTypeEnum eventType,
                                     T data) {
        BIamOAuth2RegisteredClientDto registeredClient;
        try {
            registeredClient = caffeineCacheRegisteredClient.getByClientId(clientId);
        } catch (AuthenticationCredentialsNotFoundException e) {
            log.warn("WebhookEventPublisher-应用不存在忽略事件消息，clientId={} eventType={}",
                    clientId, eventType.getCode());
            return;
        }
        if (registeredClient == null) {
            return;
        }

        if (StatusEnum.DISABLE == registeredClient.getStatus()) {
            log.info("WebhookEventPublisher-应用禁用忽略消息，clientId={} eventType={}",
                    clientId, eventType.getCode());
            return;
        }

        WebhookEventRequestBody<T> messageBody = buildMessageBody(eventType, data);
        messageBody.setClientId(clientId);
        customerRocketMqPublisher.sendInTransaction(MqWebhookTopicConstant.WEBHOOK_EVENT_TOPIC, messageBody);
    }

    /**
     * 事件消息体：messageId 即事件幂等键，重投与扇出都以它为幂等依据
     */
    private <T> WebhookEventRequestBody<T> buildMessageBody(EventTypeEnum eventType,
                                                            T data) {
        String messageId = UUIDv7.generateWithoutDashes();
        WebhookEventRequestBody<T> messageBody = new WebhookEventRequestBody<>(eventType, messageId, data);
        messageBody.setTraceId(TraceContext.traceId());
        log.info("WebhookEventPublisher-事件消息发送，topic={} messageBody={}",
                MqWebhookTopicConstant.WEBHOOK_EVENT_TOPIC, JSONUtil.toJsonStr(messageBody));
        return messageBody;
    }

}
