package com.machine.app.admin.data.filecenter.attachment.controller.vo.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Schema
@NoArgsConstructor
public class DataAttachmentCurrentFileResponseVo {

    @Schema(description = "文件ID")
    private String fileId;

    @Schema(description = "原始文件名")
    private String name;

    @Schema(description = "访问地址（图片为缩略图地址，其它类型为预览地址）")
    private String url;
}
