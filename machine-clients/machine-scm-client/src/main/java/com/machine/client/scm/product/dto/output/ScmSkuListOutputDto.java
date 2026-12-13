package com.machine.client.scm.product.dto.output;

import com.machine.sdk.base.envm.base.StatusEnum;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
public class ScmSkuListOutputDto {

    private String id;

    private String productId;

    private String productCode;

    private String productName;

    private String code;

    private String name;

    private String barcode;

    private String specSign;

    private BigDecimal salePrice;

    private BigDecimal marketPrice;

    private BigDecimal costPrice;

    private BigDecimal weight;

    private BigDecimal volume;

    private StatusEnum status;

    private Long sort;

    private Long createTime;

    private Long updateTime;
}
