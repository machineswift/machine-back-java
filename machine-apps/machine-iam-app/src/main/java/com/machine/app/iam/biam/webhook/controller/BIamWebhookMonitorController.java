package com.machine.app.iam.biam.webhook.controller;

import cn.hutool.json.JSONUtil;
import com.machine.app.iam.biam.webhook.business.IBIamWebhookCircuitBreakerBusiness;
import com.machine.app.iam.biam.webhook.business.IBIamWebhookMonitorOverviewBusiness;
import com.machine.app.iam.biam.webhook.business.IBIamWebhookMonitorTrendBusiness;
import com.machine.app.iam.biam.webhook.business.IBIamWebhookMonitorBusiness;
import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookCircuitBreakerOperateRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookMonitorEndpointPageQueryRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookMonitorOverviewQueryRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookMonitorTrendQueryRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.response.BIamWebhookCircuitBreakerDetailResponseVo;
import com.machine.app.iam.biam.webhook.controller.vo.response.BIamWebhookMonitorEndpointListResponseVo;
import com.machine.app.iam.biam.webhook.controller.vo.response.BIamWebhookMonitorOverviewResponseVo;
import com.machine.app.iam.biam.webhook.controller.vo.response.BIamWebhookMonitorTrendResponseVo;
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
@Tag(name = "【BIAM】Webhook运行监控")
@RestController
@RequestMapping("iam/biam/webhook/monitor")
public class BIamWebhookMonitorController {

    @Autowired
    private IBIamWebhookMonitorBusiness webhookMonitorBusiness;

    @Autowired
    private IBIamWebhookCircuitBreakerBusiness webhookCircuitBreakerBusiness;

    @Autowired
    private IBIamWebhookMonitorOverviewBusiness webhookMonitorOverviewBusiness;

    @Autowired
    private IBIamWebhookMonitorTrendBusiness webhookMonitorTrendBusiness;

    @Operation(summary = "Webhook熔断提前探测")
    @PostMapping("circuit_breaker_probe")
    @PreAuthorize("hasAuthority('MANAGE_APP:SYSTEM:WEBHOOK:MONITOR:CIRCUIT_BREAKER_PROBE')")
    @WebOperationLog(operateSource = OperateSourceEnum.IAM_APP,
            module = ModuleEnum.BIAM,
            moduleEntity = ModuleEntityEnum.BIAM_WEBHOOK_CIRCUIT_BREAKER,
            operateType = ActionTypeEnum.UPDATE,
            operateName = "Webhook熔断提前探测",
            moduleEntityId = "#request.webhookEndpointId",
            content = "'Webhook熔断提前探测：' + #request.webhookEndpointId + '，原因：' + #request.reason")
    public void circuitBreakerProbe(
            @RequestBody @Validated BIamWebhookCircuitBreakerOperateRequestVo request) {
        log.info("Webhook熔断提前探测，request={}", JSONUtil.toJsonStr(request));
        webhookCircuitBreakerBusiness.probe(request);
    }

    @Operation(summary = "Webhook熔断人工重新熔断")
    @PostMapping("circuit_breaker_open")
    @PreAuthorize("hasAuthority('MANAGE_APP:SYSTEM:WEBHOOK:MONITOR:CIRCUIT_BREAKER_OPEN')")
    @WebOperationLog(operateSource = OperateSourceEnum.IAM_APP,
            module = ModuleEnum.BIAM,
            moduleEntity = ModuleEntityEnum.BIAM_WEBHOOK_CIRCUIT_BREAKER,
            operateType = ActionTypeEnum.UPDATE,
            operateName = "Webhook熔断人工重新熔断",
            moduleEntityId = "#request.webhookEndpointId",
            content = "'Webhook熔断人工重新熔断：' + #request.webhookEndpointId + '，原因：' + #request.reason")
    public void circuitBreakerOpen(
            @RequestBody @Validated BIamWebhookCircuitBreakerOperateRequestVo request) {
        log.info("Webhook熔断人工重新熔断，request={}", JSONUtil.toJsonStr(request));
        webhookCircuitBreakerBusiness.open(request);
    }

    @Operation(summary = "Webhook接收端熔断详情")
    @PostMapping("circuit_breaker_detail")
    @PreAuthorize("hasAuthority('MANAGE_APP:SYSTEM:WEBHOOK:MONITOR:CIRCUIT_BREAKER_DETAIL')")
    @WebApiAccessLog(operateSource = OperateSourceEnum.IAM_APP,
            module = ModuleEnum.BIAM,
            moduleEntity = ModuleEntityEnum.BIAM_WEBHOOK_CIRCUIT_BREAKER,
            operateType = ActionTypeEnum.QUERY,
            operateName = "查询Webhook接收端熔断详情")
    public BIamWebhookCircuitBreakerDetailResponseVo circuitBreakerDetail(
            @RequestBody @Validated IdRequest request) {
        return webhookCircuitBreakerBusiness.detail(request);
    }

    @Operation(summary = "Webhook运行概览")
    @PostMapping("webhook_overview")
    @PreAuthorize("hasAuthority('MANAGE_APP:SYSTEM:WEBHOOK:MONITOR:WEBHOOK_OVERVIEW')")
    @WebApiAccessLog(operateSource = OperateSourceEnum.IAM_APP,
            module = ModuleEnum.BIAM,
            moduleEntity = ModuleEntityEnum.BIAM_WEBHOOK_MONITOR,
            operateType = ActionTypeEnum.QUERY,
            operateName = "查询Webhook运行概览")
    public BIamWebhookMonitorOverviewResponseVo webhookOverview(
            @RequestBody BIamWebhookMonitorOverviewQueryRequestVo query) {
        return webhookMonitorOverviewBusiness.overview(query);
    }

    @Operation(summary = "Webhook投递趋势",
            description = "任务数按任务时间统计，HTTP 次数按执行记录统计；两种口径不可相加，无数据的桶补 0")
    @PostMapping("webhook_trend")
    @PreAuthorize("hasAuthority('MANAGE_APP:SYSTEM:WEBHOOK:MONITOR:WEBHOOK_TREND')")
    @WebApiAccessLog(operateSource = OperateSourceEnum.IAM_APP,
            module = ModuleEnum.BIAM,
            moduleEntity = ModuleEntityEnum.BIAM_WEBHOOK_MONITOR,
            operateType = ActionTypeEnum.QUERY,
            operateName = "查询Webhook投递趋势")
    public BIamWebhookMonitorTrendResponseVo trend(
            @RequestBody @Validated BIamWebhookMonitorTrendQueryRequestVo query) {
        return webhookMonitorTrendBusiness.trend(query);
    }

    @Operation(summary = "分页查询Webhook接收端信息")
    @PostMapping("endpoint_page_expand")
    @PreAuthorize("hasAuthority('MANAGE_APP:SYSTEM:WEBHOOK:MONITOR:ENDPOINT_PAGE_EXPAND')")
    @WebApiAccessLog(operateSource = OperateSourceEnum.IAM_APP,
            module = ModuleEnum.BIAM,
            moduleEntity = ModuleEntityEnum.BIAM_WEBHOOK_MONITOR,
            operateType = ActionTypeEnum.QUERY,
            operateName = "分页查询Webhook接收端信息")
    public PageResponse<BIamWebhookMonitorEndpointListResponseVo> endpointPageExpand(
            @RequestBody BIamWebhookMonitorEndpointPageQueryRequestVo query) {
        return webhookMonitorBusiness.endpointPageExpand(query);
    }
}
