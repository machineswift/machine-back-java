package com.machine.app.iam.biam.webhook.controller;

import com.machine.app.iam.biam.webhook.business.IBIamWebhookDeliveryTaskBusiness;
import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookDeliveryTaskBatchRetryRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookDeliveryTaskPageQueryRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.response.BIamWebhookDeliveryTaskDetailResponseVo;
import com.machine.app.iam.biam.webhook.controller.vo.response.BIamWebhookDeliveryTaskListResponseVo;
import com.machine.sdk.base.envm.base.ModuleEntityEnum;
import com.machine.sdk.base.envm.base.ModuleEnum;
import com.machine.sdk.base.envm.base.audit.ActionTypeEnum;
import com.machine.sdk.base.envm.base.audit.OperateSourceEnum;
import com.machine.sdk.base.model.request.IdRequest;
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
@Tag(name = "【BIAM】Webhook投递任务")
@RestController
@RequestMapping("iam/biam/webhook/delivery_task")
public class BIamWebhookDeliveryTaskController {

    @Autowired
    private IBIamWebhookDeliveryTaskBusiness webhookDeliveryTaskBusiness;

    @Operation(summary = "Webhook投递任务重新投递",
            description = "失败/过期/暂停任务重置为待投递；待投递任务立即发出一次投递")
    @PostMapping("retry")
    @PreAuthorize("hasAuthority('MANAGE_APP:SYSTEM:WEBHOOK:DELIVERY_TASK:RETRY')")
    @WebOperationLog(operateSource = OperateSourceEnum.IAM_APP,
            module = ModuleEnum.BIAM,
            moduleEntity = ModuleEntityEnum.BIAM_WEBHOOK_DELIVERY_TASK,
            operateType = ActionTypeEnum.UPDATE,
            operateName = "Webhook投递任务重新投递",
            moduleEntityId = "#request.id",
            content = "'Webhook投递任务重新投递：' + #request.id",
            diff = false)
    public void retry(@RequestBody @Validated IdRequest request) {
        log.info("Webhook投递任务重新投递，request={}", request);
        webhookDeliveryTaskBusiness.retry(request);
    }

    @Operation(summary = "Webhook投递任务批量重新投递",
            description = "逐条处理，非可投递状态的任务跳过，返回成功提交条数")
    @PostMapping("batch_retry")
    @PreAuthorize("hasAuthority('MANAGE_APP:SYSTEM:WEBHOOK:DELIVERY_TASK:BATCH_RETRY')")
    @WebOperationLog(operateSource = OperateSourceEnum.IAM_APP,
            module = ModuleEnum.BIAM,
            moduleEntity = ModuleEntityEnum.BIAM_WEBHOOK_DELIVERY_TASK,
            operateType = ActionTypeEnum.UPDATE,
            operateName = "Webhook投递任务批量重新投递",
            moduleEntityId = "#request.idList[0]",
            content = "'Webhook投递任务批量重新投递：' + #request.idList.size() + ' 条'",
            diff = false)
    public int batchRetry(@RequestBody @Validated BIamWebhookDeliveryTaskBatchRetryRequestVo request) {
        log.info("Webhook投递任务批量重新投递，size={}", request.getIdList().size());
        return webhookDeliveryTaskBusiness.batchRetry(request);
    }

    @Operation(summary = "Webhook投递任务取消",
            description = "仅待投递任务可取消")
    @PostMapping("cancel")
    @PreAuthorize("hasAuthority('MANAGE_APP:SYSTEM:WEBHOOK:DELIVERY_TASK:CANCEL')")
    @WebOperationLog(operateSource = OperateSourceEnum.IAM_APP,
            module = ModuleEnum.BIAM,
            moduleEntity = ModuleEntityEnum.BIAM_WEBHOOK_DELIVERY_TASK,
            operateType = ActionTypeEnum.UPDATE,
            operateName = "Webhook投递任务取消",
            moduleEntityId = "#request.id",
            content = "'Webhook投递任务取消：' + #request.id",
            diff = false)
    public void cancel(@RequestBody @Validated IdRequest request) {
        log.info("Webhook投递任务取消，request={}", request);
        webhookDeliveryTaskBusiness.cancel(request);
    }

    @Operation(summary = "Webhook投递任务详情")
    @PostMapping("detail")
    @PreAuthorize("hasAuthority('MANAGE_APP:SYSTEM:WEBHOOK:DELIVERY_TASK:DETAIL')")
    @WebApiAccessLog(operateSource = OperateSourceEnum.IAM_APP,
            module = ModuleEnum.BIAM,
            moduleEntity = ModuleEntityEnum.BIAM_WEBHOOK_DELIVERY_TASK,
            operateType = ActionTypeEnum.QUERY,
            operateName = "查询Webhook投递任务详情")
    public BIamWebhookDeliveryTaskDetailResponseVo detail(@RequestBody @Validated IdRequest request) {
        return webhookDeliveryTaskBusiness.detail(request);
    }

    @Operation(summary = "分页查询Webhook投递任务(应用于管理菜单)")
    @PostMapping("page_expand")
    @PreAuthorize("hasAuthority('MANAGE_APP:SYSTEM:WEBHOOK:DELIVERY_TASK:PAGE_EXPAND')")
    @WebApiAccessLog(operateSource = OperateSourceEnum.IAM_APP,
            module = ModuleEnum.BIAM,
            moduleEntity = ModuleEntityEnum.BIAM_WEBHOOK_DELIVERY_TASK,
            operateType = ActionTypeEnum.QUERY,
            operateName = "分页查询Webhook投递任务")
    public PageResponse<BIamWebhookDeliveryTaskListResponseVo> pageExpand(
            @RequestBody BIamWebhookDeliveryTaskPageQueryRequestVo query) {
        return webhookDeliveryTaskBusiness.pageExpand(query);
    }
}
