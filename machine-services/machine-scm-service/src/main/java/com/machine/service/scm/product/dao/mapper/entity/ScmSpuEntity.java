package com.machine.service.scm.product.dao.mapper.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.sdk.base.envm.pce.PceAuditStatusEnum;
import com.machine.starter.mybatis.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@TableName("t_scm_spu")
@EqualsAndHashCode(callSuper = true)
public class ScmSpuEntity extends BaseEntity {

    @TableField("category_id")
    private String categoryId;

    @TableField("brand_id")
    private String brandId;

    @TableField("code")
    private String code;

    @TableField("name")
    private String name;

    @TableField("status")
    private StatusEnum status;

    @TableField("audit_status")
    private PceAuditStatusEnum auditStatus;

    @TableField("sort")
    private Long sort;

    @TableField("features")
    private String features;

    @TableField("series_id")
    private String seriesId;
}
