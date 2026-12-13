package com.machine.client.scm.freight.dto.input;

import com.machine.sdk.base.envm.base.StatusEnum;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ScmFreightTemplateQueryListInputDto {

    @NotBlank
    private String merchantId;

    private StatusEnum status;
}
