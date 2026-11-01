package com.machine.client.iam.biam.webhook;

import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEventCreateInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEventPageQueryInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEventUpdateInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEventUpdateStatusInputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEventDetailOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEventListOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEventSimpleOutputDto;
import com.machine.sdk.base.config.OpenFeignMinTimeConfig;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.request.IdSetRequest;
import com.machine.sdk.base.model.response.PageResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(name = "machine-iam-service",
        path = "machine-iam-service/server/iam/biam/webhook/event",
        configuration = OpenFeignMinTimeConfig.class)
public interface IBIamWebhookEventClient {

    @PostMapping("create")
    String create(@RequestBody @Validated BIamWebhookEventCreateInputDto inputDto);

    @PostMapping("delete")
    int delete(@RequestBody @Validated IdRequest request);

    @PostMapping("update")
    int update(@RequestBody @Validated BIamWebhookEventUpdateInputDto inputDto);

    @PostMapping("update_status")
    int updateStatus(@RequestBody @Validated BIamWebhookEventUpdateStatusInputDto inputDto);

    @PostMapping("detail")
    BIamWebhookEventDetailOutputDto detail(@RequestBody @Validated IdRequest request);

    @PostMapping("map_by_idSet")
    Map<String, BIamWebhookEventSimpleOutputDto> mapByIdSet(@RequestBody @Validated IdSetRequest request);

    @PostMapping("select_page")
    PageResponse<BIamWebhookEventListOutputDto> selectPage(@RequestBody @Validated BIamWebhookEventPageQueryInputDto inputDto);

}
