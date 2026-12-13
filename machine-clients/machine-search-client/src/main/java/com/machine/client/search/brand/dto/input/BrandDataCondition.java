package com.machine.client.search.brand.dto.input;

import com.machine.sdk.base.envm.base.StatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

/**
 * 品牌搜索条件 - 主数据域
 */
@Data
@Schema
@NoArgsConstructor
public class BrandDataCondition {

    @Schema(description = "编码（模糊）")
    private String code;

    @Schema(description = "名称（模糊）")
    private String name;

    @Schema(description = "英文名称（模糊）")
    private String nameEn;

    @Schema(description = "拼音全拼（模糊）")
    private String namePinyinFull;

    @Schema(description = "拼音首字母（模糊）")
    private String namePinyinInitial;

    @Schema(description = "状态（StatusEnum）")
    private StatusEnum status;

    @Schema(description = "品牌分类ID集合（自动展开为含子级）")
    private Set<String> categoryIdSet;

    @Schema(description = "是否只查未分配分类的品牌")
    private Boolean unassignedCategory;

    @Schema(description = "创建人ID集合")
    private Set<String> createUserIdSet;

    @Schema(description = "修改人ID集合")
    private Set<String> updateUserIdSet;

    @Schema(description = "创建开始时间")
    private Long createStartTime;

    @Schema(description = "创建结束时间")
    private Long createEndTime;

}
