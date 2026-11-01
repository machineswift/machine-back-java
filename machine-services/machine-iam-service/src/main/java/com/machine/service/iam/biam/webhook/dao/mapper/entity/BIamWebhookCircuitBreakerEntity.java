package com.machine.service.iam.biam.webhook.dao.mapper.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import com.machine.sdk.base.envm.biam.webhook.BIamWebhookCircuitBreakerStateEnum;
import com.machine.starter.mybatis.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Webhook 熔断器状态
 */
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("t_biam_webhook_circuit_breaker")
public class BIamWebhookCircuitBreakerEntity extends BaseEntity {

    /**
     * Webhook 接收端ID
     */
    @TableField("webhook_endpoint_id")
    private String webhookEndpointId;

    /**
     * 熔断状态
     */
    @TableField("circuit_state")
    private BIamWebhookCircuitBreakerStateEnum circuitState;

    @TableField("open_count")
    private Integer openCount;

    @TableField("opened_at")
    private Long openedAt;

    /**
     * 连续失败次数，成功时清零
     */
    @TableField("consecutive_failures")
    private Integer consecutiveFailures;

    /**
     * 连续成功次数，失败时清零
     */
    @TableField("consecutive_successes")
    private Integer consecutiveSuccesses;

    /**
     * 半开状态下已放行且未回执的探测请求数
     */
    @TableField("half_open_calls")
    private Integer halfOpenCalls;

    /**
     * 连续失败阈值
     */
    @TableField("failure_threshold")
    private Integer failureThreshold;

    /**
     * 失败率阈值（%）
     */
    @TableField("failure_rate_threshold")
    private BigDecimal failureRateThreshold;

    /**
     * 触发失败率判断的最小请求数
     */
    @TableField("minimum_request_count")
    private Integer minimumRequestCount;

    /**
     * 失败率统计窗口（秒）
     */
    @TableField("failure_window_seconds")
    private Integer failureWindowSeconds;

    /**
     * OPEN 状态持续时间（秒）
     */
    @TableField("open_duration_seconds")
    private Integer openDurationSeconds;

    /**
     * HALF_OPEN 状态允许的最大探测请求数
     */
    @TableField("half_open_max_calls")
    private Integer halfOpenMaxCalls;

    /**
     * HALF_OPEN 探测成功数达到后恢复为 CLOSED
     */
    @TableField("half_open_success_threshold")
    private Integer halfOpenSuccessThreshold;

    /**
     * HALF_OPEN 探测失败数达到后回到 OPEN
     */
    @TableField("half_open_failure_threshold")
    private Integer halfOpenFailureThreshold;

    /**
     * 最近一次失败时间
     */
    @TableField("last_failure_time")
    private Long lastFailureTime;

    /**
     * 最近一次成功时间
     */
    @TableField("last_success_time")
    private Long lastSuccessTime;

    /**
     * 最近一次失败原因
     */
    @TableField("last_failure_reason")
    private String lastFailureReason;

    @Version
    @TableField("version")
    private Long version;
}
