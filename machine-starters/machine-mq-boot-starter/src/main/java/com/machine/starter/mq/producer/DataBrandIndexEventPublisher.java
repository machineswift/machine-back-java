package com.machine.starter.mq.producer;

import cn.hutool.core.util.StrUtil;
import com.machine.starter.mq.constant.MqBusinessTopicConstant;
import com.machine.starter.mq.producer.event.BrandIndexChangedEvent;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DataBrandIndexEventPublisher {

    private final CustomerRocketMqPublisher rocketMqPublisher;

    public DataBrandIndexEventPublisher(CustomerRocketMqPublisher rocketMqPublisher) {
        this.rocketMqPublisher = rocketMqPublisher;
    }

    public void publish(String brandId) {
        if (StrUtil.isBlank(brandId)) {
            return;
        }
        rocketMqPublisher.sendInTransaction(MqBusinessTopicConstant.TOPIC_BRAND_INDEX_SYNC,
                BrandIndexChangedEvent.of(brandId));
    }

}
