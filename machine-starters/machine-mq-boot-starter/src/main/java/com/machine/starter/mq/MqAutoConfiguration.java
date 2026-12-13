package com.machine.starter.mq;

import com.machine.starter.mq.producer.BiamWebhookEventPublisher;
import com.machine.starter.mq.producer.CustomerRocketMqPublisher;
import com.machine.starter.mq.producer.DataBrandIndexEventPublisher;
import com.machine.starter.mq.support.MqTransactionChecker;
import com.machine.starter.redis.caffeine.CaffeineCacheRegisteredClient;
import org.apache.rocketmq.client.apis.producer.TransactionChecker;
import org.apache.rocketmq.client.autoconfigure.RocketMQAutoConfiguration;
import org.apache.rocketmq.client.core.RocketMQClientTemplate;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@AutoConfigureAfter(RocketMQAutoConfiguration.class)
public class MqAutoConfiguration {

    @Bean(name = "customerRocketMqPublisher")
    public CustomerRocketMqPublisher customerRocketMqPublisher(RocketMQClientTemplate rocketMQClientTemplate) {
        return new CustomerRocketMqPublisher(rocketMQClientTemplate);
    }

    @Bean(name = "biamWebhookEventPublisher")
    public BiamWebhookEventPublisher biamWebhookEventPublisher(CustomerRocketMqPublisher customerRocketMqPublisher,
                                                               CaffeineCacheRegisteredClient caffeineCacheRegisteredClient) {
        return new BiamWebhookEventPublisher(customerRocketMqPublisher, caffeineCacheRegisteredClient);
    }

    @Bean(name = "dataBrandIndexEventPublisher")
    public DataBrandIndexEventPublisher dataBrandIndexEventPublisher(CustomerRocketMqPublisher customerRocketMqPublisher) {
        return new DataBrandIndexEventPublisher(customerRocketMqPublisher);
    }

    @Bean
    @ConditionalOnBean(name = RocketMQAutoConfiguration.ROCKETMQ_TEMPLATE_DEFAULT_GLOBAL_NAME)
    @ConditionalOnMissingBean(TransactionChecker.class)
    public MqTransactionChecker customerMqTransactionChecker() {
        return new MqTransactionChecker();
    }

}

