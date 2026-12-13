package com.machine.app.admin.scm.product.controller.vo.request;

import com.machine.sdk.base.envm.pce.PceAuditStatusEnum;
import com.machine.sdk.base.envm.scm.product.ScmProductBusinessStatusEnum;
import com.machine.sdk.base.envm.scm.product.ScmProductSaleStatusEnum;
import com.machine.sdk.base.model.request.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@Schema
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ScmProductQueryPageRequestVo extends PageRequest {

    @Schema(description = "商家ID集合")
    private Set<String> merchantIdSet;

    @Schema(description = "SPU ID集合")
    private Set<String> spuIdSet;

    @Schema(description = "类目ID集合")
    private Set<String> categoryIdSet;

    @Schema(description = "商品编码")
    private String code;

    @Schema(description = "商品名称")
    private String name;

    @Schema(description = "审核状态")
    private PceAuditStatusEnum auditStatus;

    @Schema(description = "业务状态")
    private ScmProductBusinessStatusEnum businessStatus;

    @Schema(description = "销售状态")
    private ScmProductSaleStatusEnum saleStatus;

    @Schema(description = "创建开始时间")
    private Long createStartTime;

    @Schema(description = "创建结束时间")
    private Long createEndTime;
}
