package com.machine.app.admin.scm.product.controller.vo.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Schema
@NoArgsConstructor
public class ScmProductOffSaleRequestVo {

    @NotBlank(message = "商品ID不能为空")
    @Size(max = 32, message = "商品ID长度不能超过32")
    @Schema(description = "商品ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private String id;

    @NotBlank(message = "下架原因不能为空")
    @Size(max = 256, message = "下架原因长度不能超过256")
    @Schema(description = "下架原因（商家下架/系统下架均需说明，落库 off_sale_reason）",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String reason;
}
