package com.machine.app.admin.scm.freight.controller.vo.request;

import com.machine.sdk.base.envm.base.StatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Schema
@NoArgsConstructor
public class ScmFreightTemplateQueryListRequestVo {

    @NotBlank(message = "商家ID不能为空")
    @Schema(description = "商家ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private String merchantId;

    @Schema(description = "状态")
    private StatusEnum status;
}
