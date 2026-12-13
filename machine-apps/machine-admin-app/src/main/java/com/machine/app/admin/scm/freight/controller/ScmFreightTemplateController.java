package com.machine.app.admin.scm.freight.controller;

import cn.hutool.json.JSONUtil;
import com.machine.app.admin.scm.freight.business.IScmFreightTemplateBusiness;
import com.machine.app.admin.scm.freight.controller.vo.request.ScmFreightTemplateCreateRequestVo;
import com.machine.app.admin.scm.freight.controller.vo.request.ScmFreightTemplateQueryListRequestVo;
import com.machine.app.admin.scm.freight.controller.vo.request.ScmFreightTemplateQueryPageRequestVo;
import com.machine.app.admin.scm.freight.controller.vo.request.ScmFreightTemplateSetDefaultRequestVo;
import com.machine.app.admin.scm.freight.controller.vo.request.ScmFreightTemplateUpdateRequestVo;
import com.machine.app.admin.scm.freight.controller.vo.request.ScmFreightTemplateUpdateStatusRequestVo;
import com.machine.app.admin.scm.freight.controller.vo.response.ScmFreightTemplateDetailResponseVo;
import com.machine.app.admin.scm.freight.controller.vo.response.ScmFreightTemplateListResponseVo;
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

import java.util.List;

@Slf4j
@Tag(name = "【SCM】运费模板管理")
@RestController
@RequestMapping("admin/scm/freight_template")
public class ScmFreightTemplateController {

    @Autowired
    private IScmFreightTemplateBusiness freightTemplateBusiness;

    @Operation(summary = "创建运费模板")
    @PostMapping("create")
    @PreAuthorize("hasAuthority('MANAGE_APP:SCM:CONFIG:FREIGHT_TEMPLATE:CREATE')")
    @WebOperationLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.SCM,
            moduleEntity = ModuleEntityEnum.SCM_FREIGHT_TEMPLATE,
            operateType = ActionTypeEnum.CREATE,
            operateName = "创建运费模板",
            moduleEntityId = "#request.name",
            content = "'创建运费模板：' + #request.name",
            diff = false,
            responseEnable = true)
    public IdResponse<String> create(@RequestBody @Validated ScmFreightTemplateCreateRequestVo request) {
        log.info("创建运费模板，request={}", JSONUtil.toJsonStr(request));
        return new IdResponse<>(freightTemplateBusiness.create(request));
    }

    @Operation(summary = "删除运费模板")
    @PostMapping("delete")
    @PreAuthorize("hasAuthority('MANAGE_APP:SCM:CONFIG:FREIGHT_TEMPLATE:DELETE')")
    @WebOperationLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.SCM,
            moduleEntity = ModuleEntityEnum.SCM_FREIGHT_TEMPLATE,
            operateType = ActionTypeEnum.DELETE,
            operateName = "删除运费模板",
            moduleEntityId = "#request.id",
            content = "'删除运费模板：' + #request.id")
    public void deleteById(@RequestBody @Validated IdRequest request) {
        log.info("删除运费模板，request={}", JSONUtil.toJsonStr(request));
        freightTemplateBusiness.deleteById(request);
    }

    @Operation(summary = "修改运费模板")
    @PostMapping("update")
    @PreAuthorize("hasAuthority('MANAGE_APP:SCM:CONFIG:FREIGHT_TEMPLATE:UPDATE')")
    @WebOperationLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.SCM,
            moduleEntity = ModuleEntityEnum.SCM_FREIGHT_TEMPLATE,
            operateType = ActionTypeEnum.UPDATE,
            operateName = "修改运费模板",
            moduleEntityId = "#request.id",
            content = "'修改运费模板：' + #request.id")
    public void update(@RequestBody @Validated ScmFreightTemplateUpdateRequestVo request) {
        log.info("修改运费模板，request={}", JSONUtil.toJsonStr(request));
        freightTemplateBusiness.update(request);
    }

    @Operation(summary = "修改运费模板状态")
    @PostMapping("update_status")
    @PreAuthorize("hasAuthority('MANAGE_APP:SCM:CONFIG:FREIGHT_TEMPLATE:UPDATE_STATUS')")
    @WebOperationLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.SCM,
            moduleEntity = ModuleEntityEnum.SCM_FREIGHT_TEMPLATE,
            operateType = ActionTypeEnum.UPDATE,
            operateName = "修改运费模板状态",
            moduleEntityId = "#request.id",
            content = "'修改运费模板状态：' + #request.id",
            diff = false)
    public void updateStatus(@RequestBody @Validated ScmFreightTemplateUpdateStatusRequestVo request) {
        log.info("修改运费模板状态，request={}", JSONUtil.toJsonStr(request));
        freightTemplateBusiness.updateStatus(request);
    }

    @Operation(summary = "设置默认运费模板")
    @PostMapping("set_default")
    @PreAuthorize("hasAuthority('MANAGE_APP:SCM:CONFIG:FREIGHT_TEMPLATE:SET_DEFAULT')")
    @WebOperationLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.SCM,
            moduleEntity = ModuleEntityEnum.SCM_FREIGHT_TEMPLATE,
            operateType = ActionTypeEnum.UPDATE,
            operateName = "设置默认运费模板",
            moduleEntityId = "#request.id",
            content = "'设置默认运费模板：' + #request.id")
    public void setDefault(@RequestBody @Validated ScmFreightTemplateSetDefaultRequestVo request) {
        log.info("设置默认运费模板，request={}", JSONUtil.toJsonStr(request));
        freightTemplateBusiness.setDefault(request);
    }

    @Operation(summary = "查询运费模板详情")
    @PostMapping("detail")
    @PreAuthorize("hasAuthority('MANAGE_APP:SCM:CONFIG:FREIGHT_TEMPLATE:DETAIL')")
    @WebApiAccessLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.SCM,
            moduleEntity = ModuleEntityEnum.SCM_FREIGHT_TEMPLATE,
            operateType = ActionTypeEnum.QUERY,
            operateName = "查询运费模板详情")
    public ScmFreightTemplateDetailResponseVo getById(@RequestBody @Validated IdRequest request) {
        return freightTemplateBusiness.getById(request);
    }

    @Operation(summary = "查询运费模板列表")
    @PostMapping("list_simple")
    @PreAuthorize("hasAuthority('MANAGE_APP:SCM:CONFIG:FREIGHT_TEMPLATE:LIST_SIMPLE')")
    @WebApiAccessLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.SCM,
            moduleEntity = ModuleEntityEnum.SCM_FREIGHT_TEMPLATE,
            operateType = ActionTypeEnum.QUERY,
            operateName = "查询运费模板列表")
    public List<ScmFreightTemplateListResponseVo> listSimple(@RequestBody @Validated ScmFreightTemplateQueryListRequestVo request) {
        return freightTemplateBusiness.listSimple(request);
    }

    @Operation(summary = "分页查询运费模板")
    @PostMapping("page_expand")
    @PreAuthorize("hasAuthority('MANAGE_APP:SCM:CONFIG:FREIGHT_TEMPLATE:PAGE_EXPAND')")
    @WebApiAccessLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.SCM,
            moduleEntity = ModuleEntityEnum.SCM_FREIGHT_TEMPLATE,
            operateType = ActionTypeEnum.QUERY,
            operateName = "分页查询运费模板")
    public PageResponse<ScmFreightTemplateListResponseVo> pageExpand(@RequestBody @Validated ScmFreightTemplateQueryPageRequestVo request) {
        return freightTemplateBusiness.pageExpand(request);
    }
}
