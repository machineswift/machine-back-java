package com.machine.client.data.filecenter.attachment.dto.input;

import com.machine.client.data.filecenter.attachment.dto.DataFileTempCreateDto;
import com.machine.sdk.base.envm.base.ModuleEntityEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Schema
@NoArgsConstructor
public class DataAttachmentCreateInputDto {

    @NotNull(message = "实体不能为空")
    @Schema(description = "实体（ModuleEntityEnum）")
    private ModuleEntityEnum entity;

    @NotBlank(message = "实体Id不能为空")
    @Schema(description = "实体Id")
    private String entityId;

    @NotBlank(message = "附件分组不能为空")
    @Schema(description = "附件分组")
    private String attachmentGroup;

    @NotNull(message = "过期时间不能为空")
    @Schema(description = "过期时间（Unix 毫秒）")
    private Long expireTime;

    @Schema(description = "变更说明")
    private String changeDesc;

    @NotEmpty(message = "文件列表不能为空")
    @Schema(description = "文件列表（文件ID可以是临时文件ID，也可以是已持久化的文件ID）")
    private List<DataFileTempCreateDto> fileTempList;
}


