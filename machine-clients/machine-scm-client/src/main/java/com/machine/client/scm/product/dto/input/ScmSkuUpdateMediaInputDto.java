package com.machine.client.scm.product.dto.input;

import com.machine.client.scm.product.dto.ScmMediaFileItemDto;
import com.machine.client.scm.product.validation.UniqueAttachmentGroup;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class ScmSkuUpdateMediaInputDto {

    @NotBlank
    @Size(max = 32)
    private String skuId;

    /**
     * 由管理端按分组临时文件组装：既包含本次上传/更新的分组（带 fileTempList），
     * 也包含需要沿用的已有分组（仅带 attachmentId，无文件表示不更新文件）。
     * attachmentGroup 取值见 ScmSkuAttachmentGroupEnum，同一 SKU 下不可重复。
     */
    @Valid
    @NotNull
    @UniqueAttachmentGroup
    private List<ScmMediaFileItemDto> mediaList;
}
