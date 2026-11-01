package com.machine.client.iam.biam.webhook.dto.input;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class BIamWebhookEventCategoryUpdateParentInputDto {

    @NotBlank(message = "id不能为空")
    private String id;

    @NotBlank(message = "父id不能为空")
    private String parentId;
}
