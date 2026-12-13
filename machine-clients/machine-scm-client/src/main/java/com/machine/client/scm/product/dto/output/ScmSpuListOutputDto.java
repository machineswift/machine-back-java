package com.machine.client.scm.product.dto.output;

import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.sdk.base.envm.pce.PceAuditStatusEnum;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ScmSpuListOutputDto {

    private String id;

    private String categoryId;

    private String brandId;

    private String seriesId;

    private String code;

    private String name;

    private StatusEnum status;

    private PceAuditStatusEnum auditStatus;

    private Long sort;

    private Long createTime;

    private Long updateTime;
}
