package com.machine.client.scm.freight.dto.output;

import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.sdk.base.envm.scm.freight.ScmFreightChargeTypeEnum;
import com.machine.sdk.base.envm.scm.freight.ScmFreightCombineTypeEnum;
import com.machine.sdk.base.envm.scm.freight.ScmFreightFitTypeEnum;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ScmFreightTemplateListOutputDto {

    private String id;

    private String merchantId;

    private String merchantName;

    private String name;

    private ScmFreightChargeTypeEnum chargeType;

    private ScmFreightFitTypeEnum fitType;

    private ScmFreightCombineTypeEnum combineType;

    private StatusEnum status;

    private Boolean defaultFlag;

    private Long sort;

    private String createName;

    private String createBy;

    private Long createTime;

    private String updateBy;

    private String updateName;

    private Long updateTime;
}
