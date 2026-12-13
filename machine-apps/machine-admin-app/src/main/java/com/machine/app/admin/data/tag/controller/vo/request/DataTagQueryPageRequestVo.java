package com.machine.app.admin.data.tag.controller.vo.request;

import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.sdk.base.envm.data.tag.DataTagSubjectTypeEnum;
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
public class DataTagQueryPageRequestVo extends PageRequest {

    @NotNull(message = "画像主题类型不能为空")
    @Schema(description = "画像主体类型（DataTagSubjectTypeEnum）", requiredMode = Schema.RequiredMode.REQUIRED)
    private DataTagSubjectTypeEnum type;

    @Schema(description = "状态（StatusEnum）")
    private StatusEnum status;

    @Schema(description = "分类ID集合")
    private Set<String> categoryIdSet;

    @Schema(description = "编码")
    private String code;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "创建人ID集合")
    private Set<String> createUserIdSet;

    @Schema(description = "修改人ID集合")
    private Set<String> updateUserIdSet;
}
