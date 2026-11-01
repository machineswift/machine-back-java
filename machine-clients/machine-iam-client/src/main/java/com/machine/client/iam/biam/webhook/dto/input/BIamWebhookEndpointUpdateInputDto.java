package com.machine.client.iam.biam.webhook.dto.input;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.ToString;

@Data
public class BIamWebhookEndpointUpdateInputDto {

    @NotBlank(message = "id不能为空")
    private String id;

    @NotBlank(message = "接收端名称不能为空")
    private String name;

    @NotBlank(message = "关联客户端id不能为空")
    private String clientId;

    @NotBlank(message = "接收地址不能为空")
    private String endpointUrl;

    @ToString.Exclude
    @Schema(description = "签名密钥（为空则不修改）")
    private String endpointSecret;

    /**
     * 重试策略（JSON）
     */
    private Object retryPolicy;

    /**
     * 描述
     */
    private String description;
}
