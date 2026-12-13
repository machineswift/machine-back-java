package com.machine.app.mq.webhook;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.machine.client.iam.biam.webhook.IBIamWebhookDeliveryTaskClient;
import com.machine.client.iam.biam.webhook.IBIamWebhookEventRecordClient;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookDeliveryTaskBatchCreateInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEventRecordCreateInputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookDeliveryTaskCreatedOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEndpointCacheOutputDto;
import com.machine.sdk.base.context.AppContextHolder;
import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.sdk.base.envm.biam.webhook.BIamWebhookDeliveryAttemptTypeEnum;
import com.machine.sdk.base.envm.biam.webhook.BIamWebhookSubscriptionActionEnum;
import com.machine.sdk.self.domain.WebhookDeliveryMessage;
import com.machine.sdk.self.domain.WebhookEventRequestBody;
import com.machine.starter.mq.constant.MqWebhookTopicConstant;
import com.machine.starter.mq.producer.CustomerRocketMqPublisher;
import com.machine.starter.redis.cache.biam.RedisBIamWebhookEndpointCache;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.annotation.RocketMQMessageListener;
import org.apache.rocketmq.client.apis.consumer.ConsumeResult;
import org.apache.rocketmq.client.apis.message.MessageView;
import org.apache.rocketmq.client.core.RocketMQListener;
import org.apache.skywalking.apm.toolkit.trace.ConsumerWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static com.machine.sdk.base.constant.ContextConstant.USER_ID_KEY;

/**
 * Webhook 事件分发
 */
@Slf4j
@Component
@RocketMQMessageListener(
        topic = MqWebhookTopicConstant.WEBHOOK_EVENT_TOPIC,
        consumerGroup = MqWebhookTopicConstant.WEBHOOK_EVENT_GROUP)
public class WebhookEventDispatcher implements RocketMQListener {

    @Autowired
    private RedisBIamWebhookEndpointCache webhookEndpointCache;

    @Autowired
    private IBIamWebhookEventRecordClient webhookEventRecordClient;

    @Autowired
    private IBIamWebhookDeliveryTaskClient webhookDeliveryTaskClient;

    @Autowired
    private CustomerRocketMqPublisher customerRocketMqPublisher;

    @Override
    public ConsumeResult consume(MessageView messageView) {
        AtomicReference<ConsumeResult> result = new AtomicReference<>(ConsumeResult.SUCCESS);
        ConsumerWrapper.<MessageView>of(view -> result.set(dispatch(view))).accept(messageView);
        return result.get();
    }

    private ConsumeResult dispatch(MessageView messageView) {
        try {
            handleMessage(messageView);
            return ConsumeResult.SUCCESS;
        } catch (Exception e) {
            log.error("Webhook事件分发失败，等待MQ重投，messageId={}", messageView.getMessageId().toString(), e);
            return ConsumeResult.FAILURE;
        }
    }

    private void handleMessage(MessageView messageView) {
        AppContextHolder.getContext().setUserId(messageView.getProperties().get(USER_ID_KEY));

        WebhookEventRequestBody<?> requestBody = JSONUtil.toBean(getBody(messageView), WebhookEventRequestBody.class);
        log.info("WebhookEventDispatcher-接到事件消息={}", JSONUtil.toJsonStr(requestBody));
        if (null == requestBody.getEventType()) {
            log.warn("WebhookEventDispatcher-事件类型为空忽略消息，messageId={}", messageView.getMessageId().toString());
            return;
        }

        // 事件事实只存一份，业务 messageId 即投递幂等键
        String eventRecordId = webhookEventRecordClient.create(
                buildEventRecordInput(messageView, requestBody));

        List<BIamWebhookDeliveryTaskBatchCreateInputDto.BIamWebhookDeliveryTaskCreateInputDto> taskList =
                buildTaskList(eventRecordId, requestBody);
        if (CollectionUtil.isEmpty(taskList)) {
            log.info("WebhookEventDispatcher-无接收端订阅该事件，eventCode={} eventKey={}",
                    requestBody.getEventType().getCode(), requestBody.getMessageId());
            return;
        }

        BIamWebhookDeliveryTaskBatchCreateInputDto batchCreateInputDto = new BIamWebhookDeliveryTaskBatchCreateInputDto();
        batchCreateInputDto.setTaskList(taskList);
        List<BIamWebhookDeliveryTaskCreatedOutputDto> createdList =
                webhookDeliveryTaskClient.createBatch(batchCreateInputDto);
        if (CollectionUtil.isEmpty(createdList)) {
            log.info("WebhookEventDispatcher-投递任务均已存在，eventKey={}", requestBody.getMessageId());
            return;
        }

        for (BIamWebhookDeliveryTaskCreatedOutputDto created : createdList) {
            WebhookDeliveryMessage<Object> deliveryMessage = new WebhookDeliveryMessage<>(
                    created.getId(),
                    created.getWebhookEndpointId(),
                    requestBody.getMessageId(),
                    requestBody.getEventType(),
                    requestBody.getEventTime(),
                    1,
                    requestBody.getData());
            deliveryMessage.setAttemptType(BIamWebhookDeliveryAttemptTypeEnum.NORMAL);
            customerRocketMqPublisher.sendDelay(MqWebhookTopicConstant.WEBHOOK_DELIVERY_TOPIC, deliveryMessage, 0L);
        }
        log.info("WebhookEventDispatcher-事件分发完成，eventKey={} 接收端数={}",
                requestBody.getMessageId(), createdList.size());
    }

