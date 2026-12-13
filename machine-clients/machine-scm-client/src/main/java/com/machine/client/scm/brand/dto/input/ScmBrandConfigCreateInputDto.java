package com.machine.client.scm.brand.dto.input;

import com.machine.sdk.base.envm.base.StatusEnum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ScmBrandConfigCreateInputDto {

    @NotBlank
    private String brandId;

    @NotNull
    private StatusEnum status;

    private String features;
}
