package com.machine.client.scm.product.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ScmMediaItemDto {

    @NotBlank
    private String attachmentId;

    @NotBlank
    @Size(max = 32)
    private String attachmentGroup;
}
