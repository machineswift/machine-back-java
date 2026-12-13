package com.machine.app.iam.biam.download.controller.vo.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Schema
@NoArgsConstructor
public class BIamDownloadUrlResponseVo {

    @Schema(description = "预签名URL")
    private String url;

    public BIamDownloadUrlResponseVo(String url) {
        this.url = url;
    }
}
