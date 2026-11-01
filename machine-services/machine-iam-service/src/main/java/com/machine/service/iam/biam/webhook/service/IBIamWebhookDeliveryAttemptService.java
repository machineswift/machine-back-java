package com.machine.service.iam.biam.webhook.service;

import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookDeliveryAttemptRecordInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookDeliveryAttemptStatisticsInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookDeliveryAttemptTrendInputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookDeliveryAttemptEndpointStatisticsOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookDeliveryAttemptTrendOutputDto;

import java.util.List;

public interface IBIamWebhookDeliveryAttemptService {

    /**
     * 记录一次投递执行结果，并同步推进所属投递任务的状态
     */
    int record(BIamWebhookDeliveryAttemptRecordInputDto inputDto);

    List<BIamWebhookDeliveryAttemptTrendOutputDto> trend(BIamWebhookDeliveryAttemptTrendInputDto inputDto);

    List<BIamWebhookDeliveryAttemptEndpointStatisticsOutputDto> statisticsByEndpointIdSet(
            BIamWebhookDeliveryAttemptStatisticsInputDto inputDto);

}
