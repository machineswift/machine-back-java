package com.machine.app.admin.data.filecenter.material.controller.vo.response;

import com.machine.sdk.base.envm.data.filecenter.DataFileTypeEnum;
import com.machine.sdk.base.envm.data.filecenter.material.DataMaterialAuditStatusEnum;
import com.machine.sdk.base.envm.data.filecenter.material.DataMaterialBusinessStatusEnum;
import com.machine.sdk.base.envm.data.filecenter.material.DataMaterialProcessStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@Schema
@NoArgsConstructor
public class DataMaterialDetailResponseVo {

    @Schema(description = "ID")
    private String id;

    @Schema(description = "附件ID")
    private String attachmentId;

    @Schema(description = "文件类型（DataFileTypeEnum）")
    private DataFileTypeEnum fileType;

    @Schema(description = "系统处理状态")
    private DataMaterialProcessStatusEnum processStatus;

    @Schema(description = "业务状态")
    private DataMaterialBusinessStatusEnum businessStatus;

    @Schema(description = "审核状态")
    private DataMaterialAuditStatusEnum auditStatus;

    @Schema(description = "素材标题")
    private String title;

    @Schema(description = "原始文件名")
    private String originalName;

    @Schema(description = "文件大小（字节）")
    private Long size;

    @Schema(description = "当前版本号")
    private Integer versionNo;

    @Schema(description = "素材分类集合")
    private Set<String> categoryIdSet;

    @Schema(description = "引用数量")
    private Long referenceCount;

    @Schema(description = "引用明细")
    private java.util.List<DataMaterialReferenceResponseVo> referenceList;

    @Schema(description = "创建人姓名")
    private String createName;

    @Schema(description = "创建人ID")
    private String createBy;

    @Schema(description = "创建时间（Unix 毫秒）")
    private Long createTime;

    @Schema(description = "修改人姓名")
    private String updateName;

    @Schema(description = "修改人ID")
    private String updateBy;

    @Schema(description = "更新时间（Unix 毫秒）")
    private Long updateTime;

}


