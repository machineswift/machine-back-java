package com.machine.client.scm.brand.dto.output;

import com.machine.sdk.base.envm.base.StatusEnum;
import lombok.Data;

@Data
public class ScmBrandConfigDetailOutputDto {

    private String id;

    private String brandId;

    private StatusEnum status;

    private String features;

    private String createBy;

    private Long createTime;

    private String updateBy;

    private Long updateTime;

}
