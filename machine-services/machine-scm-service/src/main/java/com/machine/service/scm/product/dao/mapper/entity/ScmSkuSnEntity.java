package com.machine.service.scm.product.dao.mapper.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.machine.starter.mybatis.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@TableName("t_scm_sku_sn")
@EqualsAndHashCode(callSuper = true)
public class ScmSkuSnEntity extends BaseEntity {

    @TableField("sku_id")
    private String skuId;

    @TableField("code")
    private String code;

    @TableField("status")
    private String status;

    @TableField("features")
    private String features;
}
