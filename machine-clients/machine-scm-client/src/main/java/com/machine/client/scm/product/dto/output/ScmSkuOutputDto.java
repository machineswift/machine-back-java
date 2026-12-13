package com.machine.client.scm.product.dto.output;

import com.machine.client.scm.product.dto.ScmAttributeValueItemDto;
import com.machine.client.scm.product.dto.ScmMediaItemDto;
import com.machine.sdk.base.envm.base.StatusEnum;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
public class ScmSkuOutputDto {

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

    private String createBy;

    private Long createTime;

    private String updateBy;

    private Long updateTime;

    private List<ScmAttributeValueItemDto> keyAttributeList;

    private List<ScmAttributeValueItemDto> generalAttributeList;

    private List<ScmAttributeValueItemDto> attributeValueList;

    private List<ScmMediaItemDto> mediaList;
}
