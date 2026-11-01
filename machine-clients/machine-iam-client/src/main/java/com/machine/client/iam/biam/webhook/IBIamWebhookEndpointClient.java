package com.machine.client.iam.biam.webhook;

import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEndpointCreateInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEndpointPageQueryInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEndpointUpdateInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEndpointUpdatePauseInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEndpointUpdateStatusInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEndpointUpdateSubscriptionInputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEndpointCacheOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEndpointDetailOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEndpointListOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEndpointSimpleOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEndpointStatusCountOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEndpointSubscriptionOutputDto;
import com.machine.sdk.base.config.OpenFeignMinTimeConfig;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.request.IdSetRequest;
import com.machine.sdk.base.model.response.PageResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Map;

@FeignClient(name = "machine-iam-service",
        path = "machine-iam-service/server/iam/biam/webhook/endpoint",
        configuration = OpenFeignMinTimeConfig.class)
public interface IBIamWebhookEndpointClient {

    @PostMapping("create")
    String create(@RequestBody @Validated BIamWebhookEndpointCreateInputDto inputDto);

    @PostMapping("delete")
    int delete(@RequestBody @Validated IdRequest request);

    @PostMapping("update")
    int update(@RequestBody @Validated BIamWebhookEndpointUpdateInputDto inputDto);

    @PostMapping("update_status")
    int updateStatus(@RequestBody @Validated BIamWebhookEndpointUpdateStatusInputDto inputDto);

    @PostMapping("update_pause")
    int updatePause(@RequestBody @Validated BIamWebhookEndpointUpdatePauseInputDto inputDto);

    @PostMapping("update_subscription")
    void updateSubscription(@RequestBody @Validated BIamWebhookEndpointUpdateSubscriptionInputDto inputDto);

    @PostMapping("detail")
    BIamWebhookEndpointDetailOutputDto detail(@RequestBody @Validated IdRequest request);

    /**
     * 接收端缓存数据：更新时间为版本号，包含签名密钥与订阅关系（服务间内部接口）
     */
    @PostMapping("detail_cache")
    BIamWebhookEndpointCacheOutputDto detailCache(@RequestBody @Validated IdRequest request);

    @PostMapping("detail_subscription")
    BIamWebhookEndpointSubscriptionOutputDto detailSubscription(@RequestBody @Validated IdRequest request);

    @PostMapping("map_by_idSet")
    Map<String, BIamWebhookEndpointSimpleOutputDto> mapByIdSet(@RequestBody @Validated IdSetRequest request);

    @GetMapping("status_count")
    BIamWebhookEndpointStatusCountOutputDto statusCount();

    /**
     * 全部可投递接收端ID（启用且未暂停），供投递侧全量扇出使用
     */
    @PostMapping("list_delivery_endpoint_id")
    List<String> listDeliveryEndpointId();

    @PostMapping("select_page")
    PageResponse<BIamWebhookEndpointListOutputDto> selectPage(@RequestBody @Validated BIamWebhookEndpointPageQueryInputDto inputDto);

}
