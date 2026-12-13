package com.machine.app.admin.scm.attribute.controller.vo.request;

import com.machine.sdk.base.envm.base.StatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Schema
@NoArgsConstructor
public class ScmAttributeGroupUpdateStatusRequestVo {

    @NotBlank(message = "ID不能为空")
    @Schema(description = "属性分组ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private String id;

    @NotNull(message = "状态不能为空")
    @Schema(description = "状态（StatusEnum）", requiredMode = Schema.RequiredMode.REQUIRED)
    private StatusEnum status;
}
