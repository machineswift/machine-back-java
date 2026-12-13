package com.machine.client.scm.series.dto.output;

import com.machine.sdk.base.envm.base.StatusEnum;
import lombok.Data;

import java.util.List;

@Data
public class ScmSeriesDetailOutputDto {

    private String id;

    private String brandId;

    private String code;

    private String name;

    private StatusEnum status;

    private Long sort;

    private List<ScmSeriesBackCategoryRelationOutputDto> backCategoryItemList;

    private String features;

    private String createBy;

    private Long createTime;

    private String updateBy;

    private Long updateTime;
}
