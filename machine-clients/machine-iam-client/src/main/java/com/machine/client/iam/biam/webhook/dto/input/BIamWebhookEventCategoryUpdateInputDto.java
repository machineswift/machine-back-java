package com.machine.client.iam.biam.webhook.dto.input;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class BIamWebhookEventCategoryUpdateInputDto {

    @NotBlank(message = "id不能为空")
    private String id;

    @NotBlank(message = "名称不能为空")
    private String name;

    /**
     * 排序
     */
    private Long sort;
}
