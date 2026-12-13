package com.machine.client.scm.product.dto;

import com.machine.sdk.base.envm.base.StatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
public class ScmSkuItemDto {

    @Size(max = 32)
    @Schema(description = "SKU ID；批量新增时不传，批量修改时必填")
    private String id;

    @NotBlank
    private String code;

    private String name;

    private String barcode;

    @NotNull
    private BigDecimal salePrice;

    private BigDecimal marketPrice;

    private BigDecimal costPrice;

    private BigDecimal weight;

    private BigDecimal volume;

    private StatusEnum status;

    private Long sort;

    /**
     * SKU 销售属性值组合；无销售属性的单品允许为空（只生成一个默认 SKU），
     * 组合合法性（与商品 saleAttributeList 一致、无重复组合）由服务端校验。
     */
    @Valid
    private List<ScmAttributeValueItemDto> attributeValueList;
}
