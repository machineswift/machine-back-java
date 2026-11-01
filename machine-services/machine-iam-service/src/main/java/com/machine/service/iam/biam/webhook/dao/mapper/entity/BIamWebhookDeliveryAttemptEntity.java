package com.machine.service.iam.biam.webhook.dao.mapper.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.machine.sdk.base.envm.biam.webhook.BIamWebhookDeliveryAttemptResultEnum;
import com.machine.sdk.base.envm.biam.webhook.BIamWebhookDeliveryAttemptTypeEnum;
import com.machine.starter.mybatis.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("t_biam_webhook_delivery_attempt")
public class BIamWebhookDeliveryAttemptEntity extends BaseEntity {

    /**
     * 投递任务ID
     */
    @TableField("delivery_task_id")
    private String deliveryTaskId;

    /**
     * Webhook 接收端ID
     */
    @TableField("webhook_endpoint_id")
    private String webhookEndpointId;

    /**
     * 执行序号，从1开始递增
     */
    @TableField("attempt_no")
    private Integer attemptNo;

    /**
     * 执行类型
     */
    @TableField("attempt_type")
    private BIamWebhookDeliveryAttemptTypeEnum attemptType;

    /**
     * 请求发起时间
     */
    @TableField("request_time")
    private Long requestTime;

    /**
     * 请求唯一标识，用于与接收端对账
     */
    @TableField("request_id")
    private String requestId;

    /**
     * 链路追踪ID
     */
    @TableField("trace_id")
    private String traceId;

    /**
     * 响应接收时间
     */
    @TableField("response_time")
    private Long responseTime;

    /**
     * 单次 HTTP 请求耗时（毫秒）
     */
    @TableField("duration_ms")
    private Long durationMs;

    /**
     * HTTP 响应状态码
     */
    @TableField("response_status")
    private Integer responseStatus;

    /**
     * 响应体
     */
    @TableField("response_body")
    private String responseBody;

    /**
     * 执行结果
     */
    @TableField("result")
    private BIamWebhookDeliveryAttemptResultEnum result;

    /**
     * 错误信息
     */
    @TableField("error_message")
    private String errorMessage;
}
