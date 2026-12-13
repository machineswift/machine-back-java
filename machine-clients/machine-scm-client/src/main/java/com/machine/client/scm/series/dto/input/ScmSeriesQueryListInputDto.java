package com.machine.client.scm.series.dto.input;

import com.machine.sdk.base.envm.base.StatusEnum;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.Set;

@Data
public class ScmSeriesQueryListInputDto {

    @NotBlank
    private String brandId;

    private String code;

    private String name;

    private Set<String> backCategoryIdSet;

    private StatusEnum status;
}
