package com.machine.service.data.merchant.dao.mapper.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.machine.sdk.base.envm.data.merchant.DataMerchantQualificationTypeEnum;
import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.starter.mybatis.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 商家资质证照
 */
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("t_data_merchant_qualification")
public class DataMerchantQualificationEntity extends BaseEntity {

    /**
     * 商家ID
     */
    @TableField("merchant_id")
    private String merchantId;

    /**
     * 资质类型
     */
    @TableField("type")
    private DataMerchantQualificationTypeEnum type;

    /**
     * 资质名称
     */
    @TableField("name")
    private String name;

    /**
     * 证件编号（部分资质无编号，可为空串）
     */
    @TableField("certificate_no")
    private String certificateNo;

    /**
     * 附件ID
     */
    @TableField("attachment_id")
    private String attachmentId;

    /**
     * 有效期起
     */
    @TableField("valid_from")
    private Long validFrom;

    /**
     * 有效期止
     */
    @TableField("valid_to")
    private Long validTo;

    /**
     * 状态
     */
    @TableField("status")
    private StatusEnum status;

    /**
     * 排序
     */
    @TableField("sort")
    private Long sort;

    /**
     * 描述
     */
    @TableField("description")
    private String description;

}
