package com.machine.client.scm.brand.dto.output;

import com.machine.sdk.base.envm.base.StatusEnum;
import lombok.Data;

@Data
public class ScmBrandConfigBackCategoryRelationOutputDto {

    private String id;

    private String backCategoryId;

    private String brandId;

    private StatusEnum status;

    private Boolean requiredFlag;

    private Boolean displayFlag;

    private Boolean searchableFlag;

    private Boolean recommendFlag;

    private Long sort;

    private String features;

    private String createBy;

    private Long createTime;

    private String updateBy;

    private Long updateTime;
}
