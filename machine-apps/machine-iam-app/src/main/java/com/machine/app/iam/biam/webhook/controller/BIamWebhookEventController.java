package com.machine.app.iam.biam.webhook.controller;

import cn.hutool.json.JSONUtil;
import com.machine.app.iam.biam.webhook.business.IBIamWebhookEventBusiness;
import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookEventCreateRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookEventPageQueryRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookEventUpdateRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookEventUpdateStatusRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.response.BIamWebhookEventDetailResponseVo;
import com.machine.app.iam.biam.webhook.controller.vo.response.BIamWebhookEventListResponseVo;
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
@Tag(name = "【BIAM】Webhook事件")
@RestController
@RequestMapping("iam/biam/webhook/event")
public class BIamWebhookEventController {

    @Autowired
    private IBIamWebhookEventBusiness webhookEventBusiness;

    @Operation(summary = "新增Webhook事件")
    @PostMapping("create")
    @PreAuthorize("hasAuthority('MANAGE_APP:SYSTEM:WEBHOOK:EVENT:CREATE')")
    @WebOperationLog(operateSource = OperateSourceEnum.IAM_APP,
            module = ModuleEnum.BIAM,
            moduleEntity = ModuleEntityEnum.BIAM_WEBHOOK_EVENT,
            operateType = ActionTypeEnum.CREATE,
            operateName = "新增Webhook事件",
            moduleEntityId = "#request.name",
            content = "'新增Webhook事件：' + #request.name",
            diff = false,
            responseEnable = true)
    public IdResponse<String> create(@RequestBody @Validated BIamWebhookEventCreateRequestVo request) {
        log.info("新增Webhook事件，request={}", JSONUtil.toJsonStr(request));
        return new IdResponse<>(webhookEventBusiness.create(request));
    }

    @Operation(summary = "删除Webhook事件")
    @PostMapping("delete")
    @PreAuthorize("hasAuthority('MANAGE_APP:SYSTEM:WEBHOOK:EVENT:DELETE')")
    @WebOperationLog(operateSource = OperateSourceEnum.IAM_APP,
            module = ModuleEnum.BIAM,
            moduleEntity = ModuleEntityEnum.BIAM_WEBHOOK_EVENT,
            operateType = ActionTypeEnum.DELETE,
            operateName = "删除Webhook事件",
            moduleEntityId = "#request.id",
            content = "'删除Webhook事件：' + #request.id")
    public void delete(@RequestBody @Validated IdRequest request) {
        log.info("删除Webhook事件，request={}", JSONUtil.toJsonStr(request));
        webhookEventBusiness.delete(request);
    }

    @Operation(summary = "修改Webhook事件")
    @PostMapping("update")
    @PreAuthorize("hasAuthority('MANAGE_APP:SYSTEM:WEBHOOK:EVENT:UPDATE')")
    @WebOperationLog(operateSource = OperateSourceEnum.IAM_APP,
            module = ModuleEnum.BIAM,
            moduleEntity = ModuleEntityEnum.BIAM_WEBHOOK_EVENT,
            operateType = ActionTypeEnum.UPDATE,
            operateName = "修改Webhook事件",
            moduleEntityId = "#request.id",
            content = "'修改Webhook事件：' + #request.name")
    public void update(@RequestBody @Validated BIamWebhookEventUpdateRequestVo request) {
        log.info("修改Webhook事件，request={}", JSONUtil.toJsonStr(request));
        webhookEventBusiness.update(request);
    }

    @Operation(summary = "修改Webhook事件状态")
    @PostMapping("update_status")
    @PreAuthorize("hasAuthority('MANAGE_APP:SYSTEM:WEBHOOK:EVENT:UPDATE_STATUS')")
    @WebOperationLog(operateSource = OperateSourceEnum.IAM_APP,
            module = ModuleEnum.BIAM,
            moduleEntity = ModuleEntityEnum.BIAM_WEBHOOK_EVENT,
            operateType = ActionTypeEnum.UPDATE,
            operateName = "修改Webhook事件状态",
            moduleEntityId = "#request.id",
            content = "'修改Webhook事件状态：' + #request.id",
            diff = false)
    public void updateStatus(@RequestBody @Validated BIamWebhookEventUpdateStatusRequestVo request) {
        log.info("修改Webhook事件状态，request={}", JSONUtil.toJsonStr(request));
        webhookEventBusiness.updateStatus(request);
    }

    @Operation(summary = "Webhook事件详情")
    @PostMapping("detail")
    @PreAuthorize("hasAuthority('MANAGE_APP:SYSTEM:WEBHOOK:EVENT:DETAIL')")
    @WebApiAccessLog(operateSource = OperateSourceEnum.IAM_APP,
            module = ModuleEnum.BIAM,
            moduleEntity = ModuleEntityEnum.BIAM_WEBHOOK_EVENT,
            operateType = ActionTypeEnum.QUERY,
            operateName = "查询Webhook事件详情")
    public BIamWebhookEventDetailResponseVo detail(@RequestBody @Validated IdRequest request) {
        return webhookEventBusiness.detail(request);
    }

    @Operation(summary = "分页查询Webhook事件(应用于管理菜单)")
    @PostMapping("page_expand")
    @PreAuthorize("hasAuthority('MANAGE_APP:SYSTEM:WEBHOOK:EVENT:PAGE_EXPAND')")
    @WebApiAccessLog(operateSource = OperateSourceEnum.IAM_APP,
            module = ModuleEnum.BIAM,
            moduleEntity = ModuleEntityEnum.BIAM_WEBHOOK_EVENT,
            operateType = ActionTypeEnum.QUERY,
            operateName = "分页查询Webhook事件")
    public PageResponse<BIamWebhookEventListResponseVo> pageExpand(
            @RequestBody BIamWebhookEventPageQueryRequestVo query) {
        return webhookEventBusiness.pageExpand(query);
    }
}
