package com.machine.app.admin.scm.brand.controller.vo.response;

import com.machine.sdk.base.envm.base.StatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Schema
@NoArgsConstructor
public class ScmBrandConfigListResponseVo {

    @Schema(description = "ID")
    private String id;

    @Schema(description = "品牌ID")
    private String brandId;

    @Schema(description = "品牌编码")
    private String code;

    @Schema(description = "品牌名称")
    private String name;

    @Schema(description = "品牌名称拼音全拼")
    private String namePinyinFull;

    @Schema(description = "品牌名称拼音首字母")
    private String namePinyinInitial;

    @Schema(description = "SCM侧状态")
    private StatusEnum status;

    @Schema(description = "关联的后台类目数")
    private Integer backCategoryNumber;

    @Schema(description = "扩展特性JSON")
    private String features;

    @Schema(description = "创建人ID")
    private String createBy;

    @Schema(description = "创建人姓名")
    private String createName;

    @Schema(description = "创建时间（Unix 时间戳）")
    private Long createTime;

    @Schema(description = "操作人ID")
    private String updateBy;

    @Schema(description = "操作人姓名")
    private String updateName;

    @Schema(description = "更新时间（Unix 时间戳）")
    private Long updateTime;
}
