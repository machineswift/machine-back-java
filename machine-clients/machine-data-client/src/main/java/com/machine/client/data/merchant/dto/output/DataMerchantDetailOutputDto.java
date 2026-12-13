package com.machine.client.data.merchant.dto.output;

import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.sdk.base.envm.data.merchant.DataMerchantCooperationStatusEnum;
import com.machine.sdk.base.envm.data.merchant.DataMerchantEntryChannelEnum;
import com.machine.sdk.base.envm.data.merchant.DataMerchantSettlementCycleEnum;
import com.machine.sdk.base.envm.data.merchant.DataMerchantSettlementTypeEnum;
import com.machine.sdk.base.envm.data.merchant.DataMerchantSubjectTypeEnum;
import com.machine.sdk.base.envm.data.merchant.DataMerchantTypeEnum;
import com.machine.sdk.base.envm.pce.PceAuditStatusEnum;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
public class DataMerchantDetailOutputDto {

    /**
     * ID
     */
    private String id;

    /**
     * 商家编码
     */
    private String code;

    /**
     * 商家名称（营业主体全称）
     */
    private String name;

    /**
     * 商家简称
     */
    private String shortName;

    /**
     * 商家类型
     */
    private DataMerchantTypeEnum type;

    /**
     * 主体类型
     */
    private DataMerchantSubjectTypeEnum subjectType;

    /**
     * 统一社会信用代码/营业执照号
     */
    private String licenseNo;

    /**
     * 营业执照附件ID
     */
    private String licenseAttachmentId;

    /**
     * 法定代表人
     */
    private String legalPerson;

    /**
     * 法定代表人证件号
     */
    private String legalPersonIdNo;

    /**
     * 注册资本（万元）
     */
    private BigDecimal registeredCapital;

    /**
     * 成立日期
     */
    private Long establishedDate;

    /**
     * 经营范围
     */
    private String businessScope;

    /**
     * 注册地址
     */
    private String registeredAddress;

    /**
     * 营业执照有效期起
     */
    private Long licenseValidFrom;

    /**
     * 营业执照有效期止
     */
    private Long licenseValidTo;

    /**
     * 联系人
     */
    private String contactName;

    /**
     * 联系电话
     */
    private String contactPhone;

    /**
     * 联系邮箱
     */
    private String contactEmail;

    /**
     * 入驻渠道
     */
    private DataMerchantEntryChannelEnum entryChannel;

    /**
     * 结算方式
     */
    private DataMerchantSettlementTypeEnum settlementType;

    /**
     * 结算周期
     */
    private DataMerchantSettlementCycleEnum settlementCycle;

    /**
     * 平台佣金比例，取值 0~1
     */
    private BigDecimal commissionRate;

    /**
     * 保证金金额（元）
     */
    private BigDecimal depositAmount;

    /**
     * 合同编号
     */
    private String contractNo;

    /**
     * 合同开始时间
     */
    private Long contractStartTime;

    /**
     * 合同结束时间
     */
    private Long contractEndTime;

    /**
     * 商家logo附件ID
     */
    private String logoAttachmentId;

    /**
     * 描述
     */
    private String description;

    /**
     * 平台状态
     */
    private StatusEnum status;

    /**
     * 入驻审核状态
     */
    private PceAuditStatusEnum auditStatus;

    /**
     * 合作状态
     */
    private DataMerchantCooperationStatusEnum cooperationStatus;

    /**
     * 创建人
     */
    private String createBy;

    /**
     * 创建时间
     */
    private Long createTime;

    /**
     * 修改人
     */
    private String updateBy;

    /**
     * 更新时间
     */
    private Long updateTime;
}
