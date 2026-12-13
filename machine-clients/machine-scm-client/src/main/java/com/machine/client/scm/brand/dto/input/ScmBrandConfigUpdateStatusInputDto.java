package com.machine.client.scm.brand.dto.input;

import com.machine.sdk.base.envm.base.StatusEnum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ScmBrandConfigUpdateStatusInputDto {

    @NotBlank
    private String id;

    @NotNull
    private StatusEnum status;
}
