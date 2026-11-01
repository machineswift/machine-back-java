package com.machine.app.iam.biam.webhook.controller;

import cn.hutool.json.JSONUtil;
import com.machine.app.iam.biam.webhook.business.IBIamWebhookEndpointBusiness;
import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookEndpointCreateRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookEndpointPageQueryRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookEndpointUpdatePauseRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookEndpointUpdateRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookEndpointUpdateStatusRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookEndpointUpdateSubscriptionRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.response.BIamWebhookEndpointDetailResponseVo;
import com.machine.app.iam.biam.webhook.controller.vo.response.BIamWebhookEndpointListResponseVo;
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
@Tag(name = "【BIAM】Webhook接收端")
@RestController
@RequestMapping("iam/biam/webhook/endpoint")
public class BIamWebhookEndpointController {

    @Autowired
    private IBIamWebhookEndpointBusiness webhookEndpointBusiness;

    @Operation(summary = "新增Webhook接收端")
    @PostMapping("create")
    @PreAuthorize("hasAuthority('MANAGE_APP:SYSTEM:WEBHOOK:ENDPOINT:CREATE')")
    @WebOperationLog(operateSource = OperateSourceEnum.IAM_APP,
            module = ModuleEnum.BIAM,
            moduleEntity = ModuleEntityEnum.BIAM_WEBHOOK_ENDPOINT,
            operateType = ActionTypeEnum.CREATE,
            operateName = "新增Webhook接收端",
            moduleEntityId = "#request.name",
            content = "'新增Webhook接收端：' + #request.name",
            diff = false,
            responseEnable = true,
            sanitizeKeys = {"endpointSecret"})
    public IdResponse<String> create(@RequestBody @Validated BIamWebhookEndpointCreateRequestVo request) {
        log.info("新增Webhook接收端，request={}", request);
        return new IdResponse<>(webhookEndpointBusiness.create(request));
    }

    @Operation(summary = "删除Webhook接收端")
    @PostMapping("delete")
    @PreAuthorize("hasAuthority('MANAGE_APP:SYSTEM:WEBHOOK:ENDPOINT:DELETE')")
    @WebOperationLog(operateSource = OperateSourceEnum.IAM_APP,
            module = ModuleEnum.BIAM,
            moduleEntity = ModuleEntityEnum.BIAM_WEBHOOK_ENDPOINT,
            operateType = ActionTypeEnum.DELETE,
            operateName = "删除Webhook接收端",
            moduleEntityId = "#request.id",
            content = "'删除Webhook接收端：' + #request.id")
    public void delete(@RequestBody @Validated IdRequest request) {
        log.info("删除Webhook接收端，request={}", JSONUtil.toJsonStr(request));
        webhookEndpointBusiness.delete(request);
    }

    @Operation(summary = "修改Webhook接收端")
    @PostMapping("update")
    @PreAuthorize("hasAuthority('MANAGE_APP:SYSTEM:WEBHOOK:ENDPOINT:UPDATE')")
    @WebOperationLog(operateSource = OperateSourceEnum.IAM_APP,
            module = ModuleEnum.BIAM,
            moduleEntity = ModuleEntityEnum.BIAM_WEBHOOK_ENDPOINT,
            operateType = ActionTypeEnum.UPDATE,
            operateName = "修改Webhook接收端",
            moduleEntityId = "#request.id",
            content = "'修改Webhook接收端：' + #request.name",
            sanitizeKeys = {"endpointSecret"})
    public void update(@RequestBody @Validated BIamWebhookEndpointUpdateRequestVo request) {
        log.info("修改Webhook接收端，request={}", request);
        webhookEndpointBusiness.update(request);
    }

