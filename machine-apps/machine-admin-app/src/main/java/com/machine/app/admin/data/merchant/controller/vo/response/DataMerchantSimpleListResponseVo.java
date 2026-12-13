package com.machine.app.admin.data.merchant.controller.vo.response;

import com.machine.sdk.base.envm.base.StatusEnum;

import com.machine.sdk.base.envm.data.merchant.DataMerchantCooperationStatusEnum;
import com.machine.sdk.base.envm.data.merchant.DataMerchantTypeEnum;
import com.machine.sdk.base.envm.pce.PceAuditStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class DataMerchantSimpleListResponseVo {

    @Schema(description = "ID")
    private String id;

    @Schema(description = "商家编码")
    private String code;

    @Schema(description = "商家名称")
    private String name;

    @Schema(description = "商家简称")
    private String shortName;

    @Schema(description = "商家类型")
    private DataMerchantTypeEnum type;

    @Schema(description = "平台状态")
    private StatusEnum status;

    @Schema(description = "入驻审核状态")
    private PceAuditStatusEnum auditStatus;

    @Schema(description = "合作状态")
    private DataMerchantCooperationStatusEnum cooperationStatus;

    @Schema(description = "联系人")
    private String contactName;

    @Schema(description = "联系电话")
    private String contactPhone;
}
