package com.machine.app.iam.biam.webhook.business.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import com.machine.app.iam.biam.webhook.business.IBIamWebhookDeliveryTaskBusiness;
import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookDeliveryTaskBatchRetryRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookDeliveryTaskPageQueryRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.response.BIamWebhookDeliveryTaskDetailResponseVo;
import com.machine.app.iam.biam.webhook.controller.vo.response.BIamWebhookDeliveryTaskListResponseVo;
import com.machine.client.iam.biam.user.IBIamUserClient;
import com.machine.client.iam.biam.user.dto.output.BIamUserDetailOutputDto;
import com.machine.client.iam.biam.webhook.IBIamWebhookDeliveryTaskClient;
import com.machine.client.iam.biam.webhook.IBIamWebhookEndpointClient;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookDeliveryTaskBatchRetryInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookDeliveryTaskPageQueryInputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookDeliveryTaskDetailOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookDeliveryTaskListOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEndpointSimpleOutputDto;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.request.IdSetRequest;
import com.machine.sdk.base.model.response.PageResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Component
public class BIamWebhookDeliveryTaskBusinessImpl implements IBIamWebhookDeliveryTaskBusiness {

    @Autowired
    private IBIamWebhookDeliveryTaskClient webhookDeliveryTaskClient;

    @Autowired
    private IBIamWebhookEndpointClient webhookEndpointClient;

    @Autowired
    private IBIamUserClient userClient;

    @Override
    public BIamWebhookDeliveryTaskDetailResponseVo detail(IdRequest request) {
        BIamWebhookDeliveryTaskDetailOutputDto outputDto = webhookDeliveryTaskClient.detail(request);
        if (null == outputDto) {
            return null;
        }

        BIamWebhookDeliveryTaskDetailResponseVo responseVo =
                JSONUtil.toBean(JSONUtil.toJsonStr(outputDto), BIamWebhookDeliveryTaskDetailResponseVo.class);
        if (CollectionUtil.isEmpty(responseVo.getAttemptList())) {
            responseVo.setAttemptList(Collections.emptyList());
        }

        // 填充接收端名称
        Set<String> endpointIdSet = new HashSet<>();
        endpointIdSet.add(outputDto.getWebhookEndpointId());
        BIamWebhookEndpointSimpleOutputDto endpoint =
                endpointMap(endpointIdSet).get(responseVo.getWebhookEndpointId());
        if (null != endpoint) {
            responseVo.setWebhookEndpointName(endpoint.getName());
        }

        // 填充创建人、操作人姓名
        Map<String, BIamUserDetailOutputDto> userDetailMap =
                userDetailMap(buildUserIdSet(outputDto.getCreateBy(), outputDto.getUpdateBy()));
        BIamUserDetailOutputDto createUser = userDetailMap.get(responseVo.getCreateBy());
        if (null != createUser) {
            responseVo.setCreateName(createUser.getName());
        }
        BIamUserDetailOutputDto updateUser = userDetailMap.get(responseVo.getUpdateBy());
        if (null != updateUser) {
            responseVo.setUpdateName(updateUser.getName());
        }
        return responseVo;
    }

    @Override
    public PageResponse<BIamWebhookDeliveryTaskListResponseVo> pageExpand(BIamWebhookDeliveryTaskPageQueryRequestVo query) {
        BIamWebhookDeliveryTaskPageQueryInputDto inputDto =
                JSONUtil.toBean(JSONUtil.toJsonStr(query), BIamWebhookDeliveryTaskPageQueryInputDto.class);

        PageResponse<BIamWebhookDeliveryTaskListOutputDto> pageOutputDto =
                webhookDeliveryTaskClient.selectPage(inputDto);
        if (null == pageOutputDto) {
            return new PageResponse<>(inputDto.getCurrent(), inputDto.getSize(), 0L);
        }
        if (CollectionUtil.isEmpty(pageOutputDto.getRecords())) {
            return new PageResponse<>(
                    pageOutputDto.getCurrent(),
                    pageOutputDto.getSize(),
                    pageOutputDto.getTotal());
        }

        PageResponse<BIamWebhookDeliveryTaskListResponseVo> pageResponse = new PageResponse<>(
                pageOutputDto.getCurrent(),
                pageOutputDto.getSize(),
                pageOutputDto.getTotal(),
                JSONUtil.toList(JSONUtil.toJsonStr(pageOutputDto.getRecords()),
                        BIamWebhookDeliveryTaskListResponseVo.class));

        { // 填充接收端名称
            Set<String> endpointIdSet = pageResponse.getRecords().stream()
                    .map(BIamWebhookDeliveryTaskListResponseVo::getWebhookEndpointId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
            Map<String, BIamWebhookEndpointSimpleOutputDto> endpointMap = endpointMap(endpointIdSet);
            for (BIamWebhookDeliveryTaskListResponseVo vo : pageResponse.getRecords()) {
                BIamWebhookEndpointSimpleOutputDto endpoint = endpointMap.get(vo.getWebhookEndpointId());
                if (null != endpoint) {
                    vo.setWebhookEndpointName(endpoint.getName());
                }
            }
        }

        { // 填充创建人、操作人姓名
            Set<String> userIdSet = new HashSet<>();
            for (BIamWebhookDeliveryTaskListResponseVo vo : pageResponse.getRecords()) {
                userIdSet.addAll(buildUserIdSet(vo.getCreateBy(), vo.getUpdateBy()));
            }
            Map<String, BIamUserDetailOutputDto> userDetailMap = userDetailMap(userIdSet);
            for (BIamWebhookDeliveryTaskListResponseVo vo : pageResponse.getRecords()) {
                BIamUserDetailOutputDto createUser = userDetailMap.get(vo.getCreateBy());
                if (null != createUser) {
                    vo.setCreateName(createUser.getName());
                }
                BIamUserDetailOutputDto updateUser = userDetailMap.get(vo.getUpdateBy());
                if (null != updateUser) {
                    vo.setUpdateName(updateUser.getName());
                }
            }
        }

        return pageResponse;
    }

    @Override
    public void retry(IdRequest request) {
        webhookDeliveryTaskClient.retry(request);
    }

    @Override
    public int batchRetry(BIamWebhookDeliveryTaskBatchRetryRequestVo request) {
        BIamWebhookDeliveryTaskBatchRetryInputDto inputDto =
                JSONUtil.toBean(JSONUtil.toJsonStr(request), BIamWebhookDeliveryTaskBatchRetryInputDto.class);
        return webhookDeliveryTaskClient.batchRetry(inputDto);
    }

    @Override
    public void cancel(IdRequest request) {
        webhookDeliveryTaskClient.cancel(request);
    }

    private Map<String, BIamWebhookEndpointSimpleOutputDto> endpointMap(Set<String> endpointIdSet) {
        endpointIdSet.remove(null);
        if (CollectionUtil.isEmpty(endpointIdSet)) {
            return Collections.emptyMap();
        }
        return webhookEndpointClient.mapByIdSet(new IdSetRequest(endpointIdSet));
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
