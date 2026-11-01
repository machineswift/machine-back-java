package com.machine.app.admin.data.filecenter.material.controller.vo.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Schema
@NoArgsConstructor
public class DataMaterialReferenceResponseVo {

    @Schema(description = "引用实体")
    private String entity;

    @Schema(description = "引用实体ID")
    private String entityId;

    @Schema(description = "引用时间（Unix 毫秒）")
    private Long createTime;

    @Schema(description = "更新时间（Unix 毫秒）")
    private Long updateTime;
}
