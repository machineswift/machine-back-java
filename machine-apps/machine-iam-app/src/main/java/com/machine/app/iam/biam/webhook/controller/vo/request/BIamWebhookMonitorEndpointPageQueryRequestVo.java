package com.machine.app.iam.biam.webhook.controller.vo.request;

import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.sdk.base.envm.biam.webhook.BIamWebhookCircuitBreakerStateEnum;
import com.machine.sdk.base.model.request.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@Schema
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class BIamWebhookMonitorEndpointPageQueryRequestVo extends PageRequest {

    @Schema(description = "接收端编码（模糊查询）")
    private String webhookEndpointCode;

    @Schema(description = "接收端状态")
    private StatusEnum endpointStatus;

    @Schema(description = "是否人工暂停投递")
    private Boolean pauseFlag;

    @Schema(description = "熔断状态")
    private BIamWebhookCircuitBreakerStateEnum circuitState;

    @Schema(description = "是否存在待处理任务（PENDING）")
    private Boolean hasPendingTask;
}
