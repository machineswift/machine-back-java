package com.machine.app.iam.biam.webhook.business.impl;

import com.machine.app.iam.biam.webhook.business.IBIamWebhookMonitorTrendBusiness;
import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookMonitorTrendQueryRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.response.BIamWebhookMonitorTrendResponseVo;
import com.machine.client.iam.biam.webhook.IBIamWebhookDeliveryAttemptClient;
import com.machine.client.iam.biam.webhook.IBIamWebhookDeliveryTaskClient;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookDeliveryAttemptTrendInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookDeliveryTaskTrendInputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookDeliveryAttemptTrendOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookDeliveryTaskTrendOutputDto;
import com.machine.sdk.base.envm.biam.webhook.BIamWebhookMonitorIntervalEnum;
import com.machine.sdk.base.exception.biam.BIamBusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Slf4j
@Component
public class BIamWebhookMonitorTrendBusinessImpl implements IBIamWebhookMonitorTrendBusiness {

    /**
     * 未传时间范围时默认统计最近 24 小时
     */
    private static final long DEFAULT_RANGE_MILLIS = 24 * 60 * 60 * 1000L;

    /**
     * 单个趋势图允许返回的最大数据点，超出时自动放大统计粒度
     */
    private static final long MAX_POINT_COUNT = 1500L;

    private static final long TWO_HOURS_MILLIS = 2 * 60 * 60 * 1000L;
    private static final long THREE_DAYS_MILLIS = 3 * 24 * 60 * 60 * 1000L;

    @Autowired
    private IBIamWebhookDeliveryTaskClient webhookDeliveryTaskClient;

    @Autowired
    private IBIamWebhookDeliveryAttemptClient webhookDeliveryAttemptClient;

    @Override
    public BIamWebhookMonitorTrendResponseVo trend(BIamWebhookMonitorTrendQueryRequestVo query) {
        long endTime = null == query.getEndTime() ? System.currentTimeMillis() : query.getEndTime();
        long startTime = null == query.getStartTime() ? endTime - DEFAULT_RANGE_MILLIS : query.getStartTime();
        if (startTime > endTime) {
            throw new BIamBusinessException("biam.webhookMonitor.business.trend.rangeInvalid",
                    "开始时间不能晚于结束时间");
        }

        BIamWebhookMonitorIntervalEnum interval = resolveInterval(query.getInterval(), endTime - startTime);
        long bucketMillis = interval.getMillis();

        BIamWebhookDeliveryTaskTrendInputDto taskInputDto = new BIamWebhookDeliveryTaskTrendInputDto();
        taskInputDto.setStartTime(startTime);
        taskInputDto.setEndTime(endTime);
        taskInputDto.setBucketMillis(bucketMillis);
        taskInputDto.setWebhookEndpointId(query.getWebhookEndpointId());
        taskInputDto.setEventCode(query.getEventCode());

        BIamWebhookDeliveryAttemptTrendInputDto attemptInputDto = new BIamWebhookDeliveryAttemptTrendInputDto();
        attemptInputDto.setStartTime(startTime);
        attemptInputDto.setEndTime(endTime);
        attemptInputDto.setBucketMillis(bucketMillis);
        attemptInputDto.setWebhookEndpointId(query.getWebhookEndpointId());
        attemptInputDto.setEventCode(query.getEventCode());

        List<BIamWebhookDeliveryTaskTrendOutputDto> taskTrendList = webhookDeliveryTaskClient.trend(taskInputDto);
        List<BIamWebhookDeliveryAttemptTrendOutputDto> attemptTrendList =
                webhookDeliveryAttemptClient.trend(attemptInputDto);

        Map<Long, BIamWebhookMonitorTrendResponseVo.Point> pointMap = new TreeMap<>();
        fillTaskPoints(pointMap, taskTrendList);
        fillAttemptPoints(pointMap, attemptTrendList);

        BIamWebhookMonitorTrendResponseVo responseVo = new BIamWebhookMonitorTrendResponseVo();
        responseVo.setInterval(interval);
        responseVo.setPoints(buildFullPoints(pointMap, startTime, endTime, bucketMillis));
        return responseVo;
    }

