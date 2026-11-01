package com.machine.client.iam.biam.webhook.dto.output;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Schema
@NoArgsConstructor
public class BIamWebhookDeliveryAttemptEndpointStatisticsOutputDto {

    @Schema(description = "Webhook 接收端ID")
    private String webhookEndpointId;

    @Schema(description = "已结束的请求数（SUCCESS、FAILED、TIMEOUT）")
    private Long requestCount;

    @Schema(description = "成功请求数")
    private Long successCount;

    @Schema(description = "失败请求数（含超时）")
    private Long failureCount;

}
