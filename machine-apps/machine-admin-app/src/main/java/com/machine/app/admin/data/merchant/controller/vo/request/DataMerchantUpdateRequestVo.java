package com.machine.app.admin.data.merchant.controller.vo.request;

import com.machine.sdk.base.envm.data.merchant.DataMerchantEntryChannelEnum;
import com.machine.sdk.base.envm.data.merchant.DataMerchantSettlementCycleEnum;
import com.machine.sdk.base.envm.data.merchant.DataMerchantSettlementTypeEnum;
import com.machine.sdk.base.envm.data.merchant.DataMerchantSubjectTypeEnum;
import com.machine.sdk.base.envm.data.merchant.DataMerchantTypeEnum;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Schema
@NoArgsConstructor
public class DataMerchantUpdateRequestVo {

    @NotBlank(message = "ID不能为空")
    @Schema(description = "ID")
    private String id;

    @NotBlank(message = "商家名称（营业主体全称）不能为空")
    @Schema(description = "商家名称（营业主体全称）")
    private String name;

    @Schema(description = "商家简称")
    private String shortName;

    @NotNull(message = "商家类型不能为空")
    @Schema(description = "商家类型")
    private DataMerchantTypeEnum type;

    @NotNull(message = "主体类型不能为空")
    @Schema(description = "主体类型")
    private DataMerchantSubjectTypeEnum subjectType;

    @Schema(description = "统一社会信用代码/营业执照号")
    private String licenseNo;

    @Schema(description = "营业执照附件ID")
    private String licenseFileId;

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

    @NotBlank(message = "联系人不能为空")
    @Schema(description = "联系人")
    private String contactName;

    @NotBlank(message = "联系电话不能为空")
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
    private String logoFileId;

    @Schema(description = "描述")
    private String description;
}
