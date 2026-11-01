package com.machine.client.iam.biam.webhook.dto.input;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class BIamWebhookEventUpdateInputDto {

    @NotBlank(message = "id不能为空")
    private String id;

    @NotBlank(message = "事件分类id不能为空")
    private String categoryId;

    @NotBlank(message = "事件编码不能为空")
    private String code;

    @NotBlank(message = "事件名称不能为空")
    private String name;

    /**
     * 事件载荷结构定义（JSON）
     */
    private Object payloadSchema;

    /**
     * 排序
     */
    private Long sort;

    /**
     * 事件描述
     */
    private String description;
}
