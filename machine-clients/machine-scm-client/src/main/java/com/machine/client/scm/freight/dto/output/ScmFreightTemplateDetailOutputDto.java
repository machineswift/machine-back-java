package com.machine.client.scm.freight.dto.output;

import com.machine.client.scm.freight.dto.ScmFreightRuleOutputDto;
import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.sdk.base.envm.scm.freight.ScmFreightChargeTypeEnum;
import com.machine.sdk.base.envm.scm.freight.ScmFreightCombineTypeEnum;
import com.machine.sdk.base.envm.scm.freight.ScmFreightFitTypeEnum;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
public class ScmFreightTemplateDetailOutputDto {

    private String id;

    private String merchantId;

    private String merchantName;

    private String name;

    private ScmFreightChargeTypeEnum chargeType;

    private ScmFreightFitTypeEnum fitType;

    private ScmFreightCombineTypeEnum combineType;

    private BigDecimal freeOverAmount;

    private BigDecimal defaultFirstUnit;

    private BigDecimal defaultFirstFee;

    private BigDecimal defaultAdditionalUnit;

    private BigDecimal defaultAdditionalFee;

    private StatusEnum status;

    private Boolean defaultFlag;

    private Long sort;

    private List<ScmFreightRuleOutputDto> ruleList;

    private String features;

    private String createBy;

    private String createName;

    private Long createTime;

    private String updateBy;

    private String updateName;

    private Long updateTime;
}
