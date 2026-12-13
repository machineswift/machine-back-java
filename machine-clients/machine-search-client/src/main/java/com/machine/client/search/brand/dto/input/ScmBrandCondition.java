package com.machine.client.search.brand.dto.input;

import com.machine.sdk.base.envm.base.StatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

/**
 * 品牌搜索条件 - SCM 配置域
 */
@Data
@Schema
@NoArgsConstructor
public class ScmBrandCondition {

    @Schema(description = "品牌配置ID")
    private String configId;

    @Schema(description = "SCM 侧状态（StatusEnum）")
    private StatusEnum status;

    @Schema(description = "后台分类ID集合（自动展开为含子级）")
    private Set<String> backCategoryIdSet;

    @Schema(description = "创建开始时间")
    private Long createStartTime;

    @Schema(description = "创建结束时间")
    private Long createEndTime;

    @Schema(description = "更新开始时间")
    private Long updateStartTime;

    @Schema(description = "更新结束时间")
    private Long updateEndTime;

}
