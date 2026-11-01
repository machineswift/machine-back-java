package com.machine.app.iam.biam.webhook.controller.vo.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Schema
@NoArgsConstructor
public class BIamWebhookDeliveryTaskBatchRetryRequestVo {

    @NotEmpty(message = "投递任务ID不能为空")
    @Size(max = 200, message = "单次最多重新投递200条任务")
    @Schema(description = "投递任务ID集合", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<String> idList;
}
