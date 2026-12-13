package com.machine.app.admin.scm.product.controller.vo.response;

import com.machine.app.admin.scm.product.controller.vo.ScmAttributeValueItemVo;
import com.machine.client.scm.product.dto.ScmMediaItemDto;
import com.machine.client.scm.product.dto.output.ScmSkuOutputDto;
import com.machine.client.scm.product.dto.output.ScmSpuDetailOutputDto;
import com.machine.sdk.base.envm.pce.PceAuditStatusEnum;
import com.machine.sdk.base.envm.scm.product.ScmProductBusinessStatusEnum;
import com.machine.sdk.base.envm.scm.product.ScmProductRiskStatusEnum;
import com.machine.sdk.base.envm.scm.product.ScmProductSaleStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Schema
@NoArgsConstructor
public class ScmProductDetailResponseVo {

    @Schema(description = "商品ID")
    private String id;

    @Schema(description = "SPU ID")
    private String spuId;

    @Schema(description = "SPU编码")
    private String spuCode;

    @Schema(description = "SPU名称")
    private String spuName;

    @Schema(description = "商家ID")
    private String merchantId;

    @Schema(description = "商家名称")
    private String merchantName;

    @Schema(description = "商品编码")
    private String code;

    @Schema(description = "商品名称")
    private String name;

    @Schema(description = "广告语")
    private String slogan;

    @Schema(description = "运费模板ID")
    private String freightTemplateId;

    @Schema(description = "审核状态")
    private PceAuditStatusEnum auditStatus;

    @Schema(description = "业务状态")
    private ScmProductBusinessStatusEnum businessStatus;

    @Schema(description = "销售状态")
    private ScmProductSaleStatusEnum saleStatus;

    @Schema(description = "风控状态")
    private ScmProductRiskStatusEnum riskStatus;

    @Schema(description = "上架时间")
    private Long onSaleTime;

    @Schema(description = "下架时间")
    private Long offSaleTime;

    @Schema(description = "下架原因")
    private String offSaleReason;

    @Schema(description = "排序")
    private Long sort;

    @Schema(description = "SPU信息")
    private ScmSpuDetailOutputDto spu;

    @Schema(description = "商品属性值（一般属性/扩展属性）；关键属性见 SPU")
    private List<ScmAttributeValueItemVo> attributeValueList;

    @Schema(description = "媒体信息")
    private List<ScmMediaItemDto> mediaList;

    @Schema(description = "销售属性")
    private List<ScmAttributeValueItemVo> saleAttributeList;

    @Schema(description = "SKU列表")
    private List<ScmSkuOutputDto> skuList;

    @Schema(description = "扩展特性")
    private String features;

    @Schema(description = "创建人")
    private String createBy;

    @Schema(description = "创建人姓名")
    private String createName;

    @Schema(description = "创建时间")
    private Long createTime;

    @Schema(description = "更新人")
    private String updateBy;

    @Schema(description = "更新人姓名")
    private String updateName;

    @Schema(description = "更新时间")
    private Long updateTime;
}
