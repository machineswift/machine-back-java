package com.machine.client.scm.product.dto.output;

import com.machine.sdk.base.envm.pce.PceAuditStatusEnum;
import com.machine.sdk.base.envm.scm.product.ScmProductBusinessStatusEnum;
import com.machine.sdk.base.envm.scm.product.ScmProductRiskStatusEnum;
import com.machine.sdk.base.envm.scm.product.ScmProductSaleStatusEnum;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ScmProductListOutputDto {

    private String id;

    private String spuId;

    private String merchantId;

    private String code;

    private String name;

    private PceAuditStatusEnum auditStatus;

    private ScmProductBusinessStatusEnum businessStatus;

    private ScmProductSaleStatusEnum saleStatus;

    private ScmProductRiskStatusEnum riskStatus;

    private String createBy;

    private Long createTime;

    private String updateBy;

    private Long updateTime;
}
