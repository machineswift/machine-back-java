package com.machine.service.scm.brand.dao.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.starter.mybatis.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_scm_back_category_brand_relation")
public class ScmBackCategoryBrandRelationEntity extends BaseEntity {

    private String backCategoryId;

    private String brandId;

    private StatusEnum status;

    private Boolean requiredFlag;

    private Boolean displayFlag;

    private Boolean searchableFlag;

    private Boolean recommendFlag;

    private Long sort;

    private String features;
}
