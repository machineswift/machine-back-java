package com.machine.client.iam.biam.webhook.dto.input;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class BIamWebhookEndpointUpdatePauseInputDto {

    @NotBlank(message = "id不能为空")
    private String id;

    @NotNull(message = "是否暂停不能为空")
    private Boolean pauseFlag;
}
