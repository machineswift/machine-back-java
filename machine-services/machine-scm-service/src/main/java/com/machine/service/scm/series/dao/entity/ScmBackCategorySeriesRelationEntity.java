package com.machine.service.scm.series.dao.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.machine.starter.mybatis.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_scm_back_category_series_relation")
public class ScmBackCategorySeriesRelationEntity extends BaseEntity {

    private String seriesId;

    private String backCategoryId;

    private Long sort;
}
