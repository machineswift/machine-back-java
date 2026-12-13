package com.machine.service.scm.product.service;

import com.machine.client.scm.product.dto.input.ScmProductAuditInputDto;
import com.machine.client.scm.product.dto.input.ScmProductCreateInputDto;
import com.machine.client.scm.product.dto.input.ScmProductQueryPageInputDto;
import com.machine.client.scm.product.dto.input.ScmProductUpdateFreightTemplateInputDto;
import com.machine.client.scm.product.dto.input.ScmProductUpdateInputDto;
import com.machine.client.scm.product.dto.input.ScmProductUpdateSaleStatusInputDto;
import com.machine.client.scm.product.dto.output.ScmProductDetailOutputDto;
import com.machine.client.scm.product.dto.output.ScmProductListOutputDto;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.response.PageResponse;

public interface IScmProductService {

    String create(ScmProductCreateInputDto inputDto);

    /**
     * 删除商品：仅草稿态、未上架、非审核中的商品允许删除；已生效商品应走归档。
     */
    void deleteById(IdRequest request);

    /**
     * 修改商品：spuId/merchantId 为身份字段不可变更，PENDING 审核中不可修改。
     */
    void update(ScmProductUpdateInputDto inputDto);

    /**
     * 设置/取消运费模板：freightTemplateId 为空表示取消关联，回落到商家默认模板。
     */
    void updateFreightTemplate(ScmProductUpdateFreightTemplateInputDto inputDto);

    /**
     * 提交审核：未提交/已拒绝/已取消 → 待审核
     */
    void submitAudit(IdRequest request);

    /**
     * 撤回审核：待审核 → 已取消
     */
    void withdrawAudit(IdRequest request);

    /**
     * 审核结果回调（流程引擎调用）：待审核 → 已通过/已拒绝
     */
    void audit(ScmProductAuditInputDto inputDto);

    /**
     * 更新销售状态：上架要求审核通过，下架/系统下架要求当前在售
     */
    void updateSaleStatus(ScmProductUpdateSaleStatusInputDto inputDto);

    ScmProductDetailOutputDto getById(IdRequest request);

    PageResponse<ScmProductListOutputDto> selectPage(ScmProductQueryPageInputDto inputDto);
}
