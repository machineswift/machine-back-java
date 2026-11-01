package com.machine.service.iam.biam.webhook.server;

import cn.hutool.json.JSONUtil;
import com.machine.client.iam.biam.webhook.IBIamWebhookDeliveryAttemptClient;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookDeliveryAttemptRecordInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookDeliveryAttemptStatisticsInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookDeliveryAttemptTrendInputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookDeliveryAttemptEndpointStatisticsOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookDeliveryAttemptTrendOutputDto;
import com.machine.service.iam.biam.webhook.service.IBIamWebhookDeliveryAttemptService;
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
@RequestMapping("server/iam/biam/webhook/delivery_attempt")
public class BIamWebhookDeliveryAttemptServer implements IBIamWebhookDeliveryAttemptClient {

    @Autowired
    private IBIamWebhookDeliveryAttemptService webhookDeliveryAttemptService;

    @Override
    @PostMapping("record")
    public int record(@RequestBody @Validated BIamWebhookDeliveryAttemptRecordInputDto inputDto) {
        return webhookDeliveryAttemptService.record(inputDto);
    }

    @Override
    @PostMapping("trend")
    public List<BIamWebhookDeliveryAttemptTrendOutputDto> trend(
            @RequestBody @Validated BIamWebhookDeliveryAttemptTrendInputDto inputDto) {
        log.info("统计Webhook投递执行趋势，inputDto={}", JSONUtil.toJsonStr(inputDto));
        return webhookDeliveryAttemptService.trend(inputDto);
    }

    @Override
    @PostMapping("statistics_by_endpoint_id_set")
    public List<BIamWebhookDeliveryAttemptEndpointStatisticsOutputDto> statisticsByEndpointIdSet(
            @RequestBody @Validated BIamWebhookDeliveryAttemptStatisticsInputDto inputDto) {
        return webhookDeliveryAttemptService.statisticsByEndpointIdSet(inputDto);
    }

}
