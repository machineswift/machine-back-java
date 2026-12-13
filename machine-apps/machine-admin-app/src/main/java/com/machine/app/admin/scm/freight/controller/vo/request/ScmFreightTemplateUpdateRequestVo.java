package com.machine.app.admin.scm.freight.controller.vo.request;

import com.machine.client.scm.freight.dto.ScmFreightRuleItemDto;
import com.machine.sdk.base.envm.scm.freight.ScmFreightChargeTypeEnum;
import com.machine.sdk.base.envm.scm.freight.ScmFreightCombineTypeEnum;
import com.machine.sdk.base.envm.scm.freight.ScmFreightFitTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema
@NoArgsConstructor
public class ScmFreightTemplateUpdateRequestVo {

    @NotBlank(message = "模板ID不能为空")
    @Size(max = 32, message = "模板ID长度不能超过32")
    @Schema(description = "模板ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private String id;

    @NotBlank(message = "商家ID不能为空")
    @Size(max = 32, message = "商家ID长度不能超过32")
    @Schema(description = "商家ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private String merchantId;

    @NotBlank(message = "模板名称不能为空")
    @Size(max = 64, message = "模板名称长度不能超过64")
    @Schema(description = "模板名称，同一商家下唯一", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @NotNull(message = "计费方式不能为空")
    @Schema(description = "计费方式：QUANTITY按件数，WEIGHT按重量(kg)，VOLUME按体积(m³)",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private ScmFreightChargeTypeEnum chargeType;

    @NotNull(message = "适用范围不能为空")
    @Schema(description = "适用范围：SINGLE单品运费，SHOP店铺运费，MIX单品+店铺混合",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private ScmFreightFitTypeEnum fitType;

    @NotNull(message = "一单多品计算方式不能为空")
    @Schema(description = "一单多品计算方式：SUM叠加计算，MAX按最高值计算",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private ScmFreightCombineTypeEnum combineType;

    @DecimalMin(value = "0.00", message = "满额包邮金额不能小于0")
    @Schema(description = "满额包邮金额阈值，为空表示不包邮")
    private BigDecimal freeOverAmount;

    @NotNull(message = "默认首件/首重/首体积不能为空")
    @DecimalMin(value = "0.01", message = "默认首件/首重/首体积必须大于0")
    @Schema(description = "默认首件/首重/首体积，口径随 chargeType",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal defaultFirstUnit;

    @NotNull(message = "默认首费不能为空")
    @DecimalMin(value = "0.00", message = "默认首费不能小于0")
    @DecimalMax(value = "999.99", message = "默认首费不能超过999.99")
    @Schema(description = "默认首件/首重/首体积运费", requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal defaultFirstFee;

    @NotNull(message = "默认续件/续重/续体积不能为空")
    @DecimalMin(value = "0.01", message = "默认续件/续重/续体积必须大于0")
    @Schema(description = "默认续件/续重/续体积步长", requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal defaultAdditionalUnit;

    @NotNull(message = "默认续费不能为空")
    @DecimalMin(value = "0.00", message = "默认续费不能小于0")
    @DecimalMax(value = "999.99", message = "默认续费不能超过999.99")
    @Schema(description = "默认续件/续重/续体积运费，且不能大于首费（服务层校验）",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal defaultAdditionalFee;

    @Schema(description = "排序，值大的靠前")
    private Long sort;

    @Valid
    @Schema(description = "指定地区运费规则；全量覆盖提交，为空表示全部地区使用默认运费")
    private List<ScmFreightRuleItemDto> ruleList;

    @Schema(description = "扩展特性JSON，如是否区分货到付款")
    private String features;
}
