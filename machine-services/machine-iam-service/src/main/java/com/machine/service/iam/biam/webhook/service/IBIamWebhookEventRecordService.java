package com.machine.service.iam.biam.webhook.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEventRecordCreateInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEventRecordPageQueryInputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEventRecordListOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEventRecordOutputDto;
import com.machine.sdk.base.model.request.IdRequest;

public interface IBIamWebhookEventRecordService {

    /**
     * 记录事件事实快照，eventKey 幂等
     */
    String create(BIamWebhookEventRecordCreateInputDto inputDto);

    BIamWebhookEventRecordOutputDto detail(IdRequest request);

    Page<BIamWebhookEventRecordListOutputDto> selectPage(BIamWebhookEventRecordPageQueryInputDto inputDto);

}