package com.machine.service.iam.biam.webhook.dao.mapper.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.machine.sdk.base.envm.biam.webhook.BIamWebhookDeliveryTaskStatusEnum;
import com.machine.starter.mybatis.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("t_biam_webhook_delivery_task")
public class BIamWebhookDeliveryTaskEntity extends BaseEntity {

    /**
     * 事件记录ID（t_biam_webhook_event_record.id）
     */
    @TableField("event_record_id")
    private String eventRecordId;

    /**
     * Webhook 接收端ID
     */
    @TableField("webhook_endpoint_id")
    private String webhookEndpointId;

    /**
     * 事件编码快照，列表与统计的筛选维度
     */
    @TableField("event_code")
    private String eventCode;

    /**
     * 业务事件唯一标识，非表字段：列表查询由事件记录 join 得到
     */
    @TableField(exist = false)
    private String eventKey;

    /**
     * 投递任务状态
     */
    @TableField("status")
    private BIamWebhookDeliveryTaskStatusEnum status;

    /**
     * 已执行的 HTTP 请求次数
     */
    @TableField("attempt_count")
    private Integer attemptCount;

    /**
     * 最近一次投递时间
     */
    @TableField("last_attempt_time")
    private Long lastAttemptTime;

    /**
     * 下一次重试时间
     */
    @TableField("next_retry_time")
    private Long nextRetryTime;

    /**
     * 投递成功时间
     */
    @TableField("success_time")
    private Long successTime;
}
