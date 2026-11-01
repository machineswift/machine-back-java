package com.machine.service.iam.biam.webhook.server;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.machine.client.iam.biam.webhook.IBIamWebhookDeliveryTaskClient;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookDeliveryTaskBatchCreateInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookDeliveryTaskBatchRetryInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookDeliveryTaskPageQueryInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookDeliveryTaskRepairInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookDeliveryTaskStatisticsInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookDeliveryTaskTrendInputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookDeliveryTaskCreatedOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookDeliveryTaskDetailOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookDeliveryTaskListOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookDeliveryTaskStatisticsOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookDeliveryTaskStatusOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookDeliveryTaskTrendOutputDto;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.response.PageResponse;
import com.machine.service.iam.biam.webhook.service.IBIamWebhookDeliveryTaskService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("server/iam/biam/webhook/delivery_task")
public class BIamWebhookDeliveryTaskServer implements IBIamWebhookDeliveryTaskClient {

    @Autowired
    private IBIamWebhookDeliveryTaskService webhookDeliveryTaskService;

    @Override
    @PostMapping("create_batch")
    public List<BIamWebhookDeliveryTaskCreatedOutputDto> createBatch(
            @RequestBody @Validated BIamWebhookDeliveryTaskBatchCreateInputDto inputDto) {
        log.info("创建Webhook投递任务，inputDto={}", JSONUtil.toJsonStr(inputDto));
        return webhookDeliveryTaskService.createBatch(inputDto);
    }

    @Override
    @PostMapping("detail")
    public BIamWebhookDeliveryTaskDetailOutputDto detail(@RequestBody @Validated IdRequest request) {
        return webhookDeliveryTaskService.detail(request);
    }

    @Override
    @PostMapping("status")
    public BIamWebhookDeliveryTaskStatusOutputDto status(@RequestBody @Validated IdRequest request) {
        return webhookDeliveryTaskService.status(request);
    }

    @Override
    @PostMapping("repair_stuck")
    public int repairStuck(@RequestBody @Validated BIamWebhookDeliveryTaskRepairInputDto inputDto) {
        log.info("修复Webhook卡死任务，inputDto={}", JSONUtil.toJsonStr(inputDto));
        return webhookDeliveryTaskService.repairStuck(inputDto);
    }

    @Override
    @PostMapping("statistics")
    public BIamWebhookDeliveryTaskStatisticsOutputDto statistics(
            @RequestBody @Validated BIamWebhookDeliveryTaskStatisticsInputDto inputDto) {
        log.info("统计Webhook投递任务，inputDto={}", JSONUtil.toJsonStr(inputDto));
        return webhookDeliveryTaskService.statistics(inputDto);
    }

    @Override
    @PostMapping("trend")
    public List<BIamWebhookDeliveryTaskTrendOutputDto> trend(
            @RequestBody @Validated BIamWebhookDeliveryTaskTrendInputDto inputDto) {
        log.info("统计Webhook投递任务趋势，inputDto={}", JSONUtil.toJsonStr(inputDto));
        return webhookDeliveryTaskService.trend(inputDto);
    }

    @Override
    @PostMapping("select_page")
    public PageResponse<BIamWebhookDeliveryTaskListOutputDto> selectPage(@RequestBody @Validated BIamWebhookDeliveryTaskPageQueryInputDto inputDto) {
        Page<BIamWebhookDeliveryTaskListOutputDto> pageResult = webhookDeliveryTaskService.selectPage(inputDto);
        return new PageResponse<>(
                pageResult.getCurrent(),
                pageResult.getSize(),
                pageResult.getTotal(),
                pageResult.getRecords());
    }

    @Override
    @PostMapping("retry")
    public int retry(@RequestBody @Validated IdRequest request) {
        log.info("人工重新投递Webhook任务，request={}", JSONUtil.toJsonStr(request));
        return webhookDeliveryTaskService.retry(request);
    }

    @Override
    @PostMapping("batch_retry")
    public int batchRetry(@RequestBody @Validated BIamWebhookDeliveryTaskBatchRetryInputDto inputDto) {
        log.info("批量重新投递Webhook任务，inputDto={}", JSONUtil.toJsonStr(inputDto));
        return webhookDeliveryTaskService.batchRetry(inputDto);
    }

    @Override
    @PostMapping("cancel")
    public int cancel(@RequestBody @Validated IdRequest request) {
        log.info("取消Webhook投递任务，request={}", JSONUtil.toJsonStr(request));
        return webhookDeliveryTaskService.cancel(request);
    }

}