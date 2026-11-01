package com.machine.service.iam.biam.webhook.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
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
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.request.IdSetRequest;

import java.util.List;
import java.util.Map;

public interface IBIamWebhookEndpointService {

    String create(BIamWebhookEndpointCreateInputDto inputDto);

    int delete(IdRequest request);

    int update(BIamWebhookEndpointUpdateInputDto inputDto);

    int updateStatus(BIamWebhookEndpointUpdateStatusInputDto inputDto);

    int updatePause(BIamWebhookEndpointUpdatePauseInputDto inputDto);

    void updateSubscription(BIamWebhookEndpointUpdateSubscriptionInputDto inputDto);

    BIamWebhookEndpointDetailOutputDto detail(IdRequest request);

    /**
     * 接收端缓存数据：包含签名密钥与订阅关系（服务间内部调用）
     */
    BIamWebhookEndpointCacheOutputDto detailCache(IdRequest request);

    BIamWebhookEndpointSubscriptionOutputDto detailSubscription(IdRequest request);

    Map<String, BIamWebhookEndpointSimpleOutputDto> mapByIdSet(IdSetRequest request);

    Page<BIamWebhookEndpointListOutputDto> selectPage(BIamWebhookEndpointPageQueryInputDto inputDto);

    BIamWebhookEndpointStatusCountOutputDto statusCount();

    /**
     * 全部可投递接收端ID（启用且未暂停）
     */
    List<String> listDeliveryEndpointId();
}
