package com.machine.app.admin.data.merchant.controller;

import cn.hutool.json.JSONUtil;
import com.machine.app.admin.data.merchant.business.IDataMerchantBusiness;
import com.machine.app.admin.data.merchant.controller.vo.request.*;
import com.machine.app.admin.data.merchant.controller.vo.response.DataMerchantDetailResponseVo;
import com.machine.app.admin.data.merchant.controller.vo.response.DataMerchantExpandListResponseVo;
import com.machine.app.admin.data.merchant.controller.vo.response.DataMerchantSimpleListResponseVo;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.response.IdResponse;
import com.machine.sdk.base.model.response.PageResponse;
import com.machine.sdk.base.envm.base.ModuleEntityEnum;
import com.machine.sdk.base.envm.base.ModuleEnum;
import com.machine.sdk.base.envm.base.audit.ActionTypeEnum;
import com.machine.sdk.base.envm.base.audit.OperateSourceEnum;
import com.machine.starter.web.accessLog.annotation.WebApiAccessLog;
import com.machine.starter.web.operateLog.annotation.WebOperationLog;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Slf4j
@Tag(name = "【DATA】商家模块")
@RestController
@RequestMapping("admin/data/merchant")
public class DataMerchantController {

    @Autowired
    private IDataMerchantBusiness merchantBusiness;

    @Operation(summary = "创建商家")
    @PostMapping("create")
    @PreAuthorize("hasAuthority('MANAGE_APP:DATA:ORG:MERCHANT:CREATE')")
    @WebOperationLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.DATA,
            moduleEntity = ModuleEntityEnum.DATA_MERCHANT,
            operateType = ActionTypeEnum.CREATE,
            operateName = "创建商家",
            moduleEntityId = "#request.code",
            content = "'创建商家：' + #request.name",
            diff = false,
            responseEnable = true)
    public IdResponse<String> create(@RequestBody @Validated DataMerchantCreateRequestVo request) {
        log.info("创建商家，request={}", JSONUtil.toJsonStr(request));
        return new IdResponse<>(merchantBusiness.create(request));
    }

    @Operation(summary = "修改商家")
    @PostMapping("update")
    @PreAuthorize("hasAuthority('MANAGE_APP:DATA:ORG:MERCHANT:UPDATE')")
    @WebOperationLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.DATA,
            moduleEntity = ModuleEntityEnum.DATA_MERCHANT,
            operateType = ActionTypeEnum.UPDATE,
            operateName = "修改商家",
            moduleEntityId = "#request.id",
            content = "'修改商家：' + #request.name")
    public void update(@RequestBody @Validated DataMerchantUpdateRequestVo request) {
        log.info("修改商家，request={}", JSONUtil.toJsonStr(request));
        merchantBusiness.update(request);
    }

    @Operation(summary = "修改平台状态")
    @PostMapping("update_status")
    @PreAuthorize("hasAuthority('MANAGE_APP:DATA:ORG:MERCHANT:UPDATE_STATUS')")
    @WebOperationLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.DATA,
            moduleEntity = ModuleEntityEnum.DATA_MERCHANT,
            operateType = ActionTypeEnum.UPDATE,
            operateName = "修改商家平台状态",
            moduleEntityId = "#request.id",
            content = "'修改商家平台状态：' + #request.id",
            diff = false)
    public void updateStatus(@RequestBody @Validated DataMerchantUpdateStatusRequestVo request) {
        log.info("修改商家平台状态，request={}", JSONUtil.toJsonStr(request));
        merchantBusiness.updateStatus(request);
    }

    @Operation(summary = "商家详情")
    @PostMapping("detail")
    @PreAuthorize("hasAuthority('MANAGE_APP:DATA:ORG:MERCHANT:DETAIL')")
    @WebApiAccessLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.DATA,
            moduleEntity = ModuleEntityEnum.DATA_MERCHANT,
            operateType = ActionTypeEnum.QUERY,
            operateName = "查询商家详情")
    public DataMerchantDetailResponseVo detail(@RequestBody @Validated IdRequest request) {
        return merchantBusiness.detail(request);
    }

    @Operation(summary = "分页查询(简单，应用于组件弹窗)")
    @PostMapping("page_simple")
    public PageResponse<DataMerchantSimpleListResponseVo> pageSimple(
            @RequestBody @Validated DataMerchantQueryPageRequestVo request) {
        return merchantBusiness.pageSimple(request);
    }

    @Operation(summary = "分页查询(扩充)")
    @PostMapping("page_expand")
    @PreAuthorize("hasAuthority('MANAGE_APP:DATA:ORG:MERCHANT:PAGE_EXPAND')")
    @WebApiAccessLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.DATA,
            moduleEntity = ModuleEntityEnum.DATA_MERCHANT,
            operateType = ActionTypeEnum.QUERY,
            operateName = "分页查询商家")
    public PageResponse<DataMerchantExpandListResponseVo> pageExpand(
            @RequestBody @Validated DataMerchantQueryPageRequestVo request) {
        return merchantBusiness.pageExpand(request);
    }

}
