package com.machine.client.scm.freight.dto.input;

import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.sdk.base.envm.scm.freight.ScmFreightChargeTypeEnum;
import com.machine.sdk.base.envm.scm.freight.ScmFreightFitTypeEnum;
import com.machine.sdk.base.model.request.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ScmFreightTemplateQueryPageInputDto extends PageRequest {

    private List<String> merchantIdList;

    private String name;

    private StatusEnum status;

    private ScmFreightChargeTypeEnum chargeType;

    private ScmFreightFitTypeEnum fitType;

    private Boolean defaultFlag;

    private Long createStartTime;

    private Long createEndTime;
}
