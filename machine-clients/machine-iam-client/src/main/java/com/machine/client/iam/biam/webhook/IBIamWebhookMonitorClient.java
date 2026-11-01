package com.machine.client.iam.biam.webhook;

import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookMonitorEndpointPageQueryInputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookMonitorEndpointOutputDto;
import com.machine.sdk.base.config.OpenFeignMinTimeConfig;
import com.machine.sdk.base.model.response.PageResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "machine-iam-service",
        path = "machine-iam-service/server/iam/biam/webhook/monitor",
        configuration = OpenFeignMinTimeConfig.class)
public interface IBIamWebhookMonitorClient {

    @PostMapping("select_endpoint_page")
    PageResponse<BIamWebhookMonitorEndpointOutputDto> selectEndpointPage(
            @RequestBody @Validated BIamWebhookMonitorEndpointPageQueryInputDto inputDto);

}
