package com.machine.client.scm.freight.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
public class ScmFreightRuleItemDto {

    /**
     * 规则名称，如“华东区”；同一模板下唯一（uk_t_scm_freight_template_rule_01）。
     */
    @NotBlank
    @Size(max = 64)
    private String name;

    /**
     * 首件/首重/首体积，口径随模板 chargeType；必须大于 0。
     */
    @NotNull
    @DecimalMin(value = "0.01", message = "首件/首重/首体积必须大于0")
    private BigDecimal firstUnit;

    /**
     * 首费，0.00~999.99。
     */
    @NotNull
    @DecimalMin(value = "0.00", message = "首费不能小于0")
    @DecimalMax(value = "999.99", message = "首费不能超过999.99")
    private BigDecimal firstFee;

    /**
     * 续件/续重/续体积步长，必须大于 0。
     */
    @NotNull
    @DecimalMin(value = "0.01", message = "续件/续重/续体积必须大于0")
    private BigDecimal additionalUnit;

    /**
     * 续费，0.00~999.99；且不能大于首费（跨字段规则由服务层校验）。
     */
    @NotNull
    @DecimalMin(value = "0.00", message = "续费不能小于0")
    @DecimalMax(value = "999.99", message = "续费不能超过999.99")
    private BigDecimal additionalFee;

    private Long sort;

    /**
     * 指定地区ID集合，可挂省/市/区任意层级；规则本身必须至少指定一个地区。
     */
    @NotEmpty(message = "指定地区不能为空")
    private List<@NotBlank @Size(max = 32) String> areaIdList;

    private String features;
}
