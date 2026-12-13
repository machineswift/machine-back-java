package com.machine.app.admin.scm.freight.controller.vo.response;

import com.machine.client.scm.freight.dto.ScmFreightRuleOutputDto;
import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.sdk.base.envm.scm.freight.ScmFreightChargeTypeEnum;
import com.machine.sdk.base.envm.scm.freight.ScmFreightCombineTypeEnum;
import com.machine.sdk.base.envm.scm.freight.ScmFreightFitTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Schema
@NoArgsConstructor
public class ScmFreightTemplateDetailResponseVo {

    @Schema(description = "模板ID")
    private String id;

    @Schema(description = "商家ID")
    private String merchantId;

    @Schema(description = "商家名称")
    private String merchantName;

    @Schema(description = "模板名称")
    private String name;

    @Schema(description = "计费方式")
    private ScmFreightChargeTypeEnum chargeType;

    @Schema(description = "适用方式")
    private ScmFreightFitTypeEnum fitType;

    @Schema(description = "叠加方式")
    private ScmFreightCombineTypeEnum combineType;

    @Schema(description = "满额包邮金额")
    private BigDecimal freeOverAmount;

    @Schema(description = "默认首件/首重")
    private BigDecimal defaultFirstUnit;

    @Schema(description = "默认首费")
    private BigDecimal defaultFirstFee;

    @Schema(description = "默认续件/续重")
    private BigDecimal defaultAdditionalUnit;

    @Schema(description = "默认续费")
    private BigDecimal defaultAdditionalFee;

    @Schema(description = "状态")
    private StatusEnum status;

    @Schema(description = "是否默认模板")
    private Boolean defaultFlag;

    @Schema(description = "排序")
    private Long sort;

    @Schema(description = "运费规则")
    private List<ScmFreightRuleOutputDto> ruleList;

    @Schema(description = "扩展特性")
    private String features;

    @Schema(description = "创建人")
    private String createBy;

    @Schema(description = "创建人姓名")
    private String createName;

    @Schema(description = "创建时间")
    private Long createTime;

    @Schema(description = "更新人")
    private String updateBy;

    @Schema(description = "更新人姓名")
    private String updateName;

    @Schema(description = "更新时间")
    private Long updateTime;
}
