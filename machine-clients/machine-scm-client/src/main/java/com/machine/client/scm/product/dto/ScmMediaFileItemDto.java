package com.machine.client.scm.product.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Schema
@NoArgsConstructor
public class ScmMediaFileItemDto {

    @NotBlank
    @Size(max = 32)
    @Schema(description = "附件分组", requiredMode = Schema.RequiredMode.REQUIRED)
    private String attachmentGroup;

    @Size(max = 32)
    @Schema(description = "已存在的附件ID；修改时可不传，服务端按「实体+实体ID+分组」定位现有附件")
    private String attachmentId;

    @Valid
    @Schema(description = "完整文件ID集合（临时文件ID或已持久化文件ID）：为空集合表示清空该分组附件；不传表示不修改")
    private List<FileTempItem> fileTempList;

    @Data
    @Schema
    @NoArgsConstructor
    public static class FileTempItem {

        @NotBlank
        @Schema(description = "临时文件ID", requiredMode = Schema.RequiredMode.REQUIRED)
        private String fileId;

        @Schema(description = "排序，sort值大的排序靠前")
        private Long sort;

        @Schema(description = "扩展信息JSON")
        private String features;
    }
}
