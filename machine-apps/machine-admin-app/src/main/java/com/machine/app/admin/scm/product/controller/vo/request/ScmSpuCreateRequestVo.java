package com.machine.app.admin.scm.product.controller.vo.request;

import com.machine.client.scm.product.dto.ScmAttributeValueItemDto;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Schema
@NoArgsConstructor
public class ScmSpuCreateRequestVo {

    @NotBlank(message = "类目ID不能为空")
    @Schema(description = "类目ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private String categoryId;

    @NotBlank(message = "品牌ID不能为空")
    @Schema(description = "品牌ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private String brandId;

    @Schema(description = "商品系列ID")
    private String seriesId;

    @NotBlank(message = "SPU名称不能为空")
    @Schema(description = "SPU名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Schema(description = "排序")
    private Long sort;

    @Valid
    @NotEmpty(message = "关键属性值不能为空")
    @Schema(description = "关键属性值", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<ScmAttributeValueItemDto> attributeValueList;

    @Schema(description = "主图临时文件id集合，同一分组的文件保存在同一个附件中")
    private List<String> mainImageFileIdList;

    @Schema(description = "滚动图临时文件id集合，同一分组的文件保存在同一个附件中")
    private List<String> scrollImageFileIdList;

    @Schema(description = "详情图临时文件id集合，同一分组的文件保存在同一个附件中")
    private List<String> detailImageFileIdList;

    @Schema(description = "主图视频临时文件id集合，同一分组的文件保存在同一个附件中")
    private List<String> mainVideoFileIdList;

    @Schema(description = "详情视频临时文件id集合，同一分组的文件保存在同一个附件中")
    private List<String> detailVideoFileIdList;

    @Schema(description = "扩展特性")
    private String features;
}
