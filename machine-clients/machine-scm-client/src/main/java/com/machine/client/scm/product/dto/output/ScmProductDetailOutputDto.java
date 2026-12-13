package com.machine.client.scm.product.dto.output;

import com.machine.client.scm.product.dto.ScmAttributeValueItemDto;
import com.machine.client.scm.product.dto.ScmMediaItemDto;
import com.machine.client.scm.product.dto.ScmSaleAttributeItemDto;
import com.machine.sdk.base.envm.pce.PceAuditStatusEnum;
import com.machine.sdk.base.envm.scm.product.ScmProductBusinessStatusEnum;
import com.machine.sdk.base.envm.scm.product.ScmProductRiskStatusEnum;
import com.machine.sdk.base.envm.scm.product.ScmProductSaleStatusEnum;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class ScmProductDetailOutputDto {

    private String id;

    private String spuId;

    private String merchantId;

    private String code;

    private String name;

    private String slogan;

    private String freightTemplateId;

    private PceAuditStatusEnum auditStatus;

    private ScmProductBusinessStatusEnum businessStatus;

    private ScmProductSaleStatusEnum saleStatus;

    private ScmProductRiskStatusEnum riskStatus;

    private Long onSaleTime;

    private Long offSaleTime;

    private String offSaleReason;

    private Long sort;

    private ScmSpuDetailOutputDto spu;

    private List<ScmAttributeValueItemDto> attributeValueList;

    private List<ScmMediaItemDto> mediaList;

    private List<ScmSaleAttributeItemDto> saleAttributeList;

    private List<ScmSkuOutputDto> skuList;

    private String features;

    private String createBy;

    private Long createTime;

    private String updateBy;

    private Long updateTime;
}
