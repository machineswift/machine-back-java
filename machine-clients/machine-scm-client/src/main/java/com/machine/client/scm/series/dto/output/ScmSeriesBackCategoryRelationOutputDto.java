package com.machine.client.scm.series.dto.output;

import com.machine.sdk.base.envm.base.StatusEnum;
import lombok.Data;

@Data
public class ScmSeriesBackCategoryRelationOutputDto {

    private String id;

    private String backCategoryId;

    private Long sort;

    private String createBy;

    private Long createTime;

    private String updateBy;

    private Long updateTime;
}
