package com.machine.app.iam.biam.webhook.controller.vo.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Schema
@NoArgsConstructor
public class BIamWebhookEndpointUpdatePauseRequestVo {

    @NotBlank(message = "id不能为空")
    @Schema(description = "id", requiredMode = Schema.RequiredMode.REQUIRED)
    private String id;

    @NotNull(message = "是否暂停不能为空")
    @Schema(description = "是否人工暂停投递，TRUE:暂停 FALSE:正常", requiredMode = Schema.RequiredMode.REQUIRED)
    private Boolean pauseFlag;
}
