package com.machine.service.iam.biam.webhook.dao;

import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookDeliveryAttemptTrendInputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookDeliveryAttemptEndpointStatisticsOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookDeliveryAttemptTrendOutputDto;
import com.machine.sdk.base.envm.biam.webhook.BIamWebhookDeliveryAttemptResultEnum;
import com.machine.service.iam.biam.webhook.dao.mapper.entity.BIamWebhookDeliveryAttemptEntity;

import java.util.List;
import java.util.Set;

public interface IBIamWebhookDeliveryAttemptDao {

    String insert(BIamWebhookDeliveryAttemptEntity entity);

    /**
     * 统计时间窗口内已结束的请求数（SUCCESS、FAILED、TIMEOUT）
     */
    long countFinishedByEndpointId(String webhookEndpointId, long startTime, long endTime);

    /**
     * 统计时间窗口内指定结果的请求数
     */
    long countByEndpointIdAndResult(String webhookEndpointId, long startTime, long endTime,
                                    BIamWebhookDeliveryAttemptResultEnum result);

    boolean exists(String deliveryTaskId, Integer attemptNo);

    List<BIamWebhookDeliveryAttemptEntity> listByDeliveryTaskId(String deliveryTaskId);

    /**
     * 按接收端统计时间窗口内已结束请求数、成功数与失败数
     */
    List<BIamWebhookDeliveryAttemptEndpointStatisticsOutputDto> statisticsByEndpointIdSet(Set<String> endpointIdSet,
                                                                                         long startTime,
                                                                                         long endTime);

    /**
     * 按时间桶统计 HTTP 请求次数、失败次数与超时次数
     */
    List<BIamWebhookDeliveryAttemptTrendOutputDto> trend(BIamWebhookDeliveryAttemptTrendInputDto inputDto);

}
