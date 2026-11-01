package com.machine.app.iam.biam.webhook.controller.vo.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Schema
@NoArgsConstructor
public class BIamWebhookMonitorOverviewQueryRequestVo {

    @Schema(description = "开始时间（毫秒时间戳），不传默认最近24小时")
    private Long startTime;

    @Schema(description = "结束时间（毫秒时间戳），不传默认当前时间")
    private Long endTime;

    @Schema(description = "Webhook 接收端ID")
    private String webhookEndpointId;

    @Schema(description = "事件编码")
    private String eventCode;
}
