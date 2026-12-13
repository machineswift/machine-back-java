package com.machine.client.scm.product.dto.input;

import com.machine.client.scm.product.dto.ScmAttributeValueItemDto;
import com.machine.client.scm.product.dto.ScmMediaFileItemDto;
import com.machine.client.scm.product.dto.ScmSaleAttributeItemDto;
import com.machine.client.scm.product.validation.UniqueAttachmentGroup;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class ScmProductUpdateInputDto {

    @NotBlank
    private String id;

    @NotBlank
    private String name;

    private String slogan;

    private Long sort;

    @Valid
    private List<ScmAttributeValueItemDto> attributeValueList;

    @Valid
    @UniqueAttachmentGroup
    private List<ScmMediaFileItemDto> mediaList;

    @Valid
    private List<ScmSaleAttributeItemDto> saleAttributeList;

    private String features;
}
