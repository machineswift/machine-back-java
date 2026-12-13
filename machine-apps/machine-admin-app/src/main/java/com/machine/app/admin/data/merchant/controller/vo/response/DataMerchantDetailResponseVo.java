package com.machine.app.admin.data.merchant.controller.vo.response;

import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.sdk.base.envm.data.merchant.DataMerchantCooperationStatusEnum;
import com.machine.sdk.base.envm.data.merchant.DataMerchantEntryChannelEnum;
import com.machine.sdk.base.envm.data.merchant.DataMerchantSettlementCycleEnum;
import com.machine.sdk.base.envm.data.merchant.DataMerchantSettlementTypeEnum;
import com.machine.sdk.base.envm.data.merchant.DataMerchantSubjectTypeEnum;
import com.machine.sdk.base.envm.data.merchant.DataMerchantTypeEnum;
import com.machine.sdk.base.envm.pce.PceAuditStatusEnum;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
public class DataMerchantDetailResponseVo {

    @Schema(description = "ID")
    private String id;

    @Schema(description = "商家编码")
    private String code;

    @Schema(description = "商家名称（营业主体全称）")
    private String name;

    @Schema(description = "商家简称")
    private String shortName;

    @Schema(description = "商家类型")
    private DataMerchantTypeEnum type;

    @Schema(description = "主体类型")
    private DataMerchantSubjectTypeEnum subjectType;

    @Schema(description = "统一社会信用代码/营业执照号")
    private String licenseNo;

    @Schema(description = "营业执照附件ID")
    private String licenseAttachmentId;

    @Schema(description = "法定代表人")
    private String legalPerson;

    @Schema(description = "法定代表人证件号")
    private String legalPersonIdNo;

    @Schema(description = "注册资本（万元）")
    private BigDecimal registeredCapital;

    @Schema(description = "成立日期")
    private Long establishedDate;

    @Schema(description = "经营范围")
    private String businessScope;

    @Schema(description = "注册地址")
    private String registeredAddress;

    @Schema(description = "营业执照有效期起")
    private Long licenseValidFrom;

    @Schema(description = "营业执照有效期止")
    private Long licenseValidTo;

    @Schema(description = "联系人")
    private String contactName;

    @Schema(description = "联系电话")
    private String contactPhone;

    @Schema(description = "联系邮箱")
    private String contactEmail;

    @Schema(description = "入驻渠道")
    private DataMerchantEntryChannelEnum entryChannel;

    @Schema(description = "结算方式")
    private DataMerchantSettlementTypeEnum settlementType;

    @Schema(description = "结算周期")
    private DataMerchantSettlementCycleEnum settlementCycle;

    @Schema(description = "平台佣金比例，取值 0~1")
    private BigDecimal commissionRate;

    @Schema(description = "保证金金额（元）")
    private BigDecimal depositAmount;

    @Schema(description = "合同编号")
    private String contractNo;

    @Schema(description = "合同开始时间")
    private Long contractStartTime;

    @Schema(description = "合同结束时间")
    private Long contractEndTime;

    @Schema(description = "商家logo附件ID")
    private String logoAttachmentId;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "平台状态")
    private StatusEnum status;

    @Schema(description = "入驻审核状态")
    private PceAuditStatusEnum auditStatus;

    @Schema(description = "合作状态")
    private DataMerchantCooperationStatusEnum cooperationStatus;

    @Schema(description = "创建人姓名")
    private String createName;

    @Schema(description = "创建人")
    private String createBy;

    @Schema(description = "创建时间")
    private Long createTime;

    @Schema(description = "操作人姓名")
    private String updateName;

    @Schema(description = "修改人")
    private String updateBy;

    @Schema(description = "更新时间")
    private Long updateTime;
}