    private BIamWebhookEventRecordCreateInputDto buildEventRecordInput(MessageView messageView,
                                                                       WebhookEventRequestBody<?> requestBody) {
        BIamWebhookEventRecordCreateInputDto inputDto = new BIamWebhookEventRecordCreateInputDto();
        inputDto.setEventCode(requestBody.getEventType().getCode());
        inputDto.setEventKey(requestBody.getMessageId());
        // 原始 MQ 消息ID取 Broker 生成的ID，便于与 RocketMQ 控制台对账
        inputDto.setMessageId(messageView.getMessageId().toString());
        inputDto.setTraceId(requestBody.getTraceId());
        inputDto.setEventTime(requestBody.getEventTime());
        inputDto.setPayload(requestBody.getData());
        return inputDto;
    }

    private List<BIamWebhookDeliveryTaskBatchCreateInputDto.BIamWebhookDeliveryTaskCreateInputDto> buildTaskList(
            String eventRecordId,
            WebhookEventRequestBody<?> requestBody) {
        List<String> endpointIdList = webhookEndpointCache.listAllId();
        if (CollectionUtil.isEmpty(endpointIdList)) {
            return new ArrayList<>(0);
        }

        List<BIamWebhookDeliveryTaskBatchCreateInputDto.BIamWebhookDeliveryTaskCreateInputDto> taskList =
                new ArrayList<>(endpointIdList.size());
        for (String endpointId : endpointIdList) {
            BIamWebhookEndpointCacheOutputDto endpoint = webhookEndpointCache.getByEndpointId(endpointId);
            if (!isDeliverable(endpoint, requestBody)) {
                continue;
            }

            BIamWebhookDeliveryTaskBatchCreateInputDto.BIamWebhookDeliveryTaskCreateInputDto task =
                    new BIamWebhookDeliveryTaskBatchCreateInputDto.BIamWebhookDeliveryTaskCreateInputDto();
            task.setWebhookEndpointId(endpointId);
            task.setEventRecordId(eventRecordId);
            task.setEventCode(requestBody.getEventType().getCode());
            taskList.add(task);
        }
        return taskList;
    }

    /**
     * 接收端可投递：启用、未暂停、订阅了该事件
     */
    private boolean isDeliverable(BIamWebhookEndpointCacheOutputDto endpoint,
                                  WebhookEventRequestBody<?> requestBody) {
        if (null == endpoint) {
            return false;
        }
        if (StatusEnum.ENABLE != endpoint.getStatus() || Boolean.TRUE.equals(endpoint.getPauseFlag())) {
            return false;
        }
        if (StrUtil.isNotBlank(requestBody.getClientId())
                && !requestBody.getClientId().equals(endpoint.getClientId())) {
            return false;
        }

        List<BIamWebhookEndpointCacheOutputDto.EventSubscription> subscriptionList =
                endpoint.getEventSubscriptions();
        if (CollectionUtil.isEmpty(subscriptionList)) {
            return false;
        }

        String eventCode = requestBody.getEventType().getCode();
        return subscriptionList.stream()
                .anyMatch(subscription -> eventCode.equals(subscription.getCode())
                        && BIamWebhookSubscriptionActionEnum.SUBSCRIBE == subscription.getAction());
    }

    private String getBody(MessageView messageView) {
        ByteBuffer body = messageView.getBody();
        byte[] bytes = new byte[body.remaining()];
        body.get(bytes);
        return new String(bytes, StandardCharsets.UTF_8);
    }

}
