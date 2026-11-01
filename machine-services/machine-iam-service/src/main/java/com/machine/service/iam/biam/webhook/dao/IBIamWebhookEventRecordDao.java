package com.machine.service.iam.biam.webhook.dao;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEventRecordPageQueryInputDto;
import com.machine.service.iam.biam.webhook.dao.mapper.entity.BIamWebhookEventRecordEntity;

public interface IBIamWebhookEventRecordDao {

    String insert(BIamWebhookEventRecordEntity entity);

    BIamWebhookEventRecordEntity getById(String id);

    BIamWebhookEventRecordEntity getByEventKey(String eventKey);

    Page<BIamWebhookEventRecordEntity> selectPage(BIamWebhookEventRecordPageQueryInputDto inputDto);

}
