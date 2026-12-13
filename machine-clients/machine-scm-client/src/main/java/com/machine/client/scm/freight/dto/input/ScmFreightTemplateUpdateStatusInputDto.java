package com.machine.client.scm.freight.dto.input;

import com.machine.sdk.base.envm.base.StatusEnum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ScmFreightTemplateUpdateStatusInputDto {

    @NotBlank
    private String id;

    @NotNull
    private StatusEnum status;
}
