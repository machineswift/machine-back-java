package com.machine.service.scm.brand.dao.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.starter.mybatis.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_scm_brand_config")
public class ScmBrandConfigEntity extends BaseEntity {

    private String brandId;

    private StatusEnum status;

    private String features;
}