    /**
     * 未指定粒度时按查询跨度自动选择；指定粒度过细导致数据点过多时自动放大
     */
    private BIamWebhookMonitorIntervalEnum resolveInterval(BIamWebhookMonitorIntervalEnum interval, long spanMillis) {
        BIamWebhookMonitorIntervalEnum result = interval;
        if (null == result) {
            if (spanMillis <= TWO_HOURS_MILLIS) {
                result = BIamWebhookMonitorIntervalEnum.MINUTE;
            } else if (spanMillis <= THREE_DAYS_MILLIS) {
                result = BIamWebhookMonitorIntervalEnum.HOUR;
            } else {
                result = BIamWebhookMonitorIntervalEnum.DAY;
            }
        }
        while (BIamWebhookMonitorIntervalEnum.DAY != result
                && spanMillis / result.getMillis() > MAX_POINT_COUNT) {
            result = nextInterval(result);
        }
        return result;
    }

    private BIamWebhookMonitorIntervalEnum nextInterval(BIamWebhookMonitorIntervalEnum interval) {
        if (BIamWebhookMonitorIntervalEnum.MINUTE == interval) {
            return BIamWebhookMonitorIntervalEnum.HOUR;
        }
        return BIamWebhookMonitorIntervalEnum.DAY;
    }

    private void fillTaskPoints(Map<Long, BIamWebhookMonitorTrendResponseVo.Point> pointMap,
                                List<BIamWebhookDeliveryTaskTrendOutputDto> taskTrendList) {
        if (null == taskTrendList) {
            return;
        }
        for (BIamWebhookDeliveryTaskTrendOutputDto item : taskTrendList) {
            BIamWebhookMonitorTrendResponseVo.Point point = getOrCreatePoint(pointMap, item.getBucketTime());
            if (null == point) {
                continue;
            }
            point.setCreatedTaskCount(nullToZero(item.getCreatedTaskCount()));
            point.setSuccessTaskCount(nullToZero(item.getSuccessTaskCount()));
        }
    }

    private void fillAttemptPoints(Map<Long, BIamWebhookMonitorTrendResponseVo.Point> pointMap,
                                   List<BIamWebhookDeliveryAttemptTrendOutputDto> attemptTrendList) {
        if (null == attemptTrendList) {
            return;
        }
        for (BIamWebhookDeliveryAttemptTrendOutputDto item : attemptTrendList) {
            BIamWebhookMonitorTrendResponseVo.Point point = getOrCreatePoint(pointMap, item.getBucketTime());
            if (null == point) {
                continue;
            }
            point.setHttpAttemptCount(nullToZero(item.getAttemptCount()));
            point.setHttpFailureCount(nullToZero(item.getFailureCount()));
            point.setHttpTimeoutCount(nullToZero(item.getTimeoutCount()));
        }
    }

    private BIamWebhookMonitorTrendResponseVo.Point getOrCreatePoint(
            Map<Long, BIamWebhookMonitorTrendResponseVo.Point> pointMap, Long bucketTime) {
        if (null == bucketTime) {
            return null;
        }
        return pointMap.computeIfAbsent(bucketTime, this::newPoint);
    }

    private long nullToZero(Long value) {
        return null == value ? 0L : value;
    }

    private BIamWebhookMonitorTrendResponseVo.Point newPoint(Long bucketTime) {
        BIamWebhookMonitorTrendResponseVo.Point point = new BIamWebhookMonitorTrendResponseVo.Point();
        point.setBucketTime(bucketTime);
        point.setCreatedTaskCount(0L);
        point.setSuccessTaskCount(0L);
        point.setHttpAttemptCount(0L);
        point.setHttpFailureCount(0L);
        point.setHttpTimeoutCount(0L);
        return point;
    }

    /**
     * 按查询区间补齐没有数据的时间桶，保证前端图表 X 轴连续
     */
    private List<BIamWebhookMonitorTrendResponseVo.Point> buildFullPoints(
            Map<Long, BIamWebhookMonitorTrendResponseVo.Point> pointMap,
            long startTime, long endTime, long bucketMillis) {
        List<BIamWebhookMonitorTrendResponseVo.Point> points = new ArrayList<>();
        long bucketTime = startTime - startTime % bucketMillis;
        while (bucketTime <= endTime) {
            points.add(pointMap.getOrDefault(bucketTime, newPoint(bucketTime)));
            bucketTime += bucketMillis;
        }
        return points;
    }

}
