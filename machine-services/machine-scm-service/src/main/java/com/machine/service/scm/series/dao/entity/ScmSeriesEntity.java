package com.machine.service.scm.series.dao.entity;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.starter.mybatis.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_scm_series")
public class ScmSeriesEntity extends BaseEntity {

    private String brandId;

    private String code;

    private String name;

    private StatusEnum status;

    private Long sort;

    /**
     * 更新时允许置空（null 表示清空）
     */
    @TableField(value = "features", updateStrategy = FieldStrategy.ALWAYS)
    private String features;
}
