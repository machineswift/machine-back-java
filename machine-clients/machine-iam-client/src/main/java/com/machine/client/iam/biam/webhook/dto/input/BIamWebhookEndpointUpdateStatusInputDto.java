package com.machine.client.iam.biam.webhook.dto.input;

import com.machine.sdk.base.envm.base.StatusEnum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class BIamWebhookEndpointUpdateStatusInputDto {

    @NotBlank(message = "id不能为空")
    private String id;

    @NotNull(message = "状态不能为空")
    private StatusEnum status;
}
