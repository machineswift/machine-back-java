package com.machine.app.admin.scm.brand.controller.vo.request;

import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.sdk.base.envm.data.brand.DataBrandConfigStateEnum;
import com.machine.sdk.base.model.request.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@Schema
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ScmBrandConfigSelectableBrandQueryRequestVo extends PageRequest {

    @Schema(description = "编码")
    private String code;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "拼音全拼")
    private String namePinyinFull;

    @Schema(description = "拼音首字母")
    private String namePinyinInitial;

    @Schema(description = "英文名称")
    private String nameEn;

    @Schema(description = "状态（StatusEnum）")
    private StatusEnum status;

    @Schema(description = "品牌分类集合")
    private Set<String> categoryIdSet;

    @Schema(description = "关联的后台分类ID集合")
    private Set<String> backCategoryIdSet;

    @Schema(description = "创建人ID集合")
    private Set<String> createUserIdSet;

    @Schema(description = "修改人ID集合")
    private Set<String> updateUserIdSet;

    @Schema(description = "深分页游标，超过 offset 上限后原样回传")
    private String searchAfterToken;

    @NotNull(message = "配置状态不能为空")
    @Schema(description = "该业务域的配置状态", requiredMode = Schema.RequiredMode.REQUIRED)
    private DataBrandConfigStateEnum configState;
}
