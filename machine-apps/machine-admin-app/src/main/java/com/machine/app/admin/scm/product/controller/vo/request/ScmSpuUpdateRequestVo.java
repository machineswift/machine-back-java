package com.machine.app.admin.scm.product.controller.vo.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * SPU 普通编辑（安全字段）。
 *
 * <p>类目、品牌、编码、关键属性属于身份信息，通过「变更身份信息」接口维护；
 * 审核中（PENDING）不允许任何编辑。
 */
@Data
@Schema
@NoArgsConstructor
public class ScmSpuUpdateRequestVo {

    @NotBlank(message = "SPU ID不能为空")
    @Schema(description = "SPU ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private String id;

    @NotBlank(message = "SPU名称不能为空")
    @Schema(description = "SPU名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Schema(description = "商品系列ID：不传表示不修改，传空字符串表示清空")
    private String seriesId;

    @Schema(description = "排序")
    private Long sort;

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
