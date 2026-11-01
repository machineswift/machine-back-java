package com.machine.app.iam.biam.webhook.controller;

import cn.hutool.json.JSONUtil;
import com.machine.app.iam.biam.webhook.business.IBIamWebhookEventCategoryBusiness;
import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookEventCategoryCreateRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookEventCategoryUpdateParentRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookEventCategoryUpdateRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.response.BIamWebhookEventCategoryDetailResponseVo;
import com.machine.app.iam.biam.webhook.controller.vo.response.BIamWebhookEventCategorySimpleTreeResponseVo;
import com.machine.sdk.base.envm.base.ModuleEntityEnum;
import com.machine.sdk.base.envm.base.ModuleEnum;
import com.machine.sdk.base.envm.base.audit.ActionTypeEnum;
import com.machine.sdk.base.envm.base.audit.OperateSourceEnum;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.response.IdResponse;
import com.machine.starter.web.accessLog.annotation.WebApiAccessLog;
import com.machine.starter.web.operateLog.annotation.WebOperationLog;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Tag(name = "【BIAM】Webhook事件分类")
@RestController
@RequestMapping("iam/biam/webhook/event_category")
public class BIamWebhookEventCategoryController {

    @Autowired
    private IBIamWebhookEventCategoryBusiness webhookEventCategoryBusiness;

    @Operation(summary = "新增Webhook事件分类")
    @PostMapping("create")
    @PreAuthorize("hasAuthority('MANAGE_APP:SYSTEM:WEBHOOK:EVENT_CATEGORY:CREATE')")
    @WebOperationLog(operateSource = OperateSourceEnum.IAM_APP,
            module = ModuleEnum.BIAM,
            moduleEntity = ModuleEntityEnum.BIAM_WEBHOOK_EVENT_CATEGORY,
            operateType = ActionTypeEnum.CREATE,
            operateName = "新增Webhook事件分类",
            moduleEntityId = "#request.name",
            content = "'新增Webhook事件分类：' + #request.name",
            diff = false,
            responseEnable = true)
    public IdResponse<String> create(@RequestBody @Validated BIamWebhookEventCategoryCreateRequestVo request) {
        log.info("新增Webhook事件分类，request={}", JSONUtil.toJsonStr(request));
        return new IdResponse<>(webhookEventCategoryBusiness.create(request));
    }

    @Operation(summary = "删除Webhook事件分类")
    @PostMapping("delete")
    @PreAuthorize("hasAuthority('MANAGE_APP:SYSTEM:WEBHOOK:EVENT_CATEGORY:DELETE')")
    @WebOperationLog(operateSource = OperateSourceEnum.IAM_APP,
            module = ModuleEnum.BIAM,
            moduleEntity = ModuleEntityEnum.BIAM_WEBHOOK_EVENT_CATEGORY,
            operateType = ActionTypeEnum.DELETE,
            operateName = "删除Webhook事件分类",
            moduleEntityId = "#request.id",
            content = "'删除Webhook事件分类：' + #request.id")
    public void delete(@RequestBody @Validated IdRequest request) {
        log.info("删除Webhook事件分类，request={}", JSONUtil.toJsonStr(request));
        webhookEventCategoryBusiness.delete(request);
    }

    @Operation(summary = "修改Webhook事件分类")
    @PostMapping("update")
    @PreAuthorize("hasAuthority('MANAGE_APP:SYSTEM:WEBHOOK:EVENT_CATEGORY:UPDATE')")
    @WebOperationLog(operateSource = OperateSourceEnum.IAM_APP,
            module = ModuleEnum.BIAM,
            moduleEntity = ModuleEntityEnum.BIAM_WEBHOOK_EVENT_CATEGORY,
            operateType = ActionTypeEnum.UPDATE,
            operateName = "修改Webhook事件分类",
            moduleEntityId = "#request.id",
            content = "'修改Webhook事件分类：' + #request.name")
    public void update(@RequestBody @Validated BIamWebhookEventCategoryUpdateRequestVo request) {
        log.info("修改Webhook事件分类，request={}", JSONUtil.toJsonStr(request));
        webhookEventCategoryBusiness.update(request);
    }

    @Operation(summary = "修改Webhook事件分类父节点")
    @PostMapping("update_parent")
    @PreAuthorize("hasAuthority('MANAGE_APP:SYSTEM:WEBHOOK:EVENT_CATEGORY:UPDATE_PARENT')")
    @WebOperationLog(operateSource = OperateSourceEnum.IAM_APP,
            module = ModuleEnum.BIAM,
            moduleEntity = ModuleEntityEnum.BIAM_WEBHOOK_EVENT_CATEGORY,
            operateType = ActionTypeEnum.UPDATE,
            operateName = "修改Webhook事件分类父节点",
            moduleEntityId = "#request.id",
            content = "'修改Webhook事件分类父节点：' + #request.id")
    public void updateParent(@RequestBody @Validated BIamWebhookEventCategoryUpdateParentRequestVo request) {
        log.info("修改Webhook事件分类父节点，request={}", JSONUtil.toJsonStr(request));
        webhookEventCategoryBusiness.updateParent(request);
    }

    @Operation(summary = "Webhook事件分类详情")
    @PostMapping("detail")
    @PreAuthorize("hasAuthority('MANAGE_APP:SYSTEM:WEBHOOK:EVENT_CATEGORY:DETAIL')")
    @WebApiAccessLog(operateSource = OperateSourceEnum.IAM_APP,
            module = ModuleEnum.BIAM,
            moduleEntity = ModuleEntityEnum.BIAM_WEBHOOK_EVENT_CATEGORY,
            operateType = ActionTypeEnum.QUERY,
            operateName = "查询Webhook事件分类详情")
    public BIamWebhookEventCategoryDetailResponseVo detail(@RequestBody @Validated IdRequest request) {
        return webhookEventCategoryBusiness.detail(request);
    }

    @Operation(summary = "Webhook事件分类树(选择器)")
    @GetMapping("tree_simple")
    @PreAuthorize("hasAuthority('MANAGE_APP:SYSTEM:WEBHOOK:EVENT_CATEGORY:TREE_SIMPLE')")
    public BIamWebhookEventCategorySimpleTreeResponseVo treeAllSimple() {
        return webhookEventCategoryBusiness.treeAllSimple();
    }
}
