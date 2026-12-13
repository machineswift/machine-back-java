package com.machine.client.data.merchant.dto.input;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Schema
@NoArgsConstructor
public class DataMerchantUpdateFileInputDto {

    @NotBlank(message = "商家ID不能为空")
    @Schema(description = "商家ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private String id;

    @Schema(description = "营业执照文件ID")
    private String licenseAttachmentId;

    @Schema(description = "商家logo文件ID")
    private String logoAttachmentId;
}
