package com.machine.app.iam.biam.webhook.business.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import com.machine.app.iam.biam.webhook.business.IBIamWebhookEventBusiness;
import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookEventCreateRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookEventPageQueryRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookEventUpdateRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookEventUpdateStatusRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.response.BIamWebhookEventDetailResponseVo;
import com.machine.app.iam.biam.webhook.controller.vo.response.BIamWebhookEventListResponseVo;
import com.machine.client.iam.biam.user.IBIamUserClient;
import com.machine.client.iam.biam.user.dto.output.BIamUserDetailOutputDto;
import com.machine.client.iam.biam.webhook.IBIamWebhookEventClient;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEventCreateInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEventPageQueryInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEventUpdateInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEventUpdateStatusInputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEventDetailOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEventListOutputDto;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.request.IdSetRequest;
import com.machine.sdk.base.model.response.PageResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Slf4j
@Component
public class BIamWebhookEventBusinessImpl implements IBIamWebhookEventBusiness {

    @Autowired
    private IBIamWebhookEventClient webhookEventClient;

    @Autowired
    private IBIamUserClient userClient;

    @Override
    public String create(BIamWebhookEventCreateRequestVo request) {
        request.setCode(request.getCode().trim());
        request.setName(request.getName().trim());

        BIamWebhookEventCreateInputDto inputDto =
                JSONUtil.toBean(JSONUtil.toJsonStr(request), BIamWebhookEventCreateInputDto.class);
        return webhookEventClient.create(inputDto);
    }

    @Override
    public void delete(IdRequest request) {
        webhookEventClient.delete(request);
    }

    @Override
    public void update(BIamWebhookEventUpdateRequestVo request) {
        request.setCode(request.getCode().trim());
        request.setName(request.getName().trim());

        BIamWebhookEventUpdateInputDto inputDto =
                JSONUtil.toBean(JSONUtil.toJsonStr(request), BIamWebhookEventUpdateInputDto.class);
        webhookEventClient.update(inputDto);
    }

    @Override
    public void updateStatus(BIamWebhookEventUpdateStatusRequestVo request) {
        BIamWebhookEventUpdateStatusInputDto inputDto =
                JSONUtil.toBean(JSONUtil.toJsonStr(request), BIamWebhookEventUpdateStatusInputDto.class);
        webhookEventClient.updateStatus(inputDto);
    }

    @Override
    public BIamWebhookEventDetailResponseVo detail(IdRequest request) {
        BIamWebhookEventDetailOutputDto outputDto = webhookEventClient.detail(request);
        if (null == outputDto) {
            return null;
        }

        BIamWebhookEventDetailResponseVo responseVo =
                JSONUtil.toBean(JSONUtil.toJsonStr(outputDto), BIamWebhookEventDetailResponseVo.class);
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
    public PageResponse<BIamWebhookEventListResponseVo> pageExpand(BIamWebhookEventPageQueryRequestVo query) {
        BIamWebhookEventPageQueryInputDto inputDto =
                JSONUtil.toBean(JSONUtil.toJsonStr(query), BIamWebhookEventPageQueryInputDto.class);

        PageResponse<BIamWebhookEventListOutputDto> pageOutputDto = webhookEventClient.selectPage(inputDto);
        if (null == pageOutputDto) {
            return new PageResponse<>(inputDto.getCurrent(), inputDto.getSize(), 0L);
        }
        if (CollectionUtil.isEmpty(pageOutputDto.getRecords())) {
            return new PageResponse<>(
                    pageOutputDto.getCurrent(),
                    pageOutputDto.getSize(),
                    pageOutputDto.getTotal());
        }

        PageResponse<BIamWebhookEventListResponseVo> pageResponse = new PageResponse<>(
                pageOutputDto.getCurrent(),
                pageOutputDto.getSize(),
                pageOutputDto.getTotal(),
                JSONUtil.toList(JSONUtil.toJsonStr(pageOutputDto.getRecords()),
                        BIamWebhookEventListResponseVo.class));

        Set<String> userIdSet = new HashSet<>();
        for (BIamWebhookEventListResponseVo vo : pageResponse.getRecords()) {
            userIdSet.addAll(buildUserIdSet(vo.getCreateBy(), vo.getUpdateBy()));
        }
        Map<String, BIamUserDetailOutputDto> userDetailMap = userDetailMap(userIdSet);
        for (BIamWebhookEventListResponseVo vo : pageResponse.getRecords()) {
            BIamUserDetailOutputDto createUser = userDetailMap.get(vo.getCreateBy());
            if (createUser != null) {
                vo.setCreateName(createUser.getName());
            }
            BIamUserDetailOutputDto updateUser = userDetailMap.get(vo.getUpdateBy());
            if (updateUser != null) {
                vo.setUpdateName(updateUser.getName());
            }
        }

        return pageResponse;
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
