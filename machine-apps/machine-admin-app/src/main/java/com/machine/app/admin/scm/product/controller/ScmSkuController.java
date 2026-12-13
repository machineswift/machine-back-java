package com.machine.app.admin.scm.product.controller;

import cn.hutool.json.JSONUtil;
import com.machine.app.admin.scm.product.business.IScmSkuBusiness;
import com.machine.app.admin.scm.product.controller.vo.request.ScmSkuBatchCreateRequestVo;
import com.machine.app.admin.scm.product.controller.vo.request.ScmSkuBatchDeleteRequestVo;
import com.machine.app.admin.scm.product.controller.vo.request.ScmSkuBatchUpdateRequestVo;
import com.machine.app.admin.scm.product.controller.vo.request.ScmSkuQueryPageRequestVo;
import com.machine.app.admin.scm.product.controller.vo.request.ScmSkuUpdateMediaRequestVo;
import com.machine.app.admin.scm.product.controller.vo.request.ScmSkuUpdateRequestVo;
import com.machine.app.admin.scm.product.controller.vo.request.ScmSkuUpdateStatusRequestVo;
import com.machine.app.admin.scm.product.controller.vo.response.ScmSkuDetailResponseVo;
import com.machine.app.admin.scm.product.controller.vo.response.ScmSkuExpandListResponseVo;
import com.machine.app.admin.scm.product.controller.vo.response.ScmSkuListResponseVo;
import com.machine.app.admin.scm.product.controller.vo.response.ScmSkuSimpleListResponseVo;
import com.machine.sdk.base.envm.base.ModuleEntityEnum;
import com.machine.sdk.base.envm.base.ModuleEnum;
import com.machine.sdk.base.envm.base.audit.ActionTypeEnum;
import com.machine.sdk.base.envm.base.audit.OperateSourceEnum;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.response.PageResponse;
import com.machine.starter.web.accessLog.annotation.WebApiAccessLog;
import com.machine.starter.web.operateLog.annotation.WebOperationLog;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@Tag(name = "【SCM】SKU管理")
@RestController
@RequestMapping("admin/scm/sku")
public class ScmSkuController {

    @Autowired
    private IScmSkuBusiness skuBusiness;

