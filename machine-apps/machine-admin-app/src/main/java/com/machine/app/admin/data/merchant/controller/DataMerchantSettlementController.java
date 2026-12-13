package com.machine.app.admin.data.merchant.controller;

import cn.hutool.json.JSONUtil;
import com.machine.app.admin.data.merchant.business.IDataMerchantSettlementBusiness;
import com.machine.app.admin.data.merchant.controller.vo.request.DataMerchantSettlementCreateRequestVo;
import com.machine.app.admin.data.merchant.controller.vo.request.DataMerchantSettlementSetDefaultRequestVo;
import com.machine.app.admin.data.merchant.controller.vo.request.DataMerchantSettlementUpdateRequestVo;
import com.machine.app.admin.data.merchant.controller.vo.request.DataMerchantSettlementUpdateStatusRequestVo;
import com.machine.app.admin.data.merchant.controller.vo.response.DataMerchantSettlementDetailResponseVo;
import com.machine.app.admin.data.merchant.controller.vo.response.DataMerchantSettlementListResponseVo;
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
@Tag(name = "【DATA】商家结算账户模块")
@RestController
@RequestMapping("admin/data/merchant_settlement")
public class DataMerchantSettlementController {

    @Autowired
    private IDataMerchantSettlementBusiness settlementBusiness;

    @Operation(summary = "创建结算账户")
    @PostMapping("create")
    @PreAuthorize("hasAuthority('MANAGE_APP:DATA:ORG:MERCHANT_SETTLEMENT:CREATE')")
    @WebOperationLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.DATA,
            moduleEntity = ModuleEntityEnum.DATA_MERCHANT_SETTLEMENT,
            operateType = ActionTypeEnum.CREATE,
            operateName = "新增商家结算账户",
            moduleEntityId = "#request.merchantId",
            content = "'新增商家结算账户：' + #request.accountName",
            diff = false,
            responseEnable = true)
    public IdResponse<String> create(@RequestBody @Validated DataMerchantSettlementCreateRequestVo request) {
        log.info("新增商家结算账户，request={}", JSONUtil.toJsonStr(request));
        return new IdResponse<>(settlementBusiness.create(request));
    }

    @Operation(summary = "删除结算账户")
    @PostMapping("delete")
    @PreAuthorize("hasAuthority('MANAGE_APP:DATA:ORG:MERCHANT_SETTLEMENT:DELETE')")
    @WebOperationLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.DATA,
            moduleEntity = ModuleEntityEnum.DATA_MERCHANT_SETTLEMENT,
            operateType = ActionTypeEnum.DELETE,
            operateName = "删除商家结算账户",
            moduleEntityId = "#request.id",
            content = "'删除商家结算账户：' + #request.id",
            diff = false)
    public void delete(@RequestBody @Validated IdRequest request) {
        log.info("删除商家结算账户，request={}", JSONUtil.toJsonStr(request));
        settlementBusiness.delete(request);
    }

    @Operation(summary = "修改结算账户")
    @PostMapping("update")
    @PreAuthorize("hasAuthority('MANAGE_APP:DATA:ORG:MERCHANT_SETTLEMENT:UPDATE')")
    @WebOperationLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.DATA,
            moduleEntity = ModuleEntityEnum.DATA_MERCHANT_SETTLEMENT,
            operateType = ActionTypeEnum.UPDATE,
            operateName = "修改商家结算账户",
            moduleEntityId = "#request.id",
            content = "'修改商家结算账户：' + #request.accountName")
    public void update(@RequestBody @Validated DataMerchantSettlementUpdateRequestVo request) {
        log.info("修改商家结算账户，request={}", JSONUtil.toJsonStr(request));
        settlementBusiness.update(request);
    }

    @Operation(summary = "修改结算账户状态")
    @PostMapping("update_status")
    @PreAuthorize("hasAuthority('MANAGE_APP:DATA:ORG:MERCHANT_SETTLEMENT:UPDATE_STATUS')")
    @WebOperationLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.DATA,
            moduleEntity = ModuleEntityEnum.DATA_MERCHANT_SETTLEMENT,
            operateType = ActionTypeEnum.UPDATE,
            operateName = "修改商家结算账户状态",
            moduleEntityId = "#request.id",
            content = "'修改商家结算账户状态：' + #request.id",
            diff = false)
    public void updateStatus(@RequestBody @Validated DataMerchantSettlementUpdateStatusRequestVo request) {
        log.info("修改商家结算账户状态，request={}", JSONUtil.toJsonStr(request));
        settlementBusiness.updateStatus(request);
    }

    @Operation(summary = "设置默认结算账户")
    @PostMapping("set_default")
    @PreAuthorize("hasAuthority('MANAGE_APP:DATA:ORG:MERCHANT_SETTLEMENT:SET_DEFAULT')")
    @WebOperationLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.DATA,
            moduleEntity = ModuleEntityEnum.DATA_MERCHANT_SETTLEMENT,
            operateType = ActionTypeEnum.UPDATE,
            operateName = "设置默认商家结算账户",
            moduleEntityId = "#request.id",
            content = "'设置默认商家结算账户：' + #request.id",
            diff = false)
    public void setDefault(@RequestBody @Validated DataMerchantSettlementSetDefaultRequestVo request) {
        log.info("设置默认商家结算账户，request={}", JSONUtil.toJsonStr(request));
        settlementBusiness.setDefault(request);
    }

    @Operation(summary = "查询结算账户详情")
    @PostMapping("detail")
    @PreAuthorize("hasAuthority('MANAGE_APP:DATA:ORG:MERCHANT_SETTLEMENT:DETAIL')")
    @WebApiAccessLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.DATA,
            moduleEntity = ModuleEntityEnum.DATA_MERCHANT_SETTLEMENT,
            operateType = ActionTypeEnum.QUERY,
            operateName = "查询商家结算账户详情")
    public DataMerchantSettlementDetailResponseVo detail(@RequestBody @Validated IdRequest request) {
        return settlementBusiness.detail(request);
    }

    @Operation(summary = "查询商家结算账户列表")
    @PostMapping("list_by_merchant_id")
    @PreAuthorize("hasAuthority('MANAGE_APP:DATA:ORG:MERCHANT_SETTLEMENT:LIST')")
    @WebApiAccessLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.DATA,
            moduleEntity = ModuleEntityEnum.DATA_MERCHANT_SETTLEMENT,
            operateType = ActionTypeEnum.QUERY,
            operateName = "查询商家结算账户列表")
    public List<DataMerchantSettlementListResponseVo> listByMerchantId(@RequestBody @Validated IdRequest request) {
        return settlementBusiness.listByMerchantId(request);
    }

}
