package com.machine.client.iam.biam.webhook.dto.input;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class BIamWebhookDeliveryTaskRepairInputDto {

    @NotNull(message = "单次修复数量不能为空")
    @Min(value = 1, message = "单次修复数量从1开始")
    @Schema(description = "单次最多修复的任务数")
    private Integer limit;

    @Schema(description = "判定任务卡死的静默秒数，默认 120")
    private Long stuckSeconds;

    @Schema(description = "任务创建超过该小时数仍未投递则置为已过期，默认 168（7天）")
    private Long expireHours;
}
