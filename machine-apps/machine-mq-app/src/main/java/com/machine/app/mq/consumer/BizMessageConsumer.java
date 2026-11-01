package com.machine.app.mq.consumer;

import cn.hutool.json.JSONUtil;
import com.machine.client.data.message.IDataAppMessageClient;
import com.machine.client.data.message.dto.input.AppMessageSendInputDto;
import com.machine.sdk.base.context.AppContextHolder;
import com.machine.starter.mq.constant.MqTopicConstant;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.annotation.RocketMQMessageListener;
import org.apache.rocketmq.client.apis.consumer.ConsumeResult;
import org.apache.rocketmq.client.apis.message.MessageView;
import org.apache.rocketmq.client.core.RocketMQListener;
import org.apache.skywalking.apm.toolkit.trace.ConsumerWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

import static com.machine.sdk.base.constant.ContextConstant.USER_ID_KEY;


@Slf4j
@Component
@Profile("!LOCAL")
@RocketMQMessageListener(
        topic = MqTopicConstant.TOPIC_BUSINESS_MESSAGE,
        consumerGroup = MqTopicConstant.GROUP_BUSINESS_MESSAGE)
public class BizMessageConsumer implements RocketMQListener {

    @Autowired
    private IDataAppMessageClient messageClient;

    @Override
    public ConsumeResult consume(MessageView messageView) {
        ConsumerWrapper.<MessageView>of(this::handleMessage).accept(messageView);
        return ConsumeResult.SUCCESS;
    }

    private void handleMessage(MessageView messageView) {
        AppContextHolder.getContext().setUserId(messageView.getProperties().get(USER_ID_KEY));

        AppMessageSendInputDto inputDto = JSONUtil.toBean(getBody(messageView), AppMessageSendInputDto.class);
        log.info("businessMessageConsumer-接到消息={}", JSONUtil.toJsonStr(inputDto));
        messageClient.sendMessage(inputDto);
    }

    private String getBody(MessageView messageView) {
        ByteBuffer body = messageView.getBody();
        byte[] bytes = new byte[body.remaining()];
        body.get(bytes);
        return new String(bytes, StandardCharsets.UTF_8);
    }

}