    @Operation(summary = "批量新增商品SKU")
    @PostMapping("batch_create")
    @PreAuthorize("hasAuthority('MANAGE_APP:SCM:PRODUCT:SKU:BATCH_CREATE')")
    @WebOperationLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.SCM,
            moduleEntity = ModuleEntityEnum.SCM_SKU,
            operateType = ActionTypeEnum.CREATE,
            operateName = "批量新增商品SKU",
            moduleEntityId = "#request.productId",
            content = "'批量新增商品SKU，商品：' + #request.productId")
    public void batchCreate(@RequestBody @Validated ScmSkuBatchCreateRequestVo request) {
        log.info("批量新增商品SKU，request={}", JSONUtil.toJsonStr(request));
        skuBusiness.batchCreate(request);
    }

    @Operation(summary = "批量删除SKU")
    @PostMapping("batch_delete")
    @PreAuthorize("hasAuthority('MANAGE_APP:SCM:PRODUCT:SKU:DELETE')")
    @WebOperationLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.SCM,
            moduleEntity = ModuleEntityEnum.SCM_SKU,
            operateType = ActionTypeEnum.DELETE,
            operateName = "批量删除SKU",
            moduleEntityId = "#request.productId",
            content = "'批量删除SKU，商品：' + #request.productId + '，SKU数：' + #request.skuIdList.size()")
    public void batchDelete(@RequestBody @Validated ScmSkuBatchDeleteRequestVo request) {
        log.info("批量删除SKU，request={}", JSONUtil.toJsonStr(request));
        skuBusiness.batchDelete(request);
    }

    @Operation(summary = "修改单个SKU")
    @PostMapping("update")
    @PreAuthorize("hasAuthority('MANAGE_APP:SCM:PRODUCT:SKU:UPDATE')")
    @WebOperationLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.SCM,
            moduleEntity = ModuleEntityEnum.SCM_SKU,
            operateType = ActionTypeEnum.UPDATE,
            operateName = "修改单个SKU",
            moduleEntityId = "#request.id",
            content = "'修改单个SKU：' + #request.id")
    public void update(@RequestBody @Validated ScmSkuUpdateRequestVo request) {
        log.info("修改单个SKU，request={}", JSONUtil.toJsonStr(request));
        skuBusiness.update(request);
    }

    @Operation(summary = "批量修改商品SKU")
    @PostMapping("batch_update")
    @PreAuthorize("hasAuthority('MANAGE_APP:SCM:PRODUCT:SKU:BATCH_UPDATE')")
    @WebOperationLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.SCM,
            moduleEntity = ModuleEntityEnum.SCM_SKU,
            operateType = ActionTypeEnum.UPDATE,
            operateName = "批量修改商品SKU",
            moduleEntityId = "#request.productId",
            content = "'批量修改商品SKU，商品：' + #request.productId")
    public void batchUpdate(@RequestBody @Validated ScmSkuBatchUpdateRequestVo request) {
        log.info("批量修改商品SKU，request={}", JSONUtil.toJsonStr(request));
        skuBusiness.batchUpdate(request);
    }

    @Operation(summary = "修改单个SKU附件")
    @PostMapping("update_media")
    @PreAuthorize("hasAuthority('MANAGE_APP:SCM:PRODUCT:SKU:UPDATE_MEDIA')")
    @WebOperationLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.SCM,
            moduleEntity = ModuleEntityEnum.SCM_SKU,
            operateType = ActionTypeEnum.UPDATE,
            operateName = "修改单个SKU附件",
            moduleEntityId = "#request.skuId",
            content = "'修改单个SKU附件，SKU：' + #request.skuId")
    public void updateMedia(@RequestBody @Validated ScmSkuUpdateMediaRequestVo request) {
        log.info("修改单个SKU附件，request={}", JSONUtil.toJsonStr(request));
        skuBusiness.updateMedia(request);
    }

    @Operation(summary = "启用/禁用SKU")
    @PostMapping("update_status")
    @PreAuthorize("hasAuthority('MANAGE_APP:SCM:PRODUCT:SKU:UPDATE_STATUS')")
    @WebOperationLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.SCM,
            moduleEntity = ModuleEntityEnum.SCM_SKU,
            operateType = ActionTypeEnum.UPDATE,
            operateName = "启用/禁用SKU",
            moduleEntityId = "#request.skuId",
            content = "'启用/禁用SKU：' + #request.skuId + '，状态：' + #request.status")
    public void updateStatus(@RequestBody @Validated ScmSkuUpdateStatusRequestVo request) {
        log.info("启用/禁用SKU，request={}", JSONUtil.toJsonStr(request));
        skuBusiness.updateStatus(request);
    }

    @Operation(summary = "查询SKU详情")
    @PostMapping("detail")
    @PreAuthorize("hasAuthority('MANAGE_APP:SCM:PRODUCT:SKU:DETAIL')")
    @WebApiAccessLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.SCM,
            moduleEntity = ModuleEntityEnum.SCM_SKU,
            operateType = ActionTypeEnum.QUERY,
            operateName = "查询SKU详情")
    public ScmSkuDetailResponseVo getById(@RequestBody @Validated IdRequest request) {
        return skuBusiness.getById(request);
    }

    @Operation(summary = "查询商品下的SKU列表")
    @PostMapping("list_by_product_id")
    @PreAuthorize("hasAuthority('MANAGE_APP:SCM:PRODUCT:SKU:LIST_BY_PRODUCT_ID')")
    @WebApiAccessLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.SCM,
            moduleEntity = ModuleEntityEnum.SCM_SKU,
            operateType = ActionTypeEnum.QUERY,
            operateName = "查询商品下的SKU列表")
    public List<ScmSkuListResponseVo> listByProductId(@RequestBody @Validated IdRequest request) {
        return skuBusiness.listByProductId(request);
    }

    @Operation(summary = "分页查询SKU（应用于组件弹窗）")
    @PostMapping("page_simple")
    public PageResponse<ScmSkuSimpleListResponseVo> pageSimple(@RequestBody @Validated ScmSkuQueryPageRequestVo request) {
        return skuBusiness.pageSimple(request);
    }

    @Operation(summary = "分页查询SKU")
    @PostMapping("page_expand")
    @PreAuthorize("hasAuthority('MANAGE_APP:SCM:PRODUCT:SKU:PAGE_EXPAND')")
    @WebApiAccessLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.SCM,
            moduleEntity = ModuleEntityEnum.SCM_SKU,
            operateType = ActionTypeEnum.QUERY,
            operateName = "分页查询SKU")
    public PageResponse<ScmSkuExpandListResponseVo> pageExpand(@RequestBody @Validated ScmSkuQueryPageRequestVo request) {
        return skuBusiness.pageExpand(request);
    }
}
