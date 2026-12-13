package com.machine.service.data.merchant.dao.mapper.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.machine.sdk.base.envm.data.merchant.DataMerchantCooperationStatusEnum;
import com.machine.sdk.base.envm.data.merchant.DataMerchantEntryChannelEnum;
import com.machine.sdk.base.envm.data.merchant.DataMerchantSettlementCycleEnum;
import com.machine.sdk.base.envm.data.merchant.DataMerchantSettlementTypeEnum;
import com.machine.sdk.base.envm.data.merchant.DataMerchantSubjectTypeEnum;
import com.machine.sdk.base.envm.data.merchant.DataMerchantTypeEnum;
import com.machine.sdk.base.envm.pce.PceAuditStatusEnum;
import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.starter.mybatis.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 商家主体信息
 */
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("t_data_merchant")
public class DataMerchantEntity extends BaseEntity {

    /**
     * 商家编码
     */
    @TableField("code")
    private String code;

    /**
     * 商家名称（营业主体全称）
     */
    @TableField("name")
    private String name;

    /**
     * 商家简称
     */
    @TableField("short_name")
    private String shortName;

    /**
     * 商家类型
     */
    @TableField("type")
    private DataMerchantTypeEnum type;

    /**
     * 平台状态
     */
    @TableField("status")
    private StatusEnum status;

    /**
     * 入驻审核状态
     */
    @TableField("audit_status")
    private PceAuditStatusEnum auditStatus;

    /**
     * 合作状态
     */
    @TableField("cooperation_status")
    private DataMerchantCooperationStatusEnum cooperationStatus;

    /**
     * 主体类型
     */
    @TableField("subject_type")
    private DataMerchantSubjectTypeEnum subjectType;

    /**
     * 统一社会信用代码/营业执照号（个人主体可为空串）
     */
    @TableField("license_no")
    private String licenseNo;

    /**
     * 营业执照附件ID
     */
    @TableField("license_attachment_id")
    private String licenseAttachmentId;

    /**
     * 法定代表人
     */
    @TableField("legal_person")
    private String legalPerson;

    /**
     * 法定代表人证件号
     */
    @TableField("legal_person_id_no")
    private String legalPersonIdNo;

    /**
     * 注册资本（万元）
     */
    @TableField("registered_capital")
    private BigDecimal registeredCapital;

    /**
     * 成立日期
     */
    @TableField("established_date")
    private Long establishedDate;

    /**
     * 经营范围
     */
    @TableField("business_scope")
    private String businessScope;

    /**
     * 注册地址
     */
    @TableField("registered_address")
    private String registeredAddress;

    /**
     * 营业执照有效期起
     */
    @TableField("license_valid_from")
    private Long licenseValidFrom;

    /**
     * 营业执照有效期止
     */
    @TableField("license_valid_to")
    private Long licenseValidTo;

    /**
     * 联系人
     */
    @TableField("contact_name")
    private String contactName;

    /**
     * 联系电话
     */
    @TableField("contact_phone")
    private String contactPhone;

    /**
     * 联系邮箱
     */
    @TableField("contact_email")
    private String contactEmail;

    /**
     * 入驻渠道
     */
    @TableField("entry_channel")
    private DataMerchantEntryChannelEnum entryChannel;

    /**
     * 结算方式
     */
    @TableField("settlement_type")
    private DataMerchantSettlementTypeEnum settlementType;

    /**
     * 结算周期
     */
    @TableField("settlement_cycle")
    private DataMerchantSettlementCycleEnum settlementCycle;

    /**
     * 平台佣金比例，取值 0~1
     */
    @TableField("commission_rate")
    private BigDecimal commissionRate;

    /**
     * 保证金金额（元）
     */
    @TableField("deposit_amount")
    private BigDecimal depositAmount;

    /**
     * 合同编号
     */
    @TableField("contract_no")
    private String contractNo;

    /**
     * 合同开始时间
     */
    @TableField("contract_start_time")
    private Long contractStartTime;

    /**
     * 合同结束时间
     */
    @TableField("contract_end_time")
    private Long contractEndTime;

    /**
     * 商家logo附件ID
     */
    @TableField("logo_attachment_id")
    private String logoAttachmentId;

    /**
     * 描述
     */
    @TableField("description")
    private String description;

}
