package com.machine.app.mq.brand;

import cn.hutool.json.JSONUtil;
import com.machine.app.mq.brand.business.IBrandIndexSyncBusiness;
import com.machine.sdk.base.context.AppContextHolder;
import com.machine.starter.mq.constant.MqBusinessTopicConstant;
import com.machine.starter.mq.producer.event.BrandIndexChangedEvent;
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
import java.util.concurrent.atomic.AtomicReference;

import static com.machine.sdk.base.constant.ContextConstant.USER_ID_KEY;

@Slf4j
@Component
@RocketMQMessageListener(
        topic = MqBusinessTopicConstant.TOPIC_BRAND_INDEX_SYNC,
        consumerGroup = MqBusinessTopicConstant.GROUP_BRAND_INDEX_SYNC)
public class BrandIndexSyncConsumer implements RocketMQListener {

    @Autowired
    private IBrandIndexSyncBusiness brandIndexSyncBusiness;

    @Override
    public ConsumeResult consume(MessageView messageView) {
        AtomicReference<ConsumeResult> result = new AtomicReference<>(ConsumeResult.SUCCESS);
        ConsumerWrapper.<MessageView>of(view -> result.set(handleMessage(view))).accept(messageView);
        return result.get();
    }

    private ConsumeResult handleMessage(MessageView messageView) {
        String body = getBody(messageView);
        String userId = messageView.getProperties().get(USER_ID_KEY);
        AppContextHolder.getContext().setUserId(userId);
        try {
            BrandIndexChangedEvent event = JSONUtil.toBean(body, BrandIndexChangedEvent.class);
            log.info("品牌索引同步消息，body={}", body);
            brandIndexSyncBusiness.sync(event.getBrandId());
            return ConsumeResult.SUCCESS;
        } catch (Exception e) {
            log.error("品牌索引同步失败，body={}", body, e);
            return ConsumeResult.FAILURE;
        } finally {
            AppContextHolder.getContext().clear();
        }
    }

    private String getBody(MessageView messageView) {
        ByteBuffer body = messageView.getBody();
        byte[] bytes = new byte[body.remaining()];
        body.get(bytes);
        return new String(bytes, StandardCharsets.UTF_8);
    }

}
