package com.machine.service.iam.biam.webhook.dao.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEventRecordPageQueryInputDto;
import com.machine.service.iam.biam.webhook.dao.IBIamWebhookEventRecordDao;
import com.machine.service.iam.biam.webhook.dao.mapper.BIamWebhookEventRecordMapper;
import com.machine.service.iam.biam.webhook.dao.mapper.entity.BIamWebhookEventRecordEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

@Repository
public class BIamWebhookEventRecordDaoImpl implements IBIamWebhookEventRecordDao {

    @Autowired
    private BIamWebhookEventRecordMapper webhookEventRecordMapper;

    @Override
    public String insert(BIamWebhookEventRecordEntity entity) {
        webhookEventRecordMapper.insert(entity);
        return entity.getId();
    }

    @Override
    public BIamWebhookEventRecordEntity getById(String id) {
        if (StrUtil.isEmpty(id)) {
            return null;
        }
        return webhookEventRecordMapper.selectById(id);
    }

    @Override
    public BIamWebhookEventRecordEntity getByEventKey(String eventKey) {
        if (StrUtil.isEmpty(eventKey)) {
            return null;
        }

        LambdaQueryWrapper<BIamWebhookEventRecordEntity> wrapper =
                new LambdaQueryWrapper<BIamWebhookEventRecordEntity>()
                        .eq(BIamWebhookEventRecordEntity::getEventKey, eventKey);
        return webhookEventRecordMapper.selectOne(wrapper);
    }

    @Override
    public Page<BIamWebhookEventRecordEntity> selectPage(BIamWebhookEventRecordPageQueryInputDto inputDto) {
        IPage<BIamWebhookEventRecordEntity> page = new Page<>(inputDto.getCurrent(), inputDto.getSize());
        return webhookEventRecordMapper.selectPage(inputDto, page);
    }
}
