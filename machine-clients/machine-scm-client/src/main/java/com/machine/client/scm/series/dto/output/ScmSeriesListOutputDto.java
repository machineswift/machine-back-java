package com.machine.client.scm.series.dto.output;

import com.machine.sdk.base.envm.base.StatusEnum;
import lombok.Data;

@Data
public class ScmSeriesListOutputDto {

    private String id;

    private String brandId;

    private String code;

    private String name;

    private StatusEnum status;

    private Long sort;

    private Integer backCategoryNumber;

    private String features;

    private String createBy;

    private Long createTime;

    private String updateBy;

    private Long updateTime;
}
