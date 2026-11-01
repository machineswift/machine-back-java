package com.machine.starter.mq.producer;

import cn.hutool.json.JSONUtil;
import com.machine.sdk.base.context.AppContextHolder;
import com.machine.starter.mq.support.MqTransactionHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.apis.ClientException;
import org.apache.rocketmq.client.apis.producer.SendReceipt;
import org.apache.rocketmq.client.apis.producer.Transaction;
import org.apache.rocketmq.client.common.Pair;
import org.apache.rocketmq.client.core.RocketMQClientTemplate;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

import static com.machine.sdk.base.constant.ContextConstant.USER_ID_KEY;

/**
 * RocketMQ 消息发送模板
 */
@Slf4j
public class CustomerRocketMqPublisher {

    private final RocketMQClientTemplate rocketMQClientTemplate;

    public CustomerRocketMqPublisher(RocketMQClientTemplate rocketMQClientTemplate) {
        this.rocketMQClientTemplate = rocketMQClientTemplate;
    }

    /**
     * 立即发送消息
     */
    public <T> void sendNow(String topic,
                            T payload) {
        log.info("发送消息到MQ，topic={} payload={}", topic, JSONUtil.toJsonStr(payload));
        rocketMQClientTemplate.convertAndSend(topic, payload, buildHeaders());
    }

    /**
     * 延迟消息发送
     */
    public <T> void sendDelay(String topic,
                              T payload,
                              long delaySeconds) {
        Map<String, Object> headers = buildHeaders();
        Message<?> message = MessageBuilder.withPayload(payload).copyHeaders(headers).build();
        log.info("发送延迟消息到MQ，topic={} delaySeconds={} payload={}",
                topic, delaySeconds, JSONUtil.toJsonStr(payload));
        rocketMQClientTemplate.syncSendDelayMessage(topic, message, Duration.ofSeconds(delaySeconds));
    }

    /**
     * 事务消息发送
     */
    public <T> void sendInTransaction(String topic,
                                      T payload) {
        Map<String, Object> headers = buildHeaders();
        Message<?> message = MessageBuilder.withPayload(payload).copyHeaders(headers).build();
        Pair<SendReceipt, Transaction> pair = rocketMQClientTemplate.sendTransactionMessage(topic, message);
        log.info("发送事务消息半消息到MQ，topic={} messageId={} payload={}",
                topic, pair.getSendReceipt().getMessageId(), JSONUtil.toJsonStr(payload));

        MqTransactionHelper.afterCommit(
                () -> commitTransaction(topic, pair.getTransaction()),
                () -> rollbackTransaction(topic, pair.getTransaction()));
    }

    private void commitTransaction(String topic,
                                   Transaction transaction) {
        try {
            transaction.commit();
        } catch (ClientException e) {
            log.error("提交MQ事务消息失败，等待Broker回查，topic={}", topic, e);
        }
    }

    private void rollbackTransaction(String topic,
                                     Transaction transaction) {
        try {
            transaction.rollback();
        } catch (ClientException e) {
            log.error("回滚MQ事务消息失败，topic={}", topic, e);
        }
    }

    private Map<String, Object> buildHeaders() {
        Map<String, Object> headers = new HashMap<>(2);
        headers.put(USER_ID_KEY, AppContextHolder.getContext().getUserId());
        return headers;
    }

}
