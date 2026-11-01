package com.machine.app.iam.biam.webhook.business.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import com.machine.app.iam.biam.webhook.business.IBIamWebhookMonitorBusiness;
import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookMonitorEndpointPageQueryRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.response.BIamWebhookMonitorEndpointListResponseVo;
import com.machine.client.iam.biam.webhook.IBIamWebhookDeliveryAttemptClient;
import com.machine.client.iam.biam.webhook.IBIamWebhookMonitorClient;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookDeliveryAttemptStatisticsInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookMonitorEndpointPageQueryInputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookDeliveryAttemptEndpointStatisticsOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookMonitorEndpointOutputDto;
import com.machine.sdk.base.envm.biam.webhook.BIamWebhookCircuitBreakerStateEnum;
import com.machine.sdk.base.model.response.PageResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Slf4j
@Component
public class BIamWebhookMonitorBusinessImpl implements IBIamWebhookMonitorBusiness {

    /**
     * 未生成熔断记录的接收端按默认策略统计，与熔断器默认值保持一致
     */
    private static final int DEFAULT_FAILURE_WINDOW_SECONDS = 60;

    private static final BigDecimal HUNDRED = new BigDecimal("100");

    @Autowired
    private IBIamWebhookMonitorClient webhookMonitorClient;

    @Autowired
    private IBIamWebhookDeliveryAttemptClient webhookDeliveryAttemptClient;

    @Override
    public PageResponse<BIamWebhookMonitorEndpointListResponseVo> endpointPageExpand(
            BIamWebhookMonitorEndpointPageQueryRequestVo query) {
        BIamWebhookMonitorEndpointPageQueryInputDto inputDto =
                JSONUtil.toBean(JSONUtil.toJsonStr(query), BIamWebhookMonitorEndpointPageQueryInputDto.class);

        PageResponse<BIamWebhookMonitorEndpointOutputDto> pageOutputDto =
                webhookMonitorClient.selectEndpointPage(inputDto);
        if (null == pageOutputDto) {
            return new PageResponse<>(inputDto.getCurrent(), inputDto.getSize(), 0L);
        }
        if (CollectionUtil.isEmpty(pageOutputDto.getRecords())) {
            return new PageResponse<>(
                    pageOutputDto.getCurrent(),
                    pageOutputDto.getSize(),
                    pageOutputDto.getTotal());
        }

        fillStatistics(pageOutputDto.getRecords());

        return new PageResponse<>(
                pageOutputDto.getCurrent(),
                pageOutputDto.getSize(),
                pageOutputDto.getTotal(),
                JSONUtil.toList(JSONUtil.toJsonStr(pageOutputDto.getRecords()),
                        BIamWebhookMonitorEndpointListResponseVo.class));
    }

    /**
     * 按熔断窗口分组批量查询 HTTP 统计，再组装失败率与熔断展示字段
     */
    private void fillStatistics(List<BIamWebhookMonitorEndpointOutputDto> recordList) {
        long statisticsTime = System.currentTimeMillis();
        Map<Integer, Set<String>> endpointIdSetMap = new HashMap<>();
        for (BIamWebhookMonitorEndpointOutputDto record : recordList) {
            Integer failureWindowSeconds = record.getFailureWindowSeconds();
            if (null == failureWindowSeconds || failureWindowSeconds <= 0) {
                failureWindowSeconds = DEFAULT_FAILURE_WINDOW_SECONDS;
                record.setFailureWindowSeconds(failureWindowSeconds);
            }
            endpointIdSetMap.computeIfAbsent(failureWindowSeconds, key -> new HashSet<>())
                    .add(record.getWebhookEndpointId());
        }

        Map<String, BIamWebhookDeliveryAttemptEndpointStatisticsOutputDto> statisticsMap =
                attemptStatisticsMap(endpointIdSetMap, statisticsTime);

        for (BIamWebhookMonitorEndpointOutputDto record : recordList) {
            BIamWebhookDeliveryAttemptEndpointStatisticsOutputDto statistics =
                    statisticsMap.get(record.getWebhookEndpointId());
            long requestCount = null == statistics ? 0L : nullToZero(statistics.getRequestCount());
            long successCount = null == statistics ? 0L : nullToZero(statistics.getSuccessCount());
            long failureCount = null == statistics ? 0L : nullToZero(statistics.getFailureCount());
            record.setRequestCount(requestCount);
            record.setSuccessCount(successCount);
            record.setFailureCount(failureCount);
            record.setFailureRate(calculateFailureRate(failureCount, requestCount));
            fillOpenDuration(record, statisticsTime);
        }
    }

    /**
     * 不同接收端的失败率统计窗口可能不同，按窗口分组查询，避免逐条调用
     */
    private Map<String, BIamWebhookDeliveryAttemptEndpointStatisticsOutputDto> attemptStatisticsMap(
            Map<Integer, Set<String>> endpointIdSetMap, long statisticsTime) {
        Map<String, BIamWebhookDeliveryAttemptEndpointStatisticsOutputDto> statisticsMap = new HashMap<>();
        for (Map.Entry<Integer, Set<String>> entry : endpointIdSetMap.entrySet()) {
            BIamWebhookDeliveryAttemptStatisticsInputDto statisticsInput =
                    new BIamWebhookDeliveryAttemptStatisticsInputDto();
            statisticsInput.setStartTime(statisticsTime - entry.getKey() * 1000L);
            statisticsInput.setEndTime(statisticsTime);
            statisticsInput.setWebhookEndpointIdSet(entry.getValue());

            List<BIamWebhookDeliveryAttemptEndpointStatisticsOutputDto> statisticsList =
                    webhookDeliveryAttemptClient.statisticsByEndpointIdSet(statisticsInput);
            if (CollectionUtil.isEmpty(statisticsList)) {
                continue;
            }
            for (BIamWebhookDeliveryAttemptEndpointStatisticsOutputDto statistics : statisticsList) {
                statisticsMap.put(statistics.getWebhookEndpointId(), statistics);
            }
        }
        return statisticsMap;
    }

    /**
     * 打开时长与预计探测时间由当前状态和熔断策略推导，非 OPEN 状态不展示探测时间
     */
    private void fillOpenDuration(BIamWebhookMonitorEndpointOutputDto record, long now) {
        if (BIamWebhookCircuitBreakerStateEnum.OPEN == record.getCircuitState()
                && null != record.getOpenedAt()
                && null != record.getCircuitOpenDurationSeconds()) {
            record.setOpenDurationSeconds(Math.max(0L, (now - record.getOpenedAt()) / 1000));
            record.setNextProbeTime(record.getOpenedAt() + record.getCircuitOpenDurationSeconds() * 1000L);
        } else {
            record.setOpenDurationSeconds(0L);
            record.setNextProbeTime(null);
        }
    }

    private BigDecimal calculateFailureRate(long failureCount, long requestCount) {
        if (requestCount <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return BigDecimal.valueOf(failureCount)
                .multiply(HUNDRED)
                .divide(BigDecimal.valueOf(requestCount), 2, RoundingMode.HALF_UP);
    }

    private long nullToZero(Long value) {
        return null == value ? 0L : value;
    }

}
