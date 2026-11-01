package com.machine.app.iam.biam.webhook.business.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import com.machine.app.iam.biam.webhook.business.IBIamWebhookEndpointBusiness;
import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookEndpointCreateRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookEndpointPageQueryRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookEndpointUpdatePauseRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookEndpointUpdateRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookEndpointUpdateStatusRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookEndpointUpdateSubscriptionRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.response.BIamWebhookEndpointDetailResponseVo;
import com.machine.app.iam.biam.webhook.controller.vo.response.BIamWebhookEndpointListResponseVo;
import com.machine.client.iam.biam.user.IBIamUserClient;
import com.machine.client.iam.biam.user.dto.output.BIamUserDetailOutputDto;
import com.machine.client.iam.biam.webhook.IBIamWebhookEndpointClient;
import com.machine.client.iam.biam.webhook.IBIamWebhookEventClient;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEndpointCreateInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEndpointPageQueryInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEndpointUpdateInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEndpointUpdatePauseInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEndpointUpdateStatusInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEndpointUpdateSubscriptionInputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEndpointDetailOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEndpointListOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEndpointSubscriptionOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEventSimpleOutputDto;
import com.machine.sdk.base.model.dto.biam.identity.BIamOAuth2RegisteredClientDto;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.request.IdSetRequest;
import com.machine.sdk.base.model.response.PageResponse;
import com.machine.starter.redis.caffeine.CaffeineCacheRegisteredClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Component
public class BIamWebhookEndpointBusinessImpl implements IBIamWebhookEndpointBusiness {

    @Autowired
    private IBIamWebhookEndpointClient webhookEndpointClient;

    @Autowired
    private IBIamWebhookEventClient webhookEventClient;

    @Autowired
    private IBIamUserClient userClient;

    @Autowired
    private CaffeineCacheRegisteredClient caffeineCacheRegisteredClient;

    @Override
    public String create(BIamWebhookEndpointCreateRequestVo request) {
        request.setName(request.getName().trim());

        BIamWebhookEndpointCreateInputDto inputDto =
                JSONUtil.toBean(JSONUtil.toJsonStr(request), BIamWebhookEndpointCreateInputDto.class);
        return webhookEndpointClient.create(inputDto);
    }

    @Override
    public void delete(IdRequest request) {
        webhookEndpointClient.delete(request);
    }

    @Override
    public void update(BIamWebhookEndpointUpdateRequestVo request) {
        request.setName(request.getName().trim());

        BIamWebhookEndpointUpdateInputDto inputDto =
                JSONUtil.toBean(JSONUtil.toJsonStr(request), BIamWebhookEndpointUpdateInputDto.class);
        webhookEndpointClient.update(inputDto);
    }

    @Override
    public void updateStatus(BIamWebhookEndpointUpdateStatusRequestVo request) {
        BIamWebhookEndpointUpdateStatusInputDto inputDto =
                JSONUtil.toBean(JSONUtil.toJsonStr(request), BIamWebhookEndpointUpdateStatusInputDto.class);
        webhookEndpointClient.updateStatus(inputDto);
    }

    @Override
    public void updatePause(BIamWebhookEndpointUpdatePauseRequestVo request) {
        BIamWebhookEndpointUpdatePauseInputDto inputDto =
                JSONUtil.toBean(JSONUtil.toJsonStr(request), BIamWebhookEndpointUpdatePauseInputDto.class);
        webhookEndpointClient.updatePause(inputDto);
    }

    @Override
    public void updateSubscription(BIamWebhookEndpointUpdateSubscriptionRequestVo request) {
        BIamWebhookEndpointUpdateSubscriptionInputDto inputDto =
                JSONUtil.toBean(JSONUtil.toJsonStr(request), BIamWebhookEndpointUpdateSubscriptionInputDto.class);
        webhookEndpointClient.updateSubscription(inputDto);
    }

    @Override
    public BIamWebhookEndpointDetailResponseVo detail(IdRequest request) {
        BIamWebhookEndpointDetailOutputDto outputDto = webhookEndpointClient.detail(request);
        if (null == outputDto) {
            return null;
        }

        BIamWebhookEndpointDetailResponseVo responseVo =
                JSONUtil.toBean(JSONUtil.toJsonStr(outputDto), BIamWebhookEndpointDetailResponseVo.class);

        // 订阅关系：订阅分类id集合 + 关联事件（编码、名称、动作）
        BIamWebhookEndpointSubscriptionOutputDto subscriptionOutputDto =
                webhookEndpointClient.detailSubscription(request);
        if (null == subscriptionOutputDto) {
            responseVo.setCategoryIdSet(Collections.emptySet());
            responseVo.setEventSubscriptions(Collections.emptyList());
        } else {
            responseVo.setCategoryIdSet(subscriptionOutputDto.getCategoryIdSet());
            responseVo.setEventSubscriptions(buildEventSubscriptionList(subscriptionOutputDto.getEventSubscriptions()));
        }

        Map<String, BIamUserDetailOutputDto> userDetailMap =
                userDetailMap(buildUserIdSet(outputDto.getCreateBy(), outputDto.getUpdateBy()));
        BIamUserDetailOutputDto createUser = userDetailMap.get(responseVo.getCreateBy());
        if (createUser != null) {
            responseVo.setCreateName(createUser.getName());
        }
        BIamUserDetailOutputDto updateUser = userDetailMap.get(responseVo.getUpdateBy());
        if (updateUser != null) {
            responseVo.setUpdateName(updateUser.getName());
        }
        return responseVo;
    }

