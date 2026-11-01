package com.machine.service.iam.biam.webhook.dao.mapper.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.machine.starter.mybatis.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("t_biam_webhook_event_category_subscription")
public class BIamWebhookEventCategorySubscriptionEntity extends BaseEntity {

    /**
     * Webhook 接收端ID
     */
    @TableField("webhook_endpoint_id")
    private String webhookEndpointId;

    /**
     * 事件分类ID
     */
    @TableField("category_id")
    private String categoryId;
}
