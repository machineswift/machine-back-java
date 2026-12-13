package com.machine.app.admin.scm.product.controller.vo.request;

import com.machine.sdk.base.envm.base.StatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Schema(description = "启用/禁用SKU；只改状态，不影响价格等经营字段")
@NoArgsConstructor
public class ScmSkuUpdateStatusRequestVo {

    @NotBlank(message = "SKU ID不能为空")
    @Size(max = 32, message = "SKU ID长度不能超过32")
    @Schema(description = "SKU ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private String skuId;

    @NotNull(message = "状态不能为空")
    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED)
    private StatusEnum status;
}
