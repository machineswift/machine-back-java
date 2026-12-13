package com.machine.client.scm.product.dto.input;

import com.machine.client.scm.product.dto.ScmAttributeValueItemDto;
import com.machine.client.scm.product.dto.ScmMediaFileItemDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class ScmSpuCreateInputDto {

    @NotBlank
    private String categoryId;

    @NotBlank
    private String brandId;

    private String seriesId;

    @NotBlank
    private String name;

    private Long sort;

    @Valid
    @NotEmpty
    private List<ScmAttributeValueItemDto> attributeValueList;

    @Valid
    private List<ScmMediaFileItemDto> mediaList;

    private String features;
}
