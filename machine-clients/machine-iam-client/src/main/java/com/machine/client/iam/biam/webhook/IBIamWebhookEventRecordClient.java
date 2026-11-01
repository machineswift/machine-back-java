package com.machine.client.iam.biam.webhook;

import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEventRecordCreateInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEventRecordPageQueryInputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEventRecordListOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEventRecordOutputDto;
import com.machine.sdk.base.config.OpenFeignMinTimeConfig;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.response.PageResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "machine-iam-service",
        path = "machine-iam-service/server/iam/biam/webhook/event_record",
        configuration = OpenFeignMinTimeConfig.class)
public interface IBIamWebhookEventRecordClient {

    /**
     * 记录事件事实快照，eventKey 幂等：已存在时直接返回已有记录ID
     */
    @PostMapping("create")
    String create(@RequestBody @Validated BIamWebhookEventRecordCreateInputDto inputDto);

    @PostMapping("detail")
    BIamWebhookEventRecordOutputDto detail(@RequestBody @Validated IdRequest request);

    @PostMapping("select_page")
    PageResponse<BIamWebhookEventRecordListOutputDto> selectPage(@RequestBody @Validated BIamWebhookEventRecordPageQueryInputDto inputDto);

}
