package com.machine.client.iam.biam.webhook.dto.input;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class BIamWebhookEventCategoryCreateInputDto {

    @NotBlank(message = "父id不能为空")
    private String parentId;

    @NotBlank(message = "名称不能为空")
    private String name;

    /**
     * 排序
     */
    private Long sort;
}
