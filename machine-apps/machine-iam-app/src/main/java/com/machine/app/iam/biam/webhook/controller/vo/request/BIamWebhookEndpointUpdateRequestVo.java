package com.machine.app.iam.biam.webhook.controller.vo.request;

import com.machine.sdk.base.annotation.StrongPassword;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@Schema
@NoArgsConstructor
public class BIamWebhookEndpointUpdateRequestVo {

    @NotBlank(message = "id不能为空")
    @Schema(description = "id", requiredMode = Schema.RequiredMode.REQUIRED)
    private String id;

    @NotBlank(message = "接收端名称不能为空")
    @Schema(description = "接收端名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @NotBlank(message = "关联客户端id不能为空")
    @Schema(description = "关联 OAuth2 客户端ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private String clientId;

    @NotBlank(message = "接收地址不能为空")
    @Schema(description = "Webhook 接收地址", requiredMode = Schema.RequiredMode.REQUIRED)
    private String endpointUrl;

    @ToString.Exclude
    @Schema(description = "签名密钥")
    @StrongPassword
    private String endpointSecret;

    @Schema(description = "重试策略（JSON）")
    private Object retryPolicy;

    @Schema(description = "描述")
    private String description;
}
