package com.machine.service.iam.biam.webhook.service.impl;

import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookDeliveryAttemptRecordInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookDeliveryAttemptStatisticsInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookDeliveryAttemptTrendInputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookDeliveryAttemptEndpointStatisticsOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookDeliveryAttemptTrendOutputDto;
import com.machine.sdk.base.envm.biam.webhook.BIamWebhookDeliveryAttemptResultEnum;
import com.machine.sdk.base.envm.biam.webhook.BIamWebhookDeliveryAttemptTypeEnum;
import com.machine.sdk.base.envm.biam.webhook.BIamWebhookDeliveryTaskStatusEnum;
import com.machine.service.iam.biam.webhook.dao.IBIamWebhookDeliveryAttemptDao;
import com.machine.service.iam.biam.webhook.dao.IBIamWebhookDeliveryTaskDao;
import com.machine.service.iam.biam.webhook.dao.mapper.entity.BIamWebhookDeliveryAttemptEntity;
import com.machine.service.iam.biam.webhook.service.IBIamWebhookDeliveryAttemptService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Webhook 投递执行记录
 */
@Slf4j
@Service
public class BIamWebhookDeliveryAttemptServiceImpl implements IBIamWebhookDeliveryAttemptService {

    @Autowired
    private IBIamWebhookDeliveryAttemptDao webhookDeliveryAttemptDao;

    @Autowired
    private IBIamWebhookDeliveryTaskDao webhookDeliveryTaskDao;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int record(BIamWebhookDeliveryAttemptRecordInputDto inputDto) {
        // 同一投递序号的重复消息直接忽略，避免重复推进任务状态
        if (webhookDeliveryAttemptDao.exists(inputDto.getDeliveryTaskId(), inputDto.getAttemptNo())) {
            log.warn("Webhook投递执行记录已存在忽略，deliveryTaskId={} attemptNo={}",
                    inputDto.getDeliveryTaskId(), inputDto.getAttemptNo());
            return 0;
        }

        long currentTime = System.currentTimeMillis();
        boolean success = BIamWebhookDeliveryAttemptResultEnum.SUCCESS == inputDto.getResult();

        BIamWebhookDeliveryAttemptEntity entity = new BIamWebhookDeliveryAttemptEntity();
        entity.setDeliveryTaskId(inputDto.getDeliveryTaskId());
        entity.setWebhookEndpointId(inputDto.getWebhookEndpointId());
        entity.setAttemptNo(inputDto.getAttemptNo());
        entity.setAttemptType(null != inputDto.getAttemptType()
                ? inputDto.getAttemptType()
                : (inputDto.getAttemptNo() > 1
                        ? BIamWebhookDeliveryAttemptTypeEnum.RETRY
                        : BIamWebhookDeliveryAttemptTypeEnum.NORMAL));
        entity.setRequestTime(null == inputDto.getRequestTime() ? currentTime : inputDto.getRequestTime());
        entity.setRequestId(inputDto.getRequestId());
        entity.setTraceId(inputDto.getTraceId());
        entity.setResponseTime(inputDto.getResponseTime());
        entity.setDurationMs(inputDto.getDurationMs());
        entity.setResponseStatus(inputDto.getResponseStatus());
        entity.setResponseBody(inputDto.getResponseBody());
        entity.setResult(inputDto.getResult());
        entity.setErrorMessage(inputDto.getErrorMessage());
        webhookDeliveryAttemptDao.insert(entity);

        BIamWebhookDeliveryTaskStatusEnum targetStatus;
        Long nextRetryTime = null;
        if (success) {
            targetStatus = BIamWebhookDeliveryTaskStatusEnum.SUCCESS;
        } else if (BIamWebhookDeliveryAttemptResultEnum.SKIPPED == inputDto.getResult()) {
            // 接收端已禁用/暂停/未配置密钥/熔断档位耗尽：任务转「已暂停」，接收端恢复后可续投
            targetStatus = Boolean.TRUE.equals(inputDto.getHasNextRetry())
                    ? BIamWebhookDeliveryTaskStatusEnum.PENDING
                    : BIamWebhookDeliveryTaskStatusEnum.PAUSED;
        } else if (Boolean.TRUE.equals(inputDto.getHasNextRetry())) {
            targetStatus = BIamWebhookDeliveryTaskStatusEnum.PENDING;
        } else {
            targetStatus = BIamWebhookDeliveryTaskStatusEnum.FAILED;
        }
        if (BIamWebhookDeliveryTaskStatusEnum.PENDING == targetStatus) {
            nextRetryTime = inputDto.getNextRetryTime();
        }

        int updated = webhookDeliveryTaskDao.updateAttemptResult(
                inputDto.getDeliveryTaskId(),
                targetStatus,
                inputDto.getAttemptNo(),
                entity.getRequestTime(),
                nextRetryTime,
                success ? currentTime : null);
        if (updated == 0) {
            // 任务已不在待投递状态（人工取消/已成功等），保留执行记录但不再推进状态
            log.warn("Webhook投递任务状态未推进，deliveryTaskId={} attemptNo={} targetStatus={}",
                    inputDto.getDeliveryTaskId(), inputDto.getAttemptNo(), targetStatus);
        }
        return updated;
    }

    @Override
    public List<BIamWebhookDeliveryAttemptTrendOutputDto> trend(BIamWebhookDeliveryAttemptTrendInputDto inputDto) {
        return webhookDeliveryAttemptDao.trend(inputDto);
    }

    @Override
    public List<BIamWebhookDeliveryAttemptEndpointStatisticsOutputDto> statisticsByEndpointIdSet(
            BIamWebhookDeliveryAttemptStatisticsInputDto inputDto) {
        return webhookDeliveryAttemptDao.statisticsByEndpointIdSet(
                inputDto.getWebhookEndpointIdSet(), inputDto.getStartTime(), inputDto.getEndTime());
    }

}
