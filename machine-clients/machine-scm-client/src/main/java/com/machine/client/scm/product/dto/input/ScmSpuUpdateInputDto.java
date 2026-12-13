package com.machine.client.scm.product.dto.input;

import com.machine.client.scm.product.dto.ScmAttributeValueItemDto;
import com.machine.client.scm.product.dto.ScmMediaFileItemDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class ScmSpuUpdateInputDto {

    @NotBlank
    private String id;

    @NotBlank
    private String name;

    /**
     * 商品系列ID：null 表示不修改，空字符串表示清空
     */
    private String seriesId;

    private Long sort;

    @Valid
    private List<ScmMediaFileItemDto> mediaList;

    private String features;
}
