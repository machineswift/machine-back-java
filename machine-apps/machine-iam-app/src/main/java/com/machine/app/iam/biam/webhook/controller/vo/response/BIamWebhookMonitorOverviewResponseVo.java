package com.machine.app.iam.biam.webhook.controller.vo.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Schema
@NoArgsConstructor
public class BIamWebhookMonitorOverviewResponseVo {

    @Schema(description = "时间范围内创建的投递任务数")
    private Long totalTaskCount;

    @Schema(description = "时间范围内投递成功的任务数")
    private Long successTaskCount;

    @Schema(description = "时间范围内最终失败的任务数（FAILED）")
    private Long failedTaskCount;

    @Schema(description = "时间范围内已过期的任务数")
    private Long expiredTaskCount;

    @Schema(description = "时间范围内已取消的任务数")
    private Long cancelledTaskCount;

    @Schema(description = "时间范围内因接收端不可投递而暂停的任务数（PAUSED）")
    private Long pausedTaskCount;

    @Schema(description = "投递成功率（%）= SUCCESS / (SUCCESS + FAILED + EXPIRED + CANCELED)，保留两位小数")
    private BigDecimal successRate;

    @Schema(description = "当前待处理任务数（PENDING）")
    private Long pendingTaskCount;

    @Schema(description = "最老待处理任务的创建时间（毫秒时间戳），无待处理任务时为空")
    private Long oldestPendingTime;

    @Schema(description = "最老待处理任务已等待时长（秒），无待处理任务时为空")
    private Long oldestPendingAgeSeconds;

    @Schema(description = "当前熔断状态为 OPEN 的接收端数")
    private Long openCircuitCount;

    @Schema(description = "当前熔断状态为 HALF_OPEN 的接收端数")
    private Long halfOpenCircuitCount;

    @Schema(description = "已启用接收端数")
    private Long enabledEndpointCount;

    @Schema(description = "已禁用接收端数")
    private Long disabledEndpointCount;

    @Schema(description = "人工暂停投递的接收端数")
    private Long pausedEndpointCount;
}
