package com.machine.client.scm.brand.dto.input;

import com.machine.sdk.base.model.request.PageRequest;
import com.machine.sdk.base.envm.base.StatusEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Set;

@Data
@EqualsAndHashCode(callSuper = true)
public class ScmBrandConfigQueryPageInputDto extends PageRequest {

    private String brandId;

    private Set<String> backCategoryIdSet;

    private StatusEnum status;

    private Long createStartTime;

    private Long createEndTime;

    private Long updateStartTime;

    private Long updateEndTime;
}
