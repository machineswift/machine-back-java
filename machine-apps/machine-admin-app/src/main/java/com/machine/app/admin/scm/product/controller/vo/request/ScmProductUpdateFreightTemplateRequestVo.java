package com.machine.app.admin.scm.product.controller.vo.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Schema
@NoArgsConstructor
public class ScmProductUpdateFreightTemplateRequestVo {

    @NotBlank(message = "商品ID不能为空")
    @Size(max = 32, message = "商品ID长度不能超过32")
    @Schema(description = "商品ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private String id;

    @Size(max = 32, message = "运费模板ID长度不能超过32")
    @Schema(description = "运费模板ID；传 null 表示取消关联，使用商家默认模板")
    private String freightTemplateId;
}
