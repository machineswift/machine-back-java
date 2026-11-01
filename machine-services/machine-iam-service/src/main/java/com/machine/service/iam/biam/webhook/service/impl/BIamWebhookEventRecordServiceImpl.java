package com.machine.service.iam.biam.webhook.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEventRecordCreateInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEventRecordPageQueryInputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEventRecordListOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEventRecordOutputDto;
import com.machine.sdk.base.exception.biam.BIamBusinessException;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.service.iam.biam.webhook.dao.IBIamWebhookEventRecordDao;
import com.machine.service.iam.biam.webhook.dao.mapper.entity.BIamWebhookEventRecordEntity;
import com.machine.service.iam.biam.webhook.service.IBIamWebhookEventRecordService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

/**
 * Webhook 事件记录
 */
@Slf4j
@Service
public class BIamWebhookEventRecordServiceImpl implements IBIamWebhookEventRecordService {

    @Autowired
    private IBIamWebhookEventRecordDao webhookEventRecordDao;

    @Override
    public String create(BIamWebhookEventRecordCreateInputDto inputDto) {
        BIamWebhookEventRecordEntity existingEntity = webhookEventRecordDao.getByEventKey(inputDto.getEventKey());
        if (null != existingEntity) {
            return existingEntity.getId();
        }

        BIamWebhookEventRecordEntity entity = new BIamWebhookEventRecordEntity();
        entity.setEventCode(inputDto.getEventCode());
        entity.setEventKey(inputDto.getEventKey());
        entity.setMessageId(inputDto.getMessageId());
        entity.setTraceId(inputDto.getTraceId());
        entity.setEventTime(inputDto.getEventTime());
        entity.setPayload(inputDto.getPayload());
        try {
            return webhookEventRecordDao.insert(entity);
        } catch (DuplicateKeyException e) {
            // 并发重复消费，唯一键兜底后返回已存在的记录
            BIamWebhookEventRecordEntity duplicateEntity =
                    webhookEventRecordDao.getByEventKey(inputDto.getEventKey());
            if (null != duplicateEntity) {
                return duplicateEntity.getId();
            }
            throw e;
        }
    }

    @Override
    public BIamWebhookEventRecordOutputDto detail(IdRequest request) {
        BIamWebhookEventRecordEntity entity = webhookEventRecordDao.getById(request.getId());
        if (null == entity) {
            throw new BIamBusinessException("biam.webhookEventRecord.service.detail.notExists",
                    "事件记录不存在");
        }
        return JSONUtil.toBean(JSONUtil.toJsonStr(entity), BIamWebhookEventRecordOutputDto.class);
    }

    @Override
    public Page<BIamWebhookEventRecordListOutputDto> selectPage(BIamWebhookEventRecordPageQueryInputDto inputDto) {
        Page<BIamWebhookEventRecordEntity> page = webhookEventRecordDao.selectPage(inputDto);
        Page<BIamWebhookEventRecordListOutputDto> pageResult =
                new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        if (CollectionUtil.isEmpty(page.getRecords())) {
            return pageResult;
        }
        pageResult.setRecords(JSONUtil.toList(JSONUtil.toJsonStr(page.getRecords()),
                BIamWebhookEventRecordListOutputDto.class));
        return pageResult;
    }
}
