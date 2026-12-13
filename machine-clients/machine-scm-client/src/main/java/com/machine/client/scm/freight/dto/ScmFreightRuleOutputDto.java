package com.machine.client.scm.freight.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
public class ScmFreightRuleOutputDto {

    private String id;

    private String name;

    private BigDecimal firstUnit;

    private BigDecimal firstFee;

    private BigDecimal additionalUnit;

    private BigDecimal additionalFee;

    private Long sort;

    private List<String> areaIdList;
}
