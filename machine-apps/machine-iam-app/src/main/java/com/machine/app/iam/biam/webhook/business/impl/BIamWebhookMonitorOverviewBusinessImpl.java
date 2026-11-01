package com.machine.app.iam.biam.webhook.business.impl;

import com.machine.app.iam.biam.webhook.business.IBIamWebhookMonitorOverviewBusiness;
import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookMonitorOverviewQueryRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.response.BIamWebhookMonitorOverviewResponseVo;
import com.machine.client.iam.biam.webhook.IBIamWebhookCircuitBreakerClient;
import com.machine.client.iam.biam.webhook.IBIamWebhookDeliveryTaskClient;
import com.machine.client.iam.biam.webhook.IBIamWebhookEndpointClient;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookDeliveryTaskStatisticsInputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookCircuitBreakerStateCountOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookDeliveryTaskStatisticsOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEndpointStatusCountOutputDto;
import com.machine.sdk.base.exception.biam.BIamBusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Slf4j
@Component
public class BIamWebhookMonitorOverviewBusinessImpl implements IBIamWebhookMonitorOverviewBusiness {

    /**
     * 未传时间范围时默认统计最近 24 小时
     */
    private static final long DEFAULT_RANGE_MILLIS = 24 * 60 * 60 * 1000L;

    private static final BigDecimal HUNDRED = new BigDecimal("100");

    @Autowired
    private IBIamWebhookDeliveryTaskClient webhookDeliveryTaskClient;

    @Autowired
    private IBIamWebhookEndpointClient webhookEndpointClient;

    @Autowired
    private IBIamWebhookCircuitBreakerClient webhookCircuitBreakerClient;

    @Override
    public BIamWebhookMonitorOverviewResponseVo overview(BIamWebhookMonitorOverviewQueryRequestVo query) {
        long endTime = null == query.getEndTime() ? System.currentTimeMillis() : query.getEndTime();
        long startTime = null == query.getStartTime() ? endTime - DEFAULT_RANGE_MILLIS : query.getStartTime();
        if (startTime > endTime) {
            throw new BIamBusinessException("biam.webhookMonitor.business.overview.rangeInvalid",
                    "开始时间不能晚于结束时间");
        }

        BIamWebhookDeliveryTaskStatisticsInputDto statisticsInputDto = new BIamWebhookDeliveryTaskStatisticsInputDto();
        statisticsInputDto.setStartTime(startTime);
        statisticsInputDto.setEndTime(endTime);
        statisticsInputDto.setWebhookEndpointId(query.getWebhookEndpointId());
        statisticsInputDto.setEventCode(query.getEventCode());

        BIamWebhookDeliveryTaskStatisticsOutputDto taskStatistics =
                webhookDeliveryTaskClient.statistics(statisticsInputDto);
        BIamWebhookEndpointStatusCountOutputDto endpointCount = webhookEndpointClient.statusCount();
        BIamWebhookCircuitBreakerStateCountOutputDto circuitCount = webhookCircuitBreakerClient.stateCount();

        BIamWebhookMonitorOverviewResponseVo responseVo = new BIamWebhookMonitorOverviewResponseVo();
        responseVo.setTotalTaskCount(taskStatistics.getTotalTaskCount());
        responseVo.setSuccessTaskCount(taskStatistics.getSuccessTaskCount());
        responseVo.setFailedTaskCount(taskStatistics.getFailedTaskCount());
        responseVo.setExpiredTaskCount(taskStatistics.getExpiredTaskCount());
        responseVo.setCancelledTaskCount(taskStatistics.getCancelledTaskCount());
        responseVo.setPausedTaskCount(taskStatistics.getPausedTaskCount());
        responseVo.setSuccessRate(calculateSuccessRate(taskStatistics));

        responseVo.setPendingTaskCount(taskStatistics.getPendingTaskCount());
        responseVo.setOldestPendingTime(taskStatistics.getOldestPendingTime());
        responseVo.setOldestPendingAgeSeconds(calculatePendingAgeSeconds(taskStatistics.getOldestPendingTime()));

        responseVo.setOpenCircuitCount(circuitCount.getOpenCount());
        responseVo.setHalfOpenCircuitCount(circuitCount.getHalfOpenCount());
        responseVo.setEnabledEndpointCount(endpointCount.getEnabledCount());
        responseVo.setDisabledEndpointCount(endpointCount.getDisabledCount());
        responseVo.setPausedEndpointCount(endpointCount.getPausedCount());
        return responseVo;
    }

    /**
     * 成功率分母只取已结束的任务，避免积压任务拉低成功率
     */
    private BigDecimal calculateSuccessRate(BIamWebhookDeliveryTaskStatisticsOutputDto taskStatistics) {
        long successCount = nullToZero(taskStatistics.getSuccessTaskCount());
        long finishedCount = successCount
                + nullToZero(taskStatistics.getFailedTaskCount())
                + nullToZero(taskStatistics.getExpiredTaskCount())
                + nullToZero(taskStatistics.getCancelledTaskCount());
        if (finishedCount <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return BigDecimal.valueOf(successCount)
                .multiply(HUNDRED)
                .divide(BigDecimal.valueOf(finishedCount), 2, RoundingMode.HALF_UP);
    }

    private Long calculatePendingAgeSeconds(Long oldestPendingTime) {
        if (null == oldestPendingTime) {
            return null;
        }
        return Math.max(0L, (System.currentTimeMillis() - oldestPendingTime) / 1000);
    }

    private long nullToZero(Long value) {
        return null == value ? 0L : value;
    }

}
