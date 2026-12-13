package com.machine.client.scm.product.dto.input;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * SPU 审核结果回调：由流程引擎（审批任务完成）调用，仅允许待审核状态流转。
 */
@Data
@NoArgsConstructor
public class ScmSpuAuditInputDto {

    @NotBlank
    private String id;

    @NotNull
    private Boolean approved;

    private String reason;
}
