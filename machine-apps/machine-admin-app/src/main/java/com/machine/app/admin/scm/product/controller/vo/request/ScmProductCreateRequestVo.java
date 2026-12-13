package com.machine.app.admin.scm.product.controller.vo.request;

import com.machine.client.scm.product.dto.ScmAttributeValueItemDto;
import com.machine.client.scm.product.dto.ScmSaleAttributeItemDto;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Schema(description = "创建商品（编码由数据服务生成，无需录入）；创建后为草稿状态，SKU 通过 SKU 管理「批量保存商品SKU」维护")
@NoArgsConstructor
public class ScmProductCreateRequestVo {

    @NotBlank(message = "SPU ID不能为空")
    @Size(max = 32, message = "SPU ID长度不能超过32")
    @Schema(description = "SPU ID，决定商品继承的关键属性与销售属性模板",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String spuId;

    @NotBlank(message = "商家ID不能为空")
    @Size(max = 32, message = "商家ID长度不能超过32")
    @Schema(description = "商家ID，与 SPU ID 共同确定一个商品",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String merchantId;

    @NotBlank(message = "商品名称不能为空")
    @Size(max = 64, message = "商品名称长度不能超过64")
    @Schema(description = "商品名称，可与 SPU 名称不同", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Size(max = 128, message = "广告语长度不能超过128")
    @Schema(description = "广告语/卖点")
    private String slogan;

    @Size(max = 32, message = "运费模板ID长度不能超过32")
    @Schema(description = "运费模板ID，为空时使用商家默认模板")
    private String freightTemplateId;

    @Schema(description = "排序，值大的靠前")
    private Long sort;

    @Valid
    @Schema(description = "商品属性值（一般属性/扩展属性）；关键属性由 SPU 继承，不在此重复录入")
    private List<ScmAttributeValueItemDto> attributeValueList;

    @Schema(description = "主图临时文件id集合，同一分组的文件保存在同一个附件中")
    private List<String> mainImageFileIdList;

    @Schema(description = "白底图临时文件id集合，同一分组的文件保存在同一个附件中")
    private List<String> whiteBackgroundImageFileIdList;

    @Schema(description = "3:4长图临时文件id集合，同一分组的文件保存在同一个附件中")
    private List<String> longImageFileIdList;

    @Schema(description = "滚动图临时文件id集合，同一分组的文件保存在同一个附件中")
    private List<String> scrollImageFileIdList;

    @Schema(description = "详情图临时文件id集合，同一分组的文件保存在同一个附件中")
    private List<String> detailImageFileIdList;

    @Schema(description = "主图视频临时文件id集合，同一分组的文件保存在同一个附件中")
    private List<String> mainVideoFileIdList;

    @Schema(description = "详情视频临时文件id集合，同一分组的文件保存在同一个附件中")
    private List<String> detailVideoFileIdList;

    @Schema(description = "质检报告临时文件id集合，同一分组的文件保存在同一个附件中")
    private List<String> qualityReportFileIdList;

    @Schema(description = "资质证书临时文件id集合，同一分组的文件保存在同一个附件中")
    private List<String> certificateFileIdList;

    @Schema(description = "品牌授权书临时文件id集合，同一分组的文件保存在同一个附件中")
    private List<String> brandAuthorizationFileIdList;

    @Schema(description = "说明书临时文件id集合，同一分组的文件保存在同一个附件中")
    private List<String> userManualFileIdList;

    @Valid
    @Schema(description = "销售属性，决定 SKU 维度；属性与属性值需属于商品类目，SKU 由「批量保存商品SKU」接口按该维度维护")
    private List<ScmSaleAttributeItemDto> saleAttributeList;

    @Schema(description = "扩展特性JSON")
    private String features;
}
