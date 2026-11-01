package com.machine.client.iam.biam.webhook.dto.output;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Schema
@NoArgsConstructor
public class BIamWebhookDeliveryTaskTrendOutputDto {

    @Schema(description = "统计时间桶开始时间（毫秒时间戳）")
    private Long bucketTime;

    @Schema(description = "创建任务数")
    private Long createdTaskCount;

    @Schema(description = "成功任务数，按任务创建时间归属时间桶")
    private Long successTaskCount;
}
