package com.machine.app.admin.scm.product.controller.vo.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Schema(description = "批量删除SKU；商品未上架且非审核中时允许删除")
@NoArgsConstructor
public class ScmSkuBatchDeleteRequestVo {

    @NotBlank(message = "商品ID不能为空")
    @Size(max = 32, message = "商品ID长度不能超过32")
    @Schema(description = "商品ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private String productId;

    @NotEmpty(message = "SKU ID集合不能为空")
    @Size(max = 200, message = "SKU数量不能超过200")
    @Schema(description = "待删除的SKU ID集合", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<String> skuIdList;
}
