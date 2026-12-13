package com.machine.app.admin.scm.brand.controller;

import cn.hutool.json.JSONUtil;
import com.machine.app.admin.data.brand.controller.vo.response.DataBrandSimpleListResponseVo;
import com.machine.app.admin.scm.brand.business.IScmBrandConfigBusiness;
import com.machine.app.admin.scm.brand.controller.vo.request.ScmBrandConfigCreateRequestVo;
import com.machine.app.admin.scm.brand.controller.vo.request.ScmBrandConfigQueryPageRequestVo;
import com.machine.app.admin.scm.brand.controller.vo.request.ScmBrandConfigSelectableBrandQueryRequestVo;
import com.machine.app.admin.scm.brand.controller.vo.request.ScmBrandConfigUpdateBackCategoryRequestVo;
import com.machine.app.admin.scm.brand.controller.vo.request.ScmBrandConfigUpdateRequestVo;
import com.machine.app.admin.scm.brand.controller.vo.request.ScmBrandConfigUpdateStatusRequestVo;
import com.machine.app.admin.scm.brand.controller.vo.response.ScmBrandConfigDetailResponseVo;
import com.machine.app.admin.scm.brand.controller.vo.response.ScmBrandConfigListResponseVo;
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
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Tag(name = "【SCM】品牌配置管理")
@RestController
@RequestMapping("admin/scm/brand_config")
public class ScmBrandConfigController {

    @Autowired(required = false)
    private IScmBrandConfigBusiness brandConfigBusiness;

    @Operation(summary = "创建品牌配置")
    @PostMapping("create")
    @PreAuthorize("hasAuthority('MANAGE_APP:SCM:BRAND_CONFIG:CREATE')")
    @WebOperationLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.SCM,
            moduleEntity = ModuleEntityEnum.SCM_BRAND_CONFIG,
            operateType = ActionTypeEnum.CREATE,
            operateName = "创建品牌配置",
            moduleEntityId = "#request.brandId",
            content = "'创建品牌配置：' + #request.brandId",
            diff = false,
            responseEnable = true)
    public IdResponse<String> create(@RequestBody @Validated ScmBrandConfigCreateRequestVo request) {
        log.info("创建品牌配置，request={}", JSONUtil.toJsonStr(request));
        return new IdResponse<>(brandConfigBusiness.create(request));
    }

    @Operation(summary = "删除品牌配置")
    @PostMapping("delete")
    @PreAuthorize("hasAuthority('MANAGE_APP:SCM:BRAND_CONFIG:DELETE')")
    @WebOperationLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.SCM,
            moduleEntity = ModuleEntityEnum.SCM_BRAND_CONFIG,
            operateType = ActionTypeEnum.DELETE,
            operateName = "删除品牌配置",
            moduleEntityId = "#request.id",
            content = "'删除品牌配置：' + #request.id")
    public void deleteById(@RequestBody @Validated IdRequest request) {
        log.info("删除品牌配置，id={}", request.getId());
        brandConfigBusiness.deleteById(request);
    }

    @Operation(summary = "修改品牌配置")
    @PostMapping("update")
    @PreAuthorize("hasAuthority('MANAGE_APP:SCM:BRAND_CONFIG:UPDATE')")
    @WebOperationLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.SCM,
            moduleEntity = ModuleEntityEnum.SCM_BRAND_CONFIG,
            operateType = ActionTypeEnum.UPDATE,
            operateName = "修改品牌配置",
            moduleEntityId = "#request.id",
            content = "'修改品牌配置：' + #request.id")
    public void update(@RequestBody @Validated ScmBrandConfigUpdateRequestVo request) {
        log.info("修改品牌配置，request={}", JSONUtil.toJsonStr(request));
        brandConfigBusiness.update(request);
    }

    @Operation(summary = "修改品牌配置状态")
    @PostMapping("update_status")
    @PreAuthorize("hasAuthority('MANAGE_APP:SCM:BRAND_CONFIG:UPDATE_STATUS')")
    @WebOperationLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.SCM,
            moduleEntity = ModuleEntityEnum.SCM_BRAND_CONFIG,
            operateType = ActionTypeEnum.UPDATE,
            operateName = "修改品牌配置状态",
            moduleEntityId = "#request.id",
            content = "'修改品牌配置状态：' + #request.id",
            diff = false)
    public void updateStatus(@RequestBody @Validated ScmBrandConfigUpdateStatusRequestVo request) {
        log.info("修改品牌配置状态，request={}", JSONUtil.toJsonStr(request));
        brandConfigBusiness.updateStatus(request);
    }

    @Operation(summary = "修改品牌配置关联后台分类")
    @PostMapping("update_back_category")
    @PreAuthorize("hasAuthority('MANAGE_APP:SCM:BRAND_CONFIG:UPDATE_BACK_CATEGORY')")
    @WebOperationLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.SCM,
            moduleEntity = ModuleEntityEnum.SCM_BRAND_CONFIG,
            operateType = ActionTypeEnum.UPDATE,
            operateName = "修改品牌配置关联后台分类",
            moduleEntityId = "#request.brandId",
            content = "'修改品牌配置关联后台分类：' + #request.brandId")
    public void updateBackCategory(@RequestBody @Validated ScmBrandConfigUpdateBackCategoryRequestVo request) {
        log.info("修改品牌配置关联后台分类，request={}", JSONUtil.toJsonStr(request));
        brandConfigBusiness.updateBackCategory(request);
    }

    @Operation(summary = "查询品牌配置详情")
    @PostMapping("detail")
    @PreAuthorize("hasAuthority('MANAGE_APP:SCM:BRAND_CONFIG:DETAIL')")
    @WebApiAccessLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.SCM,
            moduleEntity = ModuleEntityEnum.SCM_BRAND_CONFIG,
            operateType = ActionTypeEnum.QUERY,
            operateName = "查询品牌配置详情")
    public ScmBrandConfigDetailResponseVo getById(@RequestBody @Valid IdRequest request) {
        return brandConfigBusiness.getById(request);
    }

    @Operation(summary = "分页查询可选品牌（按业务域配置状态过滤）")
    @PostMapping("page_selectable")
    @PreAuthorize("hasAuthority('MANAGE_APP:SCM:BRAND_CONFIG:PAGE_SELECTABLE')")
    @WebApiAccessLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.SCM,
            moduleEntity = ModuleEntityEnum.SCM_BRAND_CONFIG,
            operateType = ActionTypeEnum.QUERY,
            operateName = "分页查询可选品牌")
    public PageResponse<DataBrandSimpleListResponseVo> pageSelectable(@RequestBody @Validated ScmBrandConfigSelectableBrandQueryRequestVo request) {
        return brandConfigBusiness.pageSelectable(request);
    }

    @Operation(summary = "分页查询品牌配置（应用于管理菜单）")
    @PostMapping("page_expand")
    @PreAuthorize("hasAuthority('MANAGE_APP:SCM:BRAND_CONFIG:PAGE_EXPAND')")
    @WebApiAccessLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.SCM,
            moduleEntity = ModuleEntityEnum.SCM_BRAND_CONFIG,
            operateType = ActionTypeEnum.QUERY,
            operateName = "分页查询品牌配置（管理菜单）")
    public PageResponse<ScmBrandConfigListResponseVo> pageExpand(@RequestBody @Validated ScmBrandConfigQueryPageRequestVo request) {
        return brandConfigBusiness.pageExpand(request);
    }

}
