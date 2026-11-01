package com.machine.client.scm.brand.dto.input;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ScmBrandConfigUpdateInputDto {

    @NotBlank
    private String id;

    private String features;
}
