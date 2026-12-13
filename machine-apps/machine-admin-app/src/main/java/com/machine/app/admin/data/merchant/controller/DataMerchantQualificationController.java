package com.machine.app.admin.data.merchant.controller;

import cn.hutool.json.JSONUtil;
import com.machine.app.admin.data.merchant.business.IDataMerchantQualificationBusiness;
import com.machine.app.admin.data.merchant.controller.vo.request.DataMerchantQualificationCreateRequestVo;
import com.machine.app.admin.data.merchant.controller.vo.request.DataMerchantQualificationUpdateRequestVo;
import com.machine.app.admin.data.merchant.controller.vo.request.DataMerchantQualificationUpdateStatusRequestVo;
import com.machine.app.admin.data.merchant.controller.vo.response.DataMerchantQualificationDetailResponseVo;
import com.machine.app.admin.data.merchant.controller.vo.response.DataMerchantQualificationListResponseVo;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.response.IdResponse;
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

import java.util.List;

@Slf4j
@Tag(name = "【DATA】商家资质模块")
@RestController
@RequestMapping("admin/data/merchant_qualification")
public class DataMerchantQualificationController {

    @Autowired
    private IDataMerchantQualificationBusiness qualificationBusiness;

    @Operation(summary = "创建资质")
    @PostMapping("create")
    @PreAuthorize("hasAuthority('MANAGE_APP:DATA:ORG:MERCHANT_QUALIFICATION:CREATE')")
    @WebOperationLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.DATA,
            moduleEntity = ModuleEntityEnum.DATA_MERCHANT_QUALIFICATION,
            operateType = ActionTypeEnum.CREATE,
            operateName = "新增商家资质",
            moduleEntityId = "#request.merchantId",
            content = "'新增商家资质：' + #request.name",
            diff = false,
            responseEnable = true)
    public IdResponse<String> create(@RequestBody @Validated DataMerchantQualificationCreateRequestVo request) {
        log.info("新增商家资质，request={}", JSONUtil.toJsonStr(request));
        return new IdResponse<>(qualificationBusiness.create(request));
    }

    @Operation(summary = "删除资质")
    @PostMapping("delete")
    @PreAuthorize("hasAuthority('MANAGE_APP:DATA:ORG:MERCHANT_QUALIFICATION:DELETE')")
    @WebOperationLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.DATA,
            moduleEntity = ModuleEntityEnum.DATA_MERCHANT_QUALIFICATION,
            operateType = ActionTypeEnum.DELETE,
            operateName = "删除商家资质",
            moduleEntityId = "#request.id",
            content = "'删除商家资质：' + #request.id",
            diff = false)
    public void delete(@RequestBody @Validated IdRequest request) {
        log.info("删除商家资质，request={}", JSONUtil.toJsonStr(request));
        qualificationBusiness.delete(request);
    }

    @Operation(summary = "修改资质")
    @PostMapping("update")
    @PreAuthorize("hasAuthority('MANAGE_APP:DATA:ORG:MERCHANT_QUALIFICATION:UPDATE')")
    @WebOperationLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.DATA,
            moduleEntity = ModuleEntityEnum.DATA_MERCHANT_QUALIFICATION,
            operateType = ActionTypeEnum.UPDATE,
            operateName = "修改商家资质",
            moduleEntityId = "#request.id",
            content = "'修改商家资质：' + #request.name")
    public void update(@RequestBody @Validated DataMerchantQualificationUpdateRequestVo request) {
        log.info("修改商家资质，request={}", JSONUtil.toJsonStr(request));
        qualificationBusiness.update(request);
    }

    @Operation(summary = "修改资质状态")
    @PostMapping("update_status")
    @PreAuthorize("hasAuthority('MANAGE_APP:DATA:ORG:MERCHANT_QUALIFICATION:UPDATE_STATUS')")
    @WebOperationLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.DATA,
            moduleEntity = ModuleEntityEnum.DATA_MERCHANT_QUALIFICATION,
            operateType = ActionTypeEnum.UPDATE,
            operateName = "修改商家资质状态",
            moduleEntityId = "#request.id",
            content = "'修改商家资质状态：' + #request.id",
            diff = false)
    public void updateStatus(@RequestBody @Validated DataMerchantQualificationUpdateStatusRequestVo request) {
        log.info("修改商家资质状态，request={}", JSONUtil.toJsonStr(request));
        qualificationBusiness.updateStatus(request);
    }

    @Operation(summary = "查询资质详情")
    @PostMapping("detail")
    @PreAuthorize("hasAuthority('MANAGE_APP:DATA:ORG:MERCHANT_QUALIFICATION:DETAIL')")
    @WebApiAccessLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.DATA,
            moduleEntity = ModuleEntityEnum.DATA_MERCHANT_QUALIFICATION,
            operateType = ActionTypeEnum.QUERY,
            operateName = "查询商家资质详情")
    public DataMerchantQualificationDetailResponseVo detail(@RequestBody @Validated IdRequest request) {
        return qualificationBusiness.detail(request);
    }

    @Operation(summary = "查询商家资质列表")
    @PostMapping("list_by_merchant_id")
    @PreAuthorize("hasAuthority('MANAGE_APP:DATA:ORG:MERCHANT_QUALIFICATION:LIST')")
    @WebApiAccessLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.DATA,
            moduleEntity = ModuleEntityEnum.DATA_MERCHANT_QUALIFICATION,
            operateType = ActionTypeEnum.QUERY,
            operateName = "查询商家资质列表")
    public List<DataMerchantQualificationListResponseVo> listByMerchantId(@RequestBody @Validated IdRequest request) {
        return qualificationBusiness.listByMerchantId(request);
    }

}
