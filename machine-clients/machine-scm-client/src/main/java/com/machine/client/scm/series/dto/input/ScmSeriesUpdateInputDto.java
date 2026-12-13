package com.machine.client.scm.series.dto.input;

import com.machine.client.scm.series.dto.ScmSeriesBackCategoryItemDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class ScmSeriesUpdateInputDto {

    @NotBlank
    private String id;

    @NotBlank
    @Size(max = 64)
    private String name;

    @NotNull
    private Long sort;

    /**
     * 后台分类关联列表：null 表示不修改，空列表表示清空关联
     */
    @Valid
    private List<ScmSeriesBackCategoryItemDto> backCategoryItemList;

    private String features;
}
