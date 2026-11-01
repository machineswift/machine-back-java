package com.machine.client.iam.biam.webhook.dto.input;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class BIamWebhookDeliveryTaskBatchCreateInputDto {

    @Valid
    @NotEmpty(message = "投递任务不能为空")
    @Schema(description = "投递任务集合")
    private List<BIamWebhookDeliveryTaskCreateInputDto> taskList;

    @Data
    public static class BIamWebhookDeliveryTaskCreateInputDto {

        @NotBlank(message = "接收端Id不能为空")
        @Schema(description = "Webhook 接收端Id")
        private String webhookEndpointId;

        @NotBlank(message = "事件记录Id不能为空")
        @Schema(description = "事件记录Id")
        private String eventRecordId;

        @NotBlank(message = "事件编码不能为空")
        @Schema(description = "事件编码")
        private String eventCode;
    }
}
