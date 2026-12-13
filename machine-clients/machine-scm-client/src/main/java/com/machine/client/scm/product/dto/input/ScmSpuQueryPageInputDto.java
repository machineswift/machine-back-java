package com.machine.client.scm.product.dto.input;

import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.sdk.base.envm.pce.PceAuditStatusEnum;
import com.machine.sdk.base.model.request.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ScmSpuQueryPageInputDto extends PageRequest {

    private Set<String> categoryIdSet;

    private Set<String> brandIdSet;

    private String seriesId;

    private String code;

    private String name;

    private StatusEnum status;

    private PceAuditStatusEnum auditStatus;

    private Long createStartTime;

    private Long createEndTime;
}
