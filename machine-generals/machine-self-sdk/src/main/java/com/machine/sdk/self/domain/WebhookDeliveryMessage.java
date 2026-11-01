package com.machine.sdk.self.domain;

import com.machine.sdk.base.envm.biam.webhook.BIamWebhookDeliveryAttemptTypeEnum;
import com.machine.sdk.self.envm.EventTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;
/**
 * Webhook 投递消息（一条消息对应一次投递尝试）
 */
@Data
@Schema
@NoArgsConstructor
public class WebhookDeliveryMessage<T> {

    @NotBlank(message = "投递任务Id不能为空")
    @Schema(description = "投递任务Id")
    private String deliveryTaskId;

    @NotBlank(message = "接收端Id不能为空")
    @Schema(description = "Webhook 接收端Id")
    private String webhookEndpointId;

    @NotBlank(message = "事件幂等键不能为空")
    @Schema(description = "事件幂等键，同一次事件的多次投递保持一致")
    private String eventKey;

    @NotNull(message = "事件类型不能为空")
    @Schema(description = "事件类型（EventTypeEnum）")
    private EventTypeEnum eventType;

    @NotNull(message = "事件发生的时间不能为空")
    @Schema(description = "事件发生的时间")
    private Long eventTime;

    @NotNull(message = "投递序号不能为空")
    @Min(value = 1, message = "投递序号从1开始")
    @Schema(description = "本次投递序号，从1开始")
    private Integer attemptNo;

    @Schema(description = "投递类型（BIamWebhookDeliveryAttemptTypeEnum），默认 NORMAL")
    private BIamWebhookDeliveryAttemptTypeEnum attemptType;

    @NotNull(message = "数据不能为空")
    @Schema(description = "数据")
    private T data;

    public WebhookDeliveryMessage(String deliveryTaskId,
                                  String webhookEndpointId,
                                  String eventKey,
                                  EventTypeEnum eventType,
                                  Long eventTime,
                                  Integer attemptNo,
                                  T data) {
        this.deliveryTaskId = deliveryTaskId;
        this.webhookEndpointId = webhookEndpointId;
        this.eventKey = eventKey;
        this.eventType = eventType;
        this.eventTime = eventTime;
        this.attemptNo = attemptNo;
        this.data = data;
    }
}