    @Override
    public PageResponse<BIamWebhookEndpointListResponseVo> pageExpand(BIamWebhookEndpointPageQueryRequestVo query) {
        BIamWebhookEndpointPageQueryInputDto inputDto =
                JSONUtil.toBean(JSONUtil.toJsonStr(query), BIamWebhookEndpointPageQueryInputDto.class);

        PageResponse<BIamWebhookEndpointListOutputDto> pageOutputDto = webhookEndpointClient.selectPage(inputDto);
        if (null == pageOutputDto) {
            return new PageResponse<>(inputDto.getCurrent(), inputDto.getSize(), 0L);
        }
        if (CollectionUtil.isEmpty(pageOutputDto.getRecords())) {
            return new PageResponse<>(
                    pageOutputDto.getCurrent(),
                    pageOutputDto.getSize(),
                    pageOutputDto.getTotal());
        }

        PageResponse<BIamWebhookEndpointListResponseVo> pageResponse = new PageResponse<>(
                pageOutputDto.getCurrent(),
                pageOutputDto.getSize(),
                pageOutputDto.getTotal(),
                JSONUtil.toList(JSONUtil.toJsonStr(pageOutputDto.getRecords()),
                        BIamWebhookEndpointListResponseVo.class));

        { // 填充用户信息
            Set<String> userIdSet = new HashSet<>();
            for (BIamWebhookEndpointListResponseVo vo : pageResponse.getRecords()) {
                userIdSet.addAll(buildUserIdSet(vo.getCreateBy(), vo.getUpdateBy()));
            }
            Map<String, BIamUserDetailOutputDto> userDetailMap = userDetailMap(userIdSet);
            for (BIamWebhookEndpointListResponseVo vo : pageResponse.getRecords()) {
                BIamUserDetailOutputDto createUser = userDetailMap.get(vo.getCreateBy());
                if (createUser != null) {
                    vo.setCreateName(createUser.getName());
                }
                BIamUserDetailOutputDto updateUser = userDetailMap.get(vo.getUpdateBy());
                if (updateUser != null) {
                    vo.setUpdateName(updateUser.getName());
                }
            }
        }

        // 填充关联客户端名称
        for (BIamWebhookEndpointListResponseVo vo : pageResponse.getRecords()) {
            BIamOAuth2RegisteredClientDto client = caffeineCacheRegisteredClient.getByClientId(vo.getClientId());
            if (client != null) {
                vo.setClientName(client.getClientName());
            }
        }

        return pageResponse;
    }

    /**
     * 订阅事件补充事件编码、事件名称
     */
    private List<BIamWebhookEndpointDetailResponseVo.EventSubscription> buildEventSubscriptionList(
            List<BIamWebhookEndpointSubscriptionOutputDto.EventSubscription> subscriptionList) {
        if (CollectionUtil.isEmpty(subscriptionList)) {
            return Collections.emptyList();
        }

        Set<String> eventIdSet = subscriptionList.stream()
                .map(BIamWebhookEndpointSubscriptionOutputDto.EventSubscription::getEventId)
                .collect(Collectors.toSet());
        Map<String, BIamWebhookEventSimpleOutputDto> eventMap =
                webhookEventClient.mapByIdSet(new IdSetRequest(eventIdSet));

        List<BIamWebhookEndpointDetailResponseVo.EventSubscription> eventSubscriptionList = new ArrayList<>();
        for (BIamWebhookEndpointSubscriptionOutputDto.EventSubscription subscription : subscriptionList) {
            BIamWebhookEndpointDetailResponseVo.EventSubscription eventSubscription =
                    new BIamWebhookEndpointDetailResponseVo.EventSubscription();
            eventSubscription.setEventId(subscription.getEventId());
            eventSubscription.setAction(subscription.getAction());

            BIamWebhookEventSimpleOutputDto event = null == eventMap ? null : eventMap.get(subscription.getEventId());
            if (null != event) {
                eventSubscription.setCode(event.getCode());
                eventSubscription.setName(event.getName());
            }
            eventSubscriptionList.add(eventSubscription);
        }
        return eventSubscriptionList;
    }

    private Set<String> buildUserIdSet(String... userIdArray) {
        Set<String> userIdSet = new HashSet<>();
        for (String userId : userIdArray) {
            if (userId != null) {
                userIdSet.add(userId);
            }
        }
        return userIdSet;
    }

    private Map<String, BIamUserDetailOutputDto> userDetailMap(Set<String> userIdSet) {
        if (CollectionUtil.isEmpty(userIdSet)) {
            return Collections.emptyMap();
        }
        return userClient.mapByIdSet(new IdSetRequest(userIdSet));
    }
}
