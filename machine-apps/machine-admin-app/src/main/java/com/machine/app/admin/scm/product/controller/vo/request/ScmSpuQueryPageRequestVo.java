package com.machine.app.admin.scm.product.controller.vo.request;

import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.sdk.base.envm.pce.PceAuditStatusEnum;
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
public class ScmSpuQueryPageRequestVo extends PageRequest {

    @Schema(description = "类目ID集合（含下级类目）")
    private Set<String> categoryIdSet;

    @Schema(description = "品牌ID集合")
    private Set<String> brandIdSet;

    @Schema(description = "商品系列ID")
    private String seriesId;

    @Schema(description = "SPU编码（精确匹配）")
    private String code;

    @Schema(description = "SPU名称（模糊，忽略大小写）")
    private String name;

    @Schema(description = "状态")
    private StatusEnum status;

    @Schema(description = "审核状态")
    private PceAuditStatusEnum auditStatus;

    @Schema(description = "创建开始时间")
    private Long createStartTime;

    @Schema(description = "创建结束时间")
    private Long createEndTime;
}
