package com.machine.client.scm.series.dto.input;

import com.machine.sdk.base.envm.base.StatusEnum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ScmSeriesUpdateStatusInputDto {

    @NotBlank
    private String id;

    @NotNull
    private StatusEnum status;
}
