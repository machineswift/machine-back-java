package com.machine.client.iam.biam.webhook.dto.output;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Schema
@NoArgsConstructor
public class BIamWebhookDeliveryAttemptTrendOutputDto {

    @Schema(description = "统计时间桶开始时间（毫秒时间戳）")
    private Long bucketTime;

    @Schema(description = "HTTP 请求尝试次数")
    private Long attemptCount;

    @Schema(description = "HTTP 请求失败次数")
    private Long failureCount;

    @Schema(description = "HTTP 请求超时次数")
    private Long timeoutCount;
}
