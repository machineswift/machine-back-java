package com.machine.service.iam.biam.webhook.service;

import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEventCategoryCreateInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEventCategoryUpdateInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEventCategoryUpdateParentInputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEventCategoryDetailOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEventCategoryTreeSimpleOutputDto;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.tool.Tuples;

public interface IBIamWebhookEventCategoryService {

    String create(BIamWebhookEventCategoryCreateInputDto inputDto);

    int delete(IdRequest request);

    int update(BIamWebhookEventCategoryUpdateInputDto inputDto);

    int updateParent(BIamWebhookEventCategoryUpdateParentInputDto inputDto);

    BIamWebhookEventCategoryDetailOutputDto detail(IdRequest request);

    Tuples.Tuple2<String, BIamWebhookEventCategoryTreeSimpleOutputDto> treeAllSimple();
}
