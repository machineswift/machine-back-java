package com.machine.client.scm.series.dto.input;

import com.machine.client.scm.series.dto.ScmSeriesBackCategoryItemDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class ScmSeriesCreateInputDto {

    @NotBlank
    private String brandId;

    @NotBlank
    @Size(max = 64)
    private String name;

    @NotNull
    private Long sort;

    @Valid
    private List<ScmSeriesBackCategoryItemDto> backCategoryItemList;

    private String features;
}
