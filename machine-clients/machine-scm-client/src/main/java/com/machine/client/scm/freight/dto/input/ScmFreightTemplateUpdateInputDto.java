package com.machine.client.scm.freight.dto.input;

import com.machine.client.scm.freight.dto.ScmFreightRuleItemDto;
import com.machine.sdk.base.envm.scm.freight.ScmFreightChargeTypeEnum;
import com.machine.sdk.base.envm.scm.freight.ScmFreightCombineTypeEnum;
import com.machine.sdk.base.envm.scm.freight.ScmFreightFitTypeEnum;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
public class ScmFreightTemplateUpdateInputDto {

    @NotBlank
    @Size(max = 32)
    private String id;

    @NotBlank
    @Size(max = 32)
    private String merchantId;

    @NotBlank
    @Size(max = 64)
    private String name;

    @NotNull
    private ScmFreightChargeTypeEnum chargeType;

    @NotNull
    private ScmFreightFitTypeEnum fitType;

    @NotNull
    private ScmFreightCombineTypeEnum combineType;

    @DecimalMin(value = "0.00", message = "满额包邮金额不能小于0")
    private BigDecimal freeOverAmount;

    @NotNull
    @DecimalMin(value = "0.01", message = "默认首件/首重/首体积必须大于0")
    private BigDecimal defaultFirstUnit;

    @NotNull
    @DecimalMin(value = "0.00", message = "默认首费不能小于0")
    @DecimalMax(value = "999.99", message = "默认首费不能超过999.99")
    private BigDecimal defaultFirstFee;

    @NotNull
    @DecimalMin(value = "0.01", message = "默认续件/续重/续体积必须大于0")
    private BigDecimal defaultAdditionalUnit;

    @NotNull
    @DecimalMin(value = "0.00", message = "默认续费不能小于0")
    @DecimalMax(value = "999.99", message = "默认续费不能超过999.99")
    private BigDecimal defaultAdditionalFee;



    private Long sort;

    @Valid
    private List<ScmFreightRuleItemDto> ruleList;

    private String features;
}
