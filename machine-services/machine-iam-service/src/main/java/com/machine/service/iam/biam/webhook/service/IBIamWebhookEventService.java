package com.machine.service.iam.biam.webhook.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEventCreateInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEventPageQueryInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEventUpdateInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEventUpdateStatusInputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEventDetailOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEventListOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEventSimpleOutputDto;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.request.IdSetRequest;

import java.util.Map;

public interface IBIamWebhookEventService {

    String create(BIamWebhookEventCreateInputDto inputDto);

    int delete(IdRequest request);

    int update(BIamWebhookEventUpdateInputDto inputDto);

    int updateStatus(BIamWebhookEventUpdateStatusInputDto inputDto);

    BIamWebhookEventDetailOutputDto detail(IdRequest request);

    Map<String, BIamWebhookEventSimpleOutputDto> mapByIdSet(IdSetRequest request);

    Page<BIamWebhookEventListOutputDto> selectPage(BIamWebhookEventPageQueryInputDto inputDto);
}
