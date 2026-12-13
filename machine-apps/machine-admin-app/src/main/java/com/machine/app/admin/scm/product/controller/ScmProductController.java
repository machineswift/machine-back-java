package com.machine.app.admin.scm.product.controller;

import cn.hutool.json.JSONUtil;
import com.machine.app.admin.scm.product.business.IScmProductBusiness;
import com.machine.app.admin.scm.product.controller.vo.request.ScmProductCreateRequestVo;
import com.machine.app.admin.scm.product.controller.vo.request.ScmProductOffSaleRequestVo;
import com.machine.app.admin.scm.product.controller.vo.request.ScmProductQueryPageRequestVo;
import com.machine.app.admin.scm.product.controller.vo.request.ScmProductUpdateFreightTemplateRequestVo;
import com.machine.app.admin.scm.product.controller.vo.request.ScmProductUpdateRequestVo;
import com.machine.app.admin.scm.product.controller.vo.response.ScmProductDetailResponseVo;
import com.machine.app.admin.scm.product.controller.vo.response.ScmProductListResponseVo;
import com.machine.app.admin.scm.product.controller.vo.response.ScmProductSimpleListResponseVo;
import com.machine.sdk.base.envm.base.ModuleEntityEnum;
import com.machine.sdk.base.envm.base.ModuleEnum;
import com.machine.sdk.base.envm.base.audit.ActionTypeEnum;
import com.machine.sdk.base.envm.base.audit.OperateSourceEnum;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.response.IdResponse;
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

/**
 * 商品管理
 */
@Slf4j
@Tag(name = "【SCM】商品管理")
@RestController
@RequestMapping("admin/scm/product")
public class ScmProductController {

    @Autowired
    private IScmProductBusiness productBusiness;

    @Operation(summary = "创建商品")
    @PostMapping("create")
    @PreAuthorize("hasAuthority('MANAGE_APP:SCM:PRODUCT:PRODUCT:CREATE')")
    @WebOperationLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.SCM,
            moduleEntity = ModuleEntityEnum.SCM_PRODUCT,
            operateType = ActionTypeEnum.CREATE,
            operateName = "创建商品",
            moduleEntityId = "#request.name",
            content = "'创建商品：' + #request.name",
            diff = false,
            responseEnable = true)
    public IdResponse<String> create(@RequestBody @Validated ScmProductCreateRequestVo request) {
        log.info("创建商品，request={}", JSONUtil.toJsonStr(request));
        return new IdResponse<>(productBusiness.create(request));
    }

    @Operation(summary = "删除商品")
    @PostMapping("delete")
    @PreAuthorize("hasAuthority('MANAGE_APP:SCM:PRODUCT:PRODUCT:DELETE')")
    @WebOperationLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.SCM,
            moduleEntity = ModuleEntityEnum.SCM_PRODUCT,
            operateType = ActionTypeEnum.DELETE,
            operateName = "删除商品",
            moduleEntityId = "#request.id",
            content = "'删除商品：' + #request.id")
    public void deleteById(@RequestBody @Validated IdRequest request) {
        log.info("删除商品，request={}", JSONUtil.toJsonStr(request));
        productBusiness.deleteById(request);
    }

    @Operation(summary = "修改商品")
    @PostMapping("update")
    @PreAuthorize("hasAuthority('MANAGE_APP:SCM:PRODUCT:PRODUCT:UPDATE')")
    @WebOperationLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.SCM,
            moduleEntity = ModuleEntityEnum.SCM_PRODUCT,
            operateType = ActionTypeEnum.UPDATE,
            operateName = "修改商品",
            moduleEntityId = "#request.id",
            content = "'修改商品：' + #request.id")
    public void update(@RequestBody @Validated ScmProductUpdateRequestVo request) {
        log.info("修改商品，request={}", JSONUtil.toJsonStr(request));
        productBusiness.update(request);
    }

    @Operation(summary = "设置/取消商品运费模板")
    @PostMapping("update_freight_template")
    @PreAuthorize("hasAuthority('MANAGE_APP:SCM:PRODUCT:PRODUCT:UPDATE_FREIGHT_TEMPLATE')")
    @WebOperationLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.SCM,
            moduleEntity = ModuleEntityEnum.SCM_PRODUCT,
            operateType = ActionTypeEnum.UPDATE,
            operateName = "设置/取消商品运费模板",
            moduleEntityId = "#request.id",
            content = "'设置/取消商品运费模板：' + #request.id + (#request.freightTemplateId == null ? '，使用商家默认模板' : '，模板：' + #request.freightTemplateId)")
    public void updateFreightTemplate(@RequestBody @Validated ScmProductUpdateFreightTemplateRequestVo request) {
        log.info("设置/取消商品运费模板，request={}", JSONUtil.toJsonStr(request));
        productBusiness.updateFreightTemplate(request);
    }

    @Operation(summary = "提交商品审核")
    @PostMapping("submit_audit")
    @PreAuthorize("hasAuthority('MANAGE_APP:SCM:PRODUCT:PRODUCT:SUBMIT_AUDIT')")
    @WebOperationLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.SCM,
            moduleEntity = ModuleEntityEnum.SCM_PRODUCT,
            operateType = ActionTypeEnum.SUBMIT,
            operateName = "提交商品审核",
            moduleEntityId = "#request.id",
            content = "'提交商品审核：' + #request.id")
    public void submitAudit(@RequestBody @Validated IdRequest request) {
        log.info("提交商品审核，request={}", JSONUtil.toJsonStr(request));
        productBusiness.submitAudit(request);
    }

    @Operation(summary = "撤回商品审核")
    @PostMapping("withdraw_audit")
    @PreAuthorize("hasAuthority('MANAGE_APP:SCM:PRODUCT:PRODUCT:WITHDRAW_AUDIT')")
    @WebOperationLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.SCM,
            moduleEntity = ModuleEntityEnum.SCM_PRODUCT,
            operateType = ActionTypeEnum.REVOKE,
            operateName = "撤回商品审核",
            moduleEntityId = "#request.id",
            content = "'撤回商品审核：' + #request.id")
    public void withdrawAudit(@RequestBody @Validated IdRequest request) {
        log.info("撤回商品审核，request={}", JSONUtil.toJsonStr(request));
        productBusiness.withdrawAudit(request);
    }

    @Operation(summary = "商品上架")
    @PostMapping("on_sale")
    @PreAuthorize("hasAuthority('MANAGE_APP:SCM:PRODUCT:PRODUCT:ON_SALE')")
    @WebOperationLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.SCM,
            moduleEntity = ModuleEntityEnum.SCM_PRODUCT,
            operateType = ActionTypeEnum.ENABLE,
            operateName = "商品上架",
            moduleEntityId = "#request.id",
            content = "'商品上架：' + #request.id")
    public void onSale(@RequestBody @Validated IdRequest request) {
        log.info("商品上架，request={}", JSONUtil.toJsonStr(request));
        productBusiness.onSale(request);
    }

    @Operation(summary = "商品下架")
    @PostMapping("off_sale")
    @PreAuthorize("hasAuthority('MANAGE_APP:SCM:PRODUCT:PRODUCT:OFF_SALE')")
    @WebOperationLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.SCM,
            moduleEntity = ModuleEntityEnum.SCM_PRODUCT,
            operateType = ActionTypeEnum.DISABLE,
            operateName = "商品下架",
            moduleEntityId = "#request.id",
            content = "'商品下架：' + #request.id + '，原因：' + #request.reason")
    public void offSale(@RequestBody @Validated ScmProductOffSaleRequestVo request) {
        log.info("商品下架，request={}", JSONUtil.toJsonStr(request));
        productBusiness.offSale(request);
    }

    @Operation(summary = "系统下架商品")
    @PostMapping("system_off")
    @PreAuthorize("hasAuthority('MANAGE_APP:SCM:PRODUCT:PRODUCT:SYSTEM_OFF')")
    @WebOperationLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.SCM,
            moduleEntity = ModuleEntityEnum.SCM_PRODUCT,
            operateType = ActionTypeEnum.LOCK,
            operateName = "系统下架商品",
            moduleEntityId = "#request.id",
            content = "'系统下架商品：' + #request.id + '，原因：' + #request.reason")
    public void systemOffSale(@RequestBody @Validated ScmProductOffSaleRequestVo request) {
        log.info("系统下架商品，request={}", JSONUtil.toJsonStr(request));
        productBusiness.systemOffSale(request);
    }

    @Operation(summary = "查询商品详情")
    @PostMapping("detail")
    @PreAuthorize("hasAuthority('MANAGE_APP:SCM:PRODUCT:PRODUCT:DETAIL')")
    @WebApiAccessLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.SCM,
            moduleEntity = ModuleEntityEnum.SCM_PRODUCT,
            operateType = ActionTypeEnum.QUERY,
            operateName = "查询商品详情")
    public ScmProductDetailResponseVo getById(@RequestBody @Validated IdRequest request) {
        return productBusiness.getById(request);
    }

    @Operation(summary = "分页查询商品（应用于组件弹窗）")
    @PostMapping("page_simple")
    public PageResponse<ScmProductSimpleListResponseVo> pageSimple(@RequestBody @Validated ScmProductQueryPageRequestVo request) {
        return productBusiness.pageSimple(request);
    }

    @Operation(summary = "分页查询商品")
    @PostMapping("page_expand")
    @PreAuthorize("hasAuthority('MANAGE_APP:SCM:PRODUCT:PRODUCT:PAGE_EXPAND')")
    @WebApiAccessLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.SCM,
            moduleEntity = ModuleEntityEnum.SCM_PRODUCT,
            operateType = ActionTypeEnum.QUERY,
            operateName = "分页查询商品")
    public PageResponse<ScmProductListResponseVo> pageExpand(@RequestBody @Validated ScmProductQueryPageRequestVo request) {
        return productBusiness.pageExpand(request);
    }
}
