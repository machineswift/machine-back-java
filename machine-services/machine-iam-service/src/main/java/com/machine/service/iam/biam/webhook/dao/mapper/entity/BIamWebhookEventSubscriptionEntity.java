package com.machine.service.iam.biam.webhook.dao.mapper.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.machine.sdk.base.envm.biam.webhook.BIamWebhookSubscriptionActionEnum;
import com.machine.starter.mybatis.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("t_biam_webhook_event_subscription")
public class BIamWebhookEventSubscriptionEntity extends BaseEntity {

    /**
     * Webhook 接收端ID
     */
    @TableField("webhook_endpoint_id")
    private String webhookEndpointId;

    /**
     * 事件定义ID
     */
    @TableField("event_id")
    private String eventId;

    /**
     * 订阅动作
     */
    @TableField("action")
    private BIamWebhookSubscriptionActionEnum action;
}
