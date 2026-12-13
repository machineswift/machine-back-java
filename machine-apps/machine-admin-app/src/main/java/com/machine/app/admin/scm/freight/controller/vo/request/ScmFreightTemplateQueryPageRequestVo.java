package com.machine.app.admin.scm.freight.controller.vo.request;

import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.sdk.base.envm.scm.freight.ScmFreightChargeTypeEnum;
import com.machine.sdk.base.envm.scm.freight.ScmFreightFitTypeEnum;
import com.machine.sdk.base.model.request.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Schema
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ScmFreightTemplateQueryPageRequestVo extends PageRequest {

    @Schema(description = "商家ID集合")
    private List<String> merchantIdList;

    @Schema(description = "模板名称")
    private String name;

    @Schema(description = "状态")
    private StatusEnum status;

    @Schema(description = "计费方式")
    private ScmFreightChargeTypeEnum chargeType;

    @Schema(description = "适用范围")
    private ScmFreightFitTypeEnum fitType;

    @Schema(description = "是否默认模板")
    private Boolean defaultFlag;

    @Schema(description = "创建开始时间")
    private Long createStartTime;

    @Schema(description = "创建结束时间")
    private Long createEndTime;
}