    @Operation(summary = "修改Webhook接收端状态")
    @PostMapping("update_status")
    @PreAuthorize("hasAuthority('MANAGE_APP:SYSTEM:WEBHOOK:ENDPOINT:UPDATE_STATUS')")
    @WebOperationLog(operateSource = OperateSourceEnum.IAM_APP,
            module = ModuleEnum.BIAM,
            moduleEntity = ModuleEntityEnum.BIAM_WEBHOOK_ENDPOINT,
            operateType = ActionTypeEnum.UPDATE,
            operateName = "修改Webhook接收端状态",
            moduleEntityId = "#request.id",
            content = "'修改Webhook接收端状态：' + #request.id",
            diff = false)
    public void updateStatus(@RequestBody @Validated BIamWebhookEndpointUpdateStatusRequestVo request) {
        log.info("修改Webhook接收端状态，request={}", JSONUtil.toJsonStr(request));
        webhookEndpointBusiness.updateStatus(request);
    }

    @Operation(summary = "暂停/恢复Webhook接收端投递")
    @PostMapping("update_pause")
    @PreAuthorize("hasAuthority('MANAGE_APP:SYSTEM:WEBHOOK:ENDPOINT:UPDATE_PAUSE')")
    @WebOperationLog(operateSource = OperateSourceEnum.IAM_APP,
            module = ModuleEnum.BIAM,
            moduleEntity = ModuleEntityEnum.BIAM_WEBHOOK_ENDPOINT,
            operateType = ActionTypeEnum.UPDATE,
            operateName = "暂停/恢复Webhook接收端投递",
            moduleEntityId = "#request.id",
            content = "'暂停/恢复Webhook接收端投递：' + #request.id",
            diff = false)
    public void updatePause(@RequestBody @Validated BIamWebhookEndpointUpdatePauseRequestVo request) {
        log.info("暂停/恢复Webhook接收端投递，request={}", JSONUtil.toJsonStr(request));
        webhookEndpointBusiness.updatePause(request);
    }

    @Operation(summary = "修改Webhook接收端订阅关系")
    @PostMapping("update_subscription")
    @PreAuthorize("hasAuthority('MANAGE_APP:SYSTEM:WEBHOOK:ENDPOINT:UPDATE_SUBSCRIPTION')")
    @WebOperationLog(operateSource = OperateSourceEnum.IAM_APP,
            module = ModuleEnum.BIAM,
            moduleEntity = ModuleEntityEnum.BIAM_WEBHOOK_ENDPOINT,
            operateType = ActionTypeEnum.UPDATE,
            operateName = "修改Webhook接收端订阅关系",
            moduleEntityId = "#request.id",
            content = "'修改Webhook接收端订阅关系：' + #request.id")
    public void updateSubscription(@RequestBody @Validated BIamWebhookEndpointUpdateSubscriptionRequestVo request) {
        log.info("修改Webhook接收端订阅关系，request={}", JSONUtil.toJsonStr(request));
        webhookEndpointBusiness.updateSubscription(request);
    }

    @Operation(summary = "Webhook接收端详情")
    @PostMapping("detail")
    @PreAuthorize("hasAuthority('MANAGE_APP:SYSTEM:WEBHOOK:ENDPOINT:DETAIL')")
    @WebApiAccessLog(operateSource = OperateSourceEnum.IAM_APP,
            module = ModuleEnum.BIAM,
            moduleEntity = ModuleEntityEnum.BIAM_WEBHOOK_ENDPOINT,
            operateType = ActionTypeEnum.QUERY,
            operateName = "查询Webhook接收端详情")
    public BIamWebhookEndpointDetailResponseVo detail(@RequestBody @Validated IdRequest request) {
        return webhookEndpointBusiness.detail(request);
    }

    @Operation(summary = "分页查询Webhook接收端(应用于管理菜单)")
    @PostMapping("page_expand")
    @PreAuthorize("hasAuthority('MANAGE_APP:SYSTEM:WEBHOOK:ENDPOINT:PAGE_EXPAND')")
    @WebApiAccessLog(operateSource = OperateSourceEnum.IAM_APP,
            module = ModuleEnum.BIAM,
            moduleEntity = ModuleEntityEnum.BIAM_WEBHOOK_ENDPOINT,
            operateType = ActionTypeEnum.QUERY,
            operateName = "分页查询Webhook接收端")
    public PageResponse<BIamWebhookEndpointListResponseVo> pageExpand(
            @RequestBody BIamWebhookEndpointPageQueryRequestVo query) {
        return webhookEndpointBusiness.pageExpand(query);
    }
}
