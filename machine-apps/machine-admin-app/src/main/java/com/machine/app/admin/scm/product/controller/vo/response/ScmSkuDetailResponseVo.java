package com.machine.app.admin.scm.product.controller.vo.response;

import com.machine.app.admin.scm.product.controller.vo.ScmAttributeValueItemVo;
import com.machine.client.scm.product.dto.ScmMediaItemDto;
import com.machine.sdk.base.envm.base.StatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Schema
@NoArgsConstructor
public class ScmSkuDetailResponseVo {

    @Schema(description = "SKU ID")
    private String id;

    @Schema(description = "商品ID")
    private String productId;

    @Schema(description = "商品编码")
    private String productCode;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "SKU编码")
    private String code;

    @Schema(description = "SKU名称")
    private String name;

    @Schema(description = "条码")
    private String barcode;

    @Schema(description = "规格标识")
    private String specSign;

    @Schema(description = "销售价")
    private BigDecimal salePrice;

    @Schema(description = "市场价")
    private BigDecimal marketPrice;

    @Schema(description = "成本价")
    private BigDecimal costPrice;

    @Schema(description = "重量")
    private BigDecimal weight;

    @Schema(description = "体积")
    private BigDecimal volume;

    @Schema(description = "状态")
    private StatusEnum status;

    @Schema(description = "排序")
    private Long sort;

    @Schema(description = "创建人ID")
    private String createBy;

    @Schema(description = "创建人姓名")
    private String createName;

    @Schema(description = "创建时间")
    private Long createTime;

    @Schema(description = "操作人ID")
    private String updateBy;

    @Schema(description = "操作人姓名")
    private String updateName;

    @Schema(description = "更新时间")
    private Long updateTime;

    @Schema(description = "关键属性值（SPU维度）")
    private List<ScmAttributeValueItemVo> keyAttributeList;

    @Schema(description = "销售属性值")
    private List<ScmAttributeValueItemVo> attributeValueList;

    @Schema(description = "一般属性值（商品维度）")
    private List<ScmAttributeValueItemVo> generalAttributeList;

    @Schema(description = "媒体信息")
    private List<ScmMediaItemDto> mediaList;
}
