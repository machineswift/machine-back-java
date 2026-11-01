package com.machine.app.admin.data.filecenter.attachment.controller.vo.response;

import com.machine.sdk.base.envm.data.filecenter.attachment.DataAttachmentChangeTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Schema
@NoArgsConstructor
public class DataAttachmentVersionResponseVo {

    @Schema(description = "版本主键ID")
    private String id;

    @Schema(description = "附件ID")
    private String attachmentId;

    @Schema(description = "版本号")
    private Integer versionNo;

    @Schema(description = "是否当前版本：1-是，0-否")
    private Integer isCurrent;

    @Schema(description = "变更类型")
    private DataAttachmentChangeTypeEnum changeType;

    @Schema(description = "变更发生时间（Unix 毫秒）")
    private Long changeTime;

    @Schema(description = "变更说明")
    private String changeDesc;

    @Schema(description = "创建人ID")
    private String createBy;

    @Schema(description = "创建时间（Unix 毫秒）")
    private Long createTime;

    @Schema(description = "操作人ID")
    private String updateBy;

    @Schema(description = "更新时间（Unix 毫秒）")
    private Long updateTime;
}
