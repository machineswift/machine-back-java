package com.machine.client.iam.biam.webhook.dto.input;

import com.machine.sdk.base.envm.biam.webhook.BIamWebhookDeliveryAttemptResultEnum;
import com.machine.sdk.base.envm.biam.webhook.BIamWebhookDeliveryAttemptTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class BIamWebhookDeliveryAttemptRecordInputDto {

    @NotBlank(message = "投递任务Id不能为空")
    @Schema(description = "投递任务Id")
    private String deliveryTaskId;

    @NotBlank(message = "接收端Id不能为空")
    @Schema(description = "Webhook 接收端Id")
    private String webhookEndpointId;

    @NotNull(message = "执行序号不能为空")
    @Min(value = 1, message = "执行序号从1开始")
    @Schema(description = "执行序号，从1开始递增")
    private Integer attemptNo;

    @NotNull(message = "执行结果不能为空")
    @Schema(description = "执行结果")
    private BIamWebhookDeliveryAttemptResultEnum result;

    @NotNull(message = "是否还有重试不能为空")
    @Schema(description = "失败后是否还有后续重试")
    private Boolean hasNextRetry;

    @Schema(description = "投递类型（BIamWebhookDeliveryAttemptTypeEnum），为空时按序号推断")
    private BIamWebhookDeliveryAttemptTypeEnum attemptType;

    @Schema(description = "下一次重试时间（Unix 时间戳），仅有后续重试时写入")
    private Long nextRetryTime;

    @Schema(description = "请求发起时间")
    private Long requestTime;

    @Schema(description = "请求唯一标识")
    private String requestId;

    @Schema(description = "链路追踪ID")
    private String traceId;

    @Schema(description = "响应接收时间")
    private Long responseTime;

    @Schema(description = "单次请求耗时（毫秒）")
    private Long durationMs;

    @Schema(description = "HTTP 响应状态码")
    private Integer responseStatus;

    @Schema(description = "响应体")
    private String responseBody;

    @Schema(description = "错误信息")
    private String errorMessage;
}
