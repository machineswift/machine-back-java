package com.machine.app.admin.scm.product.controller.vo.response;

import com.machine.sdk.base.envm.pce.PceAuditStatusEnum;
import com.machine.sdk.base.envm.scm.product.ScmProductBusinessStatusEnum;
import com.machine.sdk.base.envm.scm.product.ScmProductSaleStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Schema
@NoArgsConstructor
public class ScmProductSimpleListResponseVo {

    @Schema(description = "商品ID")
    private String id;

    @Schema(description = "SPU ID")
    private String spuId;

    @Schema(description = "SPU编码")
    private String spuCode;

    @Schema(description = "SPU名称")
    private String spuName;

    @Schema(description = "商家ID")
    private String merchantId;

    @Schema(description = "商家名称")
    private String merchantName;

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

    @Schema(description = "创建时间")
    private Long createTime;
}
