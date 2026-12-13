package com.machine.app.admin.scm.product.controller.vo.request;

import com.machine.sdk.base.envm.base.StatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Schema(description = "修改单个SKU；销售属性组合不可修改，附件由「修改单个SKU附件」接口维护")
@NoArgsConstructor
public class ScmSkuUpdateRequestVo {

    @NotBlank(message = "SKU ID不能为空")
    @Size(max = 32, message = "SKU ID长度不能超过32")
    @Schema(description = "SKU ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private String id;

    @NotBlank(message = "商品ID不能为空")
    @Size(max = 32, message = "商品ID长度不能超过32")
    @Schema(description = "商品ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private String productId;

    @NotBlank(message = "SKU编码不能为空")
    @Size(max = 64, message = "SKU编码长度不能超过64")
    @Schema(description = "SKU编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String code;

    @Size(max = 64, message = "SKU名称长度不能超过64")
    @Schema(description = "SKU名称")
    private String name;

    @Size(max = 64, message = "条码长度不能超过64")
    @Schema(description = "条码")
    private String barcode;

    @NotNull(message = "销售价不能为空")
    @DecimalMin(value = "0", message = "销售价不能小于0")
    @Schema(description = "销售价", requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal salePrice;

    @DecimalMin(value = "0", message = "市场价不能小于0")
    @Schema(description = "市场价")
    private BigDecimal marketPrice;

    @DecimalMin(value = "0", message = "成本价不能小于0")
    @Schema(description = "成本价")
    private BigDecimal costPrice;

    @DecimalMin(value = "0", message = "重量不能小于0")
    @Schema(description = "重量")
    private BigDecimal weight;

    @DecimalMin(value = "0", message = "体积不能小于0")
    @Schema(description = "体积")
    private BigDecimal volume;

    @Schema(description = "状态；不传表示不修改")
    private StatusEnum status;

    @Min(value = 0, message = "排序不能小于0")
    @Schema(description = "排序")
    private Long sort;
}
