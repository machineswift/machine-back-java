package com.machine.app.admin.data.merchant.controller.vo.request;

import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.sdk.base.envm.data.merchant.DataMerchantCooperationStatusEnum;
import com.machine.sdk.base.envm.data.merchant.DataMerchantTypeEnum;
import com.machine.sdk.base.envm.pce.PceAuditStatusEnum;
import com.machine.sdk.base.model.request.PageRequest;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@Schema
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class DataMerchantQueryPageRequestVo extends PageRequest {

    @Schema(description = "商家编码")
    private String code;

    @Schema(description = "商家名称")
    private String name;

    @Schema(description = "商家类型")
    private DataMerchantTypeEnum type;

    @Schema(description = "平台状态")
    private StatusEnum status;

    @Schema(description = "入驻审核状态")
    private PceAuditStatusEnum auditStatus;

    @Schema(description = "合作状态")
    private DataMerchantCooperationStatusEnum cooperationStatus;

    @Schema(description = "联系电话")
    private String contactPhone;

    @Schema(description = "创建开始时间")
    private Long createStartTime;

    @Schema(description = "创建结束时间")
    private Long createEndTime;

    @Schema(description = "修改开始时间")
    private Long updateStartTime;

    @Schema(description = "修改结束时间")
    private Long updateEndTime;

    @Schema(description = "创建人ID集合")
    private List<String> createBySet;

    @Schema(description = "修改人ID集合")
    private List<String> updateBySet;
}
