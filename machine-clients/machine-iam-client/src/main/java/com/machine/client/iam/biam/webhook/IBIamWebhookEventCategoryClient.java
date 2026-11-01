package com.machine.client.iam.biam.webhook;

import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEventCategoryCreateInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEventCategoryUpdateInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEventCategoryUpdateParentInputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEventCategoryDetailOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEventCategoryTreeSimpleOutputDto;
import com.machine.sdk.base.config.OpenFeignMinTimeConfig;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.tool.Tuples;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "machine-iam-service",
        path = "machine-iam-service/server/iam/biam/webhook/event_category",
        configuration = OpenFeignMinTimeConfig.class)
public interface IBIamWebhookEventCategoryClient {

    @PostMapping("create")
    String create(@RequestBody @Validated BIamWebhookEventCategoryCreateInputDto inputDto);

    @PostMapping("delete")
    int delete(@RequestBody @Validated IdRequest request);

    @PostMapping("update")
    int update(@RequestBody @Validated BIamWebhookEventCategoryUpdateInputDto inputDto);

    @PostMapping("updateParent")
    int updateParent(@RequestBody @Validated BIamWebhookEventCategoryUpdateParentInputDto inputDto);

    @PostMapping("detail")
    BIamWebhookEventCategoryDetailOutputDto detail(@RequestBody @Validated IdRequest request);

    @GetMapping("tree_all_simple")
    Tuples.Tuple2<String, BIamWebhookEventCategoryTreeSimpleOutputDto> treeAllSimple();

}
