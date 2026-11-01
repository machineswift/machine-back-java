package com.machine.client.iam.biam.webhook;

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
import com.machine.sdk.base.config.OpenFeignMinTimeConfig;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.response.PageResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name = "machine-iam-service",
        path = "machine-iam-service/server/iam/biam/webhook/delivery_task",
        configuration = OpenFeignMinTimeConfig.class)
public interface IBIamWebhookDeliveryTaskClient {

    /**
     * 批量创建投递任务，按（接收端Id + 事件幂等键）去重，仅返回新建成功的任务
     */
    @PostMapping("create_batch")
    List<BIamWebhookDeliveryTaskCreatedOutputDto> createBatch(
            @RequestBody @Validated BIamWebhookDeliveryTaskBatchCreateInputDto inputDto);

    @PostMapping("detail")
    BIamWebhookDeliveryTaskDetailOutputDto detail(@RequestBody @Validated IdRequest request);

    /**
     * 投递任务状态（投递前校验用，轻量）
     */
    @PostMapping("status")
    BIamWebhookDeliveryTaskStatusOutputDto status(@RequestBody @Validated IdRequest request);

    /**
     * 修复卡死的待投递任务：超期置为已过期，消息丢失则重建并重发
     */
    @PostMapping("repair_stuck")
    int repairStuck(@RequestBody @Validated BIamWebhookDeliveryTaskRepairInputDto inputDto);

    @PostMapping("statistics")
    BIamWebhookDeliveryTaskStatisticsOutputDto statistics(@RequestBody @Validated BIamWebhookDeliveryTaskStatisticsInputDto inputDto);

    @PostMapping("trend")
    List<BIamWebhookDeliveryTaskTrendOutputDto> trend(@RequestBody @Validated BIamWebhookDeliveryTaskTrendInputDto inputDto);

    @PostMapping("select_page")
    PageResponse<BIamWebhookDeliveryTaskListOutputDto> selectPage(@RequestBody @Validated BIamWebhookDeliveryTaskPageQueryInputDto inputDto);

    /**
     * 人工重新投递：失败/过期/暂停任务重置为待投递；待投递任务立即发出一次投递
     */
    @PostMapping("retry")
    int retry(@RequestBody @Validated IdRequest request);

    /**
     * 批量人工重新投递：逐条处理，非可投递状态的任务跳过，返回成功条数
     */
    @PostMapping("batch_retry")
    int batchRetry(@RequestBody @Validated BIamWebhookDeliveryTaskBatchRetryInputDto inputDto);

    /**
     * 取消投递：待投递任务取消
     */
    @PostMapping("cancel")
    int cancel(@RequestBody @Validated IdRequest request);

}
