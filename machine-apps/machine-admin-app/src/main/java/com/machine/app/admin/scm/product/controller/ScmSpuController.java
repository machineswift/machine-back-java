package com.machine.app.admin.scm.product.controller;

import cn.hutool.json.JSONUtil;
import com.machine.app.admin.scm.product.business.IScmSpuBusiness;
import com.machine.app.admin.scm.product.controller.vo.request.ScmSpuChangeIdentityRequestVo;
import com.machine.app.admin.scm.product.controller.vo.request.ScmSpuCreateRequestVo;
import com.machine.app.admin.scm.product.controller.vo.request.ScmSpuQueryPageRequestVo;
import com.machine.app.admin.scm.product.controller.vo.request.ScmSpuUpdateRequestVo;
import com.machine.app.admin.scm.product.controller.vo.request.ScmSpuUpdateStatusRequestVo;
import com.machine.app.admin.scm.product.controller.vo.response.ScmSpuDetailResponseVo;
import com.machine.app.admin.scm.product.controller.vo.response.ScmSpuListResponseVo;
import com.machine.app.admin.scm.product.controller.vo.response.ScmSpuSimpleListResponseVo;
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

@Slf4j
@Tag(name = "【SCM】SPU管理")
@RestController
@RequestMapping("admin/scm/spu")
public class ScmSpuController {

    @Autowired
    private IScmSpuBusiness spuBusiness;

    @Operation(summary = "创建SPU")
    @PostMapping("create")
    @PreAuthorize("hasAuthority('MANAGE_APP:SCM:PRODUCT:SPU:CREATE')")
    @WebOperationLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.SCM,
            moduleEntity = ModuleEntityEnum.SCM_SPU,
            operateType = ActionTypeEnum.CREATE,
            operateName = "创建SPU",
            moduleEntityId = "#request.name",
            content = "'创建SPU：' + #request.name",
            diff = false,
            responseEnable = true)
    public IdResponse<String> create(@RequestBody @Validated ScmSpuCreateRequestVo request) {
        log.info("创建SPU，request={}", JSONUtil.toJsonStr(request));
        return new IdResponse<>(spuBusiness.create(request));
    }

    @Operation(summary = "删除SPU")
    @PostMapping("delete")
    @PreAuthorize("hasAuthority('MANAGE_APP:SCM:PRODUCT:SPU:DELETE')")
    @WebOperationLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.SCM,
            moduleEntity = ModuleEntityEnum.SCM_SPU,
            operateType = ActionTypeEnum.DELETE,
            operateName = "删除SPU",
            moduleEntityId = "#request.id",
            content = "'删除SPU：' + #request.id")
    public void deleteById(@RequestBody @Validated IdRequest request) {
        log.info("删除SPU，request={}", JSONUtil.toJsonStr(request));
        spuBusiness.deleteById(request);
    }

    @Operation(summary = "修改SPU")
    @PostMapping("update")
    @PreAuthorize("hasAuthority('MANAGE_APP:SCM:PRODUCT:SPU:UPDATE')")
    @WebOperationLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.SCM,
            moduleEntity = ModuleEntityEnum.SCM_SPU,
            operateType = ActionTypeEnum.UPDATE,
            operateName = "修改SPU",
            moduleEntityId = "#request.id",
            content = "'修改SPU：' + #request.id")
    public void update(@RequestBody @Validated ScmSpuUpdateRequestVo request) {
        log.info("修改SPU，request={}", JSONUtil.toJsonStr(request));
        spuBusiness.update(request);
    }

    @Operation(summary = "修改SPU状态")
    @PostMapping("update_status")
    @PreAuthorize("hasAuthority('MANAGE_APP:SCM:PRODUCT:SPU:UPDATE_STATUS')")
    @WebOperationLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.SCM,
            moduleEntity = ModuleEntityEnum.SCM_SPU,
            operateType = ActionTypeEnum.UPDATE,
            operateName = "修改SPU状态",
            moduleEntityId = "#request.id",
            content = "'修改SPU状态：' + #request.id",
            diff = false)
    public void updateStatus(@RequestBody @Validated ScmSpuUpdateStatusRequestVo request) {
        log.info("修改SPU状态，request={}", JSONUtil.toJsonStr(request));
        spuBusiness.updateStatus(request);
    }

    @Operation(summary = "变更SPU身份信息（类目/品牌/编码/关键属性）")
    @PostMapping("change_identity")
    @PreAuthorize("hasAuthority('MANAGE_APP:SCM:PRODUCT:SPU:CHANGE_IDENTITY')")
    @WebOperationLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.SCM,
            moduleEntity = ModuleEntityEnum.SCM_SPU,
            operateType = ActionTypeEnum.UPDATE,
            operateName = "变更SPU身份信息",
            moduleEntityId = "#request.id",
            content = "'变更SPU身份信息：' + #request.id")
    public void changeIdentity(@RequestBody @Validated ScmSpuChangeIdentityRequestVo request) {
        log.info("变更SPU身份信息，request={}", JSONUtil.toJsonStr(request));
        spuBusiness.changeIdentity(request);
    }

    @Operation(summary = "提交SPU审核")
    @PostMapping("submit_audit")
    @PreAuthorize("hasAuthority('MANAGE_APP:SCM:PRODUCT:SPU:SUBMIT_AUDIT')")
    @WebOperationLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.SCM,
            moduleEntity = ModuleEntityEnum.SCM_SPU,
            operateType = ActionTypeEnum.SUBMIT,
            operateName = "提交SPU审核",
            moduleEntityId = "#request.id",
            content = "'提交SPU审核：' + #request.id")
    public void submitAudit(@RequestBody @Validated IdRequest request) {
        log.info("提交SPU审核，request={}", JSONUtil.toJsonStr(request));
        spuBusiness.submitAudit(request);
    }

    @Operation(summary = "撤回SPU审核")
    @PostMapping("withdraw_audit")
    @PreAuthorize("hasAuthority('MANAGE_APP:SCM:PRODUCT:SPU:WITHDRAW_AUDIT')")
    @WebOperationLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.SCM,
            moduleEntity = ModuleEntityEnum.SCM_SPU,
            operateType = ActionTypeEnum.REVOKE,
            operateName = "撤回SPU审核",
            moduleEntityId = "#request.id",
            content = "'撤回SPU审核：' + #request.id")
    public void withdrawAudit(@RequestBody @Validated IdRequest request) {
        log.info("撤回SPU审核，request={}", JSONUtil.toJsonStr(request));
        spuBusiness.withdrawAudit(request);
    }

    @Operation(summary = "查询SPU详情")
    @PostMapping("detail")
    @PreAuthorize("hasAuthority('MANAGE_APP:SCM:PRODUCT:SPU:DETAIL')")
    @WebApiAccessLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.SCM,
            moduleEntity = ModuleEntityEnum.SCM_SPU,
            operateType = ActionTypeEnum.QUERY,
            operateName = "查询SPU详情")
    public ScmSpuDetailResponseVo getById(@RequestBody @Validated IdRequest request) {
        return spuBusiness.getById(request);
    }

    @Operation(summary = "分页查询SPU（应用于组件弹窗）")
    @PostMapping("page_simple")
    public PageResponse<ScmSpuSimpleListResponseVo> pageSimple(@RequestBody @Validated ScmSpuQueryPageRequestVo request) {
        return spuBusiness.pageSimple(request);
    }

    @Operation(summary = "分页查询SPU")
    @PostMapping("page_expand")
    @PreAuthorize("hasAuthority('MANAGE_APP:SCM:PRODUCT:SPU:PAGE_EXPAND')")
    @WebApiAccessLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.SCM,
            moduleEntity = ModuleEntityEnum.SCM_SPU,
            operateType = ActionTypeEnum.QUERY,
            operateName = "分页查询SPU")
    public PageResponse<ScmSpuListResponseVo> pageExpand(@RequestBody @Validated ScmSpuQueryPageRequestVo request) {
        return spuBusiness.pageExpand(request);
    }
}
