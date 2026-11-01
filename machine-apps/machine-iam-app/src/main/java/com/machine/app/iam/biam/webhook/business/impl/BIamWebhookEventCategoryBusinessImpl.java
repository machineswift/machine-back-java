package com.machine.app.iam.biam.webhook.business.impl;

import cn.hutool.json.JSONUtil;
import com.machine.app.iam.biam.webhook.business.IBIamWebhookEventCategoryBusiness;
import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookEventCategoryCreateRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookEventCategoryUpdateParentRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookEventCategoryUpdateRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.response.BIamWebhookEventCategoryDetailResponseVo;
import com.machine.app.iam.biam.webhook.controller.vo.response.BIamWebhookEventCategorySimpleTreeResponseVo;
import com.machine.client.iam.biam.user.IBIamUserClient;
import com.machine.client.iam.biam.user.dto.output.BIamUserDetailOutputDto;
import com.machine.client.iam.biam.webhook.IBIamWebhookEventCategoryClient;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEventCategoryCreateInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEventCategoryUpdateInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEventCategoryUpdateParentInputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEventCategoryDetailOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEventCategoryTreeSimpleOutputDto;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.request.IdSetRequest;
import com.machine.starter.redis.cache.biam.RedisBIamWebhookEventCategoryCache;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Slf4j
@Component
public class BIamWebhookEventCategoryBusinessImpl implements IBIamWebhookEventCategoryBusiness {

    @Autowired
    private RedisBIamWebhookEventCategoryCache webhookEventCategoryCache;

    @Autowired
    private IBIamWebhookEventCategoryClient webhookEventCategoryClient;

    @Autowired
    private IBIamUserClient userClient;

    @Override
    public String create(BIamWebhookEventCategoryCreateRequestVo request) {
        request.setName(request.getName().trim());

        BIamWebhookEventCategoryCreateInputDto inputDto =
                JSONUtil.toBean(JSONUtil.toJsonStr(request), BIamWebhookEventCategoryCreateInputDto.class);
        return webhookEventCategoryClient.create(inputDto);
    }

    @Override
    public void delete(IdRequest request) {
        webhookEventCategoryClient.delete(request);
    }

    @Override
    public void update(BIamWebhookEventCategoryUpdateRequestVo request) {
        request.setName(request.getName().trim());

        BIamWebhookEventCategoryUpdateInputDto inputDto =
                JSONUtil.toBean(JSONUtil.toJsonStr(request), BIamWebhookEventCategoryUpdateInputDto.class);
        webhookEventCategoryClient.update(inputDto);
    }

    @Override
    public void updateParent(BIamWebhookEventCategoryUpdateParentRequestVo request) {
        BIamWebhookEventCategoryUpdateParentInputDto inputDto =
                JSONUtil.toBean(JSONUtil.toJsonStr(request), BIamWebhookEventCategoryUpdateParentInputDto.class);
        webhookEventCategoryClient.updateParent(inputDto);
    }

    @Override
    public BIamWebhookEventCategoryDetailResponseVo detail(IdRequest request) {
        BIamWebhookEventCategoryDetailOutputDto outputDto = webhookEventCategoryClient.detail(request);
        if (null == outputDto) {
            return null;
        }

        BIamWebhookEventCategoryDetailResponseVo responseVo =
                JSONUtil.toBean(JSONUtil.toJsonStr(outputDto), BIamWebhookEventCategoryDetailResponseVo.class);
        Set<String> userIdSet = new HashSet<>();
        if (outputDto.getCreateBy() != null) {
            userIdSet.add(outputDto.getCreateBy());
        }
        if (outputDto.getUpdateBy() != null) {
            userIdSet.add(outputDto.getUpdateBy());
        }
        if (!userIdSet.isEmpty()) {
            Map<String, BIamUserDetailOutputDto> userMap = userClient.mapByIdSet(new IdSetRequest(userIdSet));
            BIamUserDetailOutputDto createUser = userMap.get(responseVo.getCreateBy());
            BIamUserDetailOutputDto updateUser = userMap.get(responseVo.getUpdateBy());
            if (createUser != null) {
                responseVo.setCreateName(createUser.getName());
            }
            if (updateUser != null) {
                responseVo.setUpdateName(updateUser.getName());
            }
        }
        return responseVo;
    }

    @Override
    public BIamWebhookEventCategorySimpleTreeResponseVo treeAllSimple() {
        BIamWebhookEventCategoryTreeSimpleOutputDto tree = webhookEventCategoryCache.treeAllSimple();
        return JSONUtil.toBean(JSONUtil.toJsonStr(tree), BIamWebhookEventCategorySimpleTreeResponseVo.class);
    }
}
