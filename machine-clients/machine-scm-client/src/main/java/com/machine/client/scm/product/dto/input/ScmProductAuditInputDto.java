package com.machine.client.scm.product.dto.input;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ScmProductAuditInputDto {

    @NotBlank
    private String id;

    @NotNull
    private Boolean approved;

    private String reason;
}
