package com.machine.client.scm.product.dto.input;

import com.machine.sdk.base.envm.pce.PceAuditStatusEnum;
import com.machine.sdk.base.envm.scm.product.ScmProductBusinessStatusEnum;
import com.machine.sdk.base.envm.scm.product.ScmProductSaleStatusEnum;
import com.machine.sdk.base.model.request.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ScmProductQueryPageInputDto extends PageRequest {

    private Set<String> merchantIdSet;

    private Set<String> spuIdSet;

    private Set<String> categoryIdSet;

    private String code;

    private String name;

    private PceAuditStatusEnum auditStatus;

    private ScmProductBusinessStatusEnum businessStatus;

    private ScmProductSaleStatusEnum saleStatus;

    private Long createStartTime;

    private Long createEndTime;
}
