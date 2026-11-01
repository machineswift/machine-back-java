package com.machine.starter.mq.support;

import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.annotation.RocketMQTransactionListener;
import org.apache.rocketmq.client.apis.message.MessageView;
import org.apache.rocketmq.client.apis.producer.TransactionChecker;
import org.apache.rocketmq.client.apis.producer.TransactionResolution;

/**
 * MQ 事务消息回查
 */
@Slf4j
@RocketMQTransactionListener
public class MqTransactionChecker implements TransactionChecker {

    @Override
    public TransactionResolution check(MessageView messageView) {
        log.warn("MQ事务消息回查，默认提交，messageId={} topic={}",
                messageView.getMessageId(), messageView.getTopic());
        return TransactionResolution.COMMIT;
    }
}
