package com.machine.client.data.merchant.dto.output;

import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.sdk.base.envm.data.merchant.DataMerchantQualificationTypeEnum;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class DataMerchantQualificationListOutputDto {

    /**
     * ID
     */
    private String id;

    /**
     * 商家ID
     */
    private String merchantId;

    /**
     * 资质类型
     */
    private DataMerchantQualificationTypeEnum type;

    /**
     * 证照名称
     */
    private String name;

    /**
     * 证件编号（部分资质无编号，可为空串）
     */
    private String certificateNo;

    /**
     * 证照附件ID
     */
    private String attachmentId;

    /**
     * 有效期起
     */
    private Long validFrom;

    /**
     * 有效期止
     */
    private Long validTo;

    /**
     * 状态
     */
    private StatusEnum status;

    /**
     * 排序，sort值大的排序靠前
     */
    private Long sort;

    /**
     * 描述
     */
    private String description;

    /**
     * 创建时间
     */
    private Long createTime;
}
