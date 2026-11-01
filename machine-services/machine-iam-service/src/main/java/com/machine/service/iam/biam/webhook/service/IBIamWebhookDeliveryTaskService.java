package com.machine.service.iam.biam.webhook.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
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

import java.util.List;

public interface IBIamWebhookDeliveryTaskService {

    /**
     * 批量创建投递任务，按（接收端Id + 事件幂等键）去重，仅返回新建成功的任务
     */
    List<BIamWebhookDeliveryTaskCreatedOutputDto> createBatch(BIamWebhookDeliveryTaskBatchCreateInputDto inputDto);

    BIamWebhookDeliveryTaskDetailOutputDto detail(IdRequest request);

    /**
     * 投递任务状态（投递前校验用，轻量）
     */
    BIamWebhookDeliveryTaskStatusOutputDto status(IdRequest request);

    /**
     * 修复卡死的待投递任务：超期置为已过期，消息丢失则重建并重发
     */
    int repairStuck(BIamWebhookDeliveryTaskRepairInputDto inputDto);

    BIamWebhookDeliveryTaskStatisticsOutputDto statistics(BIamWebhookDeliveryTaskStatisticsInputDto inputDto);

    List<BIamWebhookDeliveryTaskTrendOutputDto> trend(BIamWebhookDeliveryTaskTrendInputDto inputDto);

    Page<BIamWebhookDeliveryTaskListOutputDto> selectPage(BIamWebhookDeliveryTaskPageQueryInputDto inputDto);

    /**
     * 人工重新投递：失败/过期/暂停任务重置为 PENDING；待投递任务立即发出一次投递
     */
    int retry(IdRequest request);

    /**
     * 批量人工重新投递：逐条独立处理，状态不允许的跳过，返回成功条数
     */
    int batchRetry(BIamWebhookDeliveryTaskBatchRetryInputDto inputDto);

    /**
     * 取消投递：PENDING 任务置为 CANCELED
     */
    int cancel(IdRequest request);

    /**
     * 接收端恢复可投递后，把该接收端「已暂停」的任务续投，返回续投数量
     */
    int requeuePaused(String webhookEndpointId,
                      int limit);

}