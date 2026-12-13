package com.machine.client.scm.product;

import com.machine.client.scm.product.dto.input.ScmProductAuditInputDto;
import com.machine.client.scm.product.dto.input.ScmProductCreateInputDto;
import com.machine.client.scm.product.dto.input.ScmProductQueryPageInputDto;
import com.machine.client.scm.product.dto.input.ScmProductUpdateInputDto;
import com.machine.client.scm.product.dto.input.ScmProductUpdateFreightTemplateInputDto;
import com.machine.client.scm.product.dto.input.ScmProductUpdateSaleStatusInputDto;
import com.machine.client.scm.product.dto.output.ScmProductDetailOutputDto;
import com.machine.client.scm.product.dto.output.ScmProductListOutputDto;
import com.machine.sdk.base.config.OpenFeignMinTimeConfig;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.response.PageResponse;
import jakarta.validation.Valid;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "machine-scm-service",
        path = "machine-scm-service/server/scm/product/product",
        configuration = OpenFeignMinTimeConfig.class)
public interface IScmProductClient {

    @PostMapping("create")
    String create(@RequestBody @Valid ScmProductCreateInputDto inputDto);

    /**
     * 删除商品：仅草稿态且未上架、非审核中的商品允许删除；已生效商品应走归档。
     */
    @PostMapping("delete")
    void deleteById(@RequestBody @Valid IdRequest request);

    /**
     * 修改商品：身份字段（spuId/merchantId）不可变更，PENDING 审核中不可修改。
     */
    @PostMapping("update")
    void update(@RequestBody @Valid ScmProductUpdateInputDto inputDto);

    @PostMapping("update_freight_template")
    void updateFreightTemplate(@RequestBody @Valid ScmProductUpdateFreightTemplateInputDto inputDto);

    /**
     * 提交审核：NOT_SUBMITTED/REJECTED/CANCELLED → PENDING；PENDING 与 APPROVED 不允许再次提交。
     * 提交后商品进入锁定态，需先撤回或等待审核结果。
     */
    @PostMapping("submit_audit")
    void submitAudit(@RequestBody @Valid IdRequest request);

    /**
     * 撤回审核：仅 PENDING 可撤回 → CANCELLED，撤回后可继续编辑并重新提交。
     */
    @PostMapping("withdraw_audit")
    void withdrawAudit(@RequestBody @Valid IdRequest request);

    /**
     * 审核回调（流程引擎/内部调用）：仅 PENDING → APPROVED/REJECTED。
     * 审核通过后商品才允许上架。
     */
    @PostMapping("audit")
    void audit(@RequestBody @Valid ScmProductAuditInputDto inputDto);

    /**
     * 上下架：上架（ON_SALE）要求审核状态为 APPROVED，审核未通过不允许上架。
     */
    @PostMapping("update_sale_status")
    void updateSaleStatus(@RequestBody @Valid ScmProductUpdateSaleStatusInputDto inputDto);

    @PostMapping("detail")
    ScmProductDetailOutputDto getById(@RequestBody @Valid IdRequest request);

    @PostMapping("select_page")
    PageResponse<ScmProductListOutputDto> selectPage(@RequestBody @Valid ScmProductQueryPageInputDto inputDto);
}
