package com.machine.client.iam.biam.webhook;

import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookDeliveryAttemptRecordInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookDeliveryAttemptStatisticsInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookDeliveryAttemptTrendInputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookDeliveryAttemptEndpointStatisticsOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookDeliveryAttemptTrendOutputDto;
import com.machine.sdk.base.config.OpenFeignMinTimeConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name = "machine-iam-service",
        path = "machine-iam-service/server/iam/biam/webhook/delivery_attempt",
        configuration = OpenFeignMinTimeConfig.class)
public interface IBIamWebhookDeliveryAttemptClient {

    /**
     * 记录一次投递执行结果，并同步推进所属投递任务的状态
     */
    @PostMapping("record")
    int record(@RequestBody @Validated BIamWebhookDeliveryAttemptRecordInputDto inputDto);

    @PostMapping("trend")
    List<BIamWebhookDeliveryAttemptTrendOutputDto> trend(@RequestBody @Validated BIamWebhookDeliveryAttemptTrendInputDto inputDto);

    @PostMapping("statistics_by_endpoint_id_set")
    List<BIamWebhookDeliveryAttemptEndpointStatisticsOutputDto> statisticsByEndpointIdSet(
            @RequestBody @Validated BIamWebhookDeliveryAttemptStatisticsInputDto inputDto);

}
