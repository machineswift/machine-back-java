package com.machine.app.admin.scm.freight.controller.vo.request;

import com.machine.sdk.base.envm.base.StatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Schema
@NoArgsConstructor
public class ScmFreightTemplateUpdateStatusRequestVo {

    @NotBlank(message = "模板ID不能为空")
    @Size(max = 32, message = "模板ID长度不能超过32")
    @Schema(description = "模板ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private String id;

    @NotNull(message = "状态不能为空")
    @Schema(description = "状态：ENABLE启用，DISABLE禁用", requiredMode = Schema.RequiredMode.REQUIRED)
    private StatusEnum status;
}
