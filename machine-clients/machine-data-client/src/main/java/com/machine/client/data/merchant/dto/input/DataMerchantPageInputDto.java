package com.machine.client.data.merchant.dto.input;

import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.sdk.base.envm.data.merchant.DataMerchantCooperationStatusEnum;
import com.machine.sdk.base.envm.data.merchant.DataMerchantTypeEnum;
import com.machine.sdk.base.envm.pce.PceAuditStatusEnum;
import com.machine.sdk.base.model.request.PageRequest;

import java.util.List;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class DataMerchantPageInputDto extends PageRequest {

    /**
     * 商家编码
     */
    private String code;

    /**
     * 商家名称
     */
    private String name;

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
     * 联系电话
     */
    private String contactPhone;

    /**
     * 创建开始时间
     */
    private Long createStartTime;

    /**
     * 创建结束时间
     */
    private Long createEndTime;

    /**
     * 修改开始时间
     */
    private Long updateStartTime;

    /**
     * 修改结束时间
     */
    private Long updateEndTime;

    /**
     * 创建人ID集合
     */
    private List<String> createBySet;

    /**
     * 修改人ID集合
     */
    private List<String> updateBySet;
}
