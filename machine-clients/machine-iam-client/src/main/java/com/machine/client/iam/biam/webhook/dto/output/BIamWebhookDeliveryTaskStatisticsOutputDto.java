package com.machine.client.iam.biam.webhook.dto.output;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Schema
@NoArgsConstructor
public class BIamWebhookDeliveryTaskStatisticsOutputDto {

    @Schema(description = "时间范围内创建的投递任务数")
    private Long totalTaskCount;

    @Schema(description = "时间范围内投递成功的任务数")
    private Long successTaskCount;

    @Schema(description = "时间范围内最终失败的任务数")
    private Long failedTaskCount;

    @Schema(description = "时间范围内已过期的任务数")
    private Long expiredTaskCount;

    @Schema(description = "时间范围内已取消的任务数")
    private Long cancelledTaskCount;

    @Schema(description = "时间范围内因接收端不可投递而暂停的任务数")
    private Long pausedTaskCount;

    @Schema(description = "当前待处理任务数")
    private Long pendingTaskCount;

    @Schema(description = "最老待处理任务的创建时间（毫秒时间戳），无待处理任务时为空")
    private Long oldestPendingTime;
}
