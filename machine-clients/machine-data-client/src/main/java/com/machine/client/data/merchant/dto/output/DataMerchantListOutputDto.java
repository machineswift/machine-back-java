package com.machine.client.data.merchant.dto.output;

import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.sdk.base.envm.data.merchant.DataMerchantCooperationStatusEnum;
import com.machine.sdk.base.envm.data.merchant.DataMerchantEntryChannelEnum;
import com.machine.sdk.base.envm.data.merchant.DataMerchantSettlementTypeEnum;
import com.machine.sdk.base.envm.data.merchant.DataMerchantTypeEnum;
import com.machine.sdk.base.envm.pce.PceAuditStatusEnum;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class DataMerchantListOutputDto {

    /**
     * ID
     */
    private String id;

    /**
     * 商家编码
     */
    private String code;

    /**
     * 商家名称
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
     * 联系人
     */
    private String contactName;

    /**
     * 联系电话
     */
    private String contactPhone;

    /**
     * 结算方式
     */
    private DataMerchantSettlementTypeEnum settlementType;

    /**
     * 入驻渠道
     */
    private DataMerchantEntryChannelEnum entryChannel;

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
