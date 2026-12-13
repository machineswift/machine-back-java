package com.machine.service.iam.biam.webhook.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEventCreateInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEventPageQueryInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEventUpdateInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEventUpdateStatusInputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEventDetailOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEventListOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEventSimpleOutputDto;
import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.sdk.base.exception.biam.BIamBusinessException;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.request.IdSetRequest;
import com.machine.service.iam.biam.webhook.dao.IBIamWebhookEventCategoryDao;
import com.machine.service.iam.biam.webhook.dao.IBIamWebhookEventDao;
import com.machine.service.iam.biam.webhook.dao.IBIamWebhookEventSubscriptionDao;
import com.machine.service.iam.biam.webhook.dao.mapper.entity.BIamWebhookEventEntity;
import com.machine.service.iam.biam.webhook.service.IBIamWebhookEventService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Webhook 事件
 */
@Slf4j
@Service
public class BIamWebhookEventServiceImpl implements IBIamWebhookEventService {

    @Autowired
    private IBIamWebhookEventDao webhookEventDao;

    @Autowired
    private IBIamWebhookEventCategoryDao webhookEventCategoryDao;

    @Autowired
    private IBIamWebhookEventSubscriptionDao webhookEventSubscriptionDao;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String create(BIamWebhookEventCreateInputDto inputDto) {
        // 验证分类是否存在
        if (webhookEventCategoryDao.countById(inputDto.getCategoryId()) == 0) {
            throw new BIamBusinessException("biam.webhookEvent.service.create.categoryIdNotExists", "事件分类ID不存在");
        }

        // 事件只能挂在叶子分类下
        if (webhookEventCategoryDao.existsByParentId(inputDto.getCategoryId())) {
            throw new BIamBusinessException("biam.webhookEvent.service.create.categoryNotLeaf", "事件只能挂在叶子分类下");
        }

        // 验证事件编码是否重复
        if (webhookEventDao.countByCode(inputDto.getCode()) > 0) {
            throw new BIamBusinessException("biam.webhookEvent.service.create.codeAlreadyExists", "事件编码已经存在");
        }

        BIamWebhookEventEntity entity = new BIamWebhookEventEntity();
        entity.setCategoryId(inputDto.getCategoryId());
        entity.setCode(inputDto.getCode());
        entity.setName(inputDto.getName());
        entity.setStatus(StatusEnum.ENABLE);
        entity.setPayloadSchema(inputDto.getPayloadSchema());
        entity.setSort(inputDto.getSort() == null ? 0L : inputDto.getSort());
        entity.setDescription(inputDto.getDescription());
        return webhookEventDao.insert(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int delete(IdRequest request) {
        BIamWebhookEventEntity entity = webhookEventDao.getById(request.getId());
        if (null == entity) {
            return 0;
        }

        if (StatusEnum.ENABLE == entity.getStatus()) {
            throw new BIamBusinessException("biam.webhookEvent.service.delete.enableStatus", "启用状态不能删除");
        }

        // 存在订阅关系时不允许删除（t_biam_webhook_event_subscription 外键限制）
        if (webhookEventSubscriptionDao.countByEventId(entity.getId()) > 0) {
            throw new BIamBusinessException("biam.webhookEvent.service.delete.hasSubscription",
                    "事件存在订阅关系不能删除");
        }

        // 存在投递任务时不允许删除（投递任务按事件编码冗余，event_id 指向事件记录而非事件定义）
        if (webhookEventDao.countDeliveryTaskByEventCode(entity.getCode()) > 0) {
            throw new BIamBusinessException("biam.webhookEvent.service.delete.hasDeliveryTask",
                    "事件存在投递任务不能删除");
        }

        return webhookEventDao.delete(entity.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int update(BIamWebhookEventUpdateInputDto inputDto) {
        BIamWebhookEventEntity entity = webhookEventDao.getById(inputDto.getId());
        if (null == entity) {
            return 0;
        }

        // 变更分类时，验证目标分类是否存在
        if (!entity.getCategoryId().equals(inputDto.getCategoryId())) {
            if (webhookEventCategoryDao.countById(inputDto.getCategoryId()) == 0) {
                throw new BIamBusinessException("biam.webhookEvent.service.update.categoryIdNotExists", "事件分类ID不存在");
            }

            // 事件只能挂在叶子分类下
            if (webhookEventCategoryDao.existsByParentId(inputDto.getCategoryId())) {
                throw new BIamBusinessException("biam.webhookEvent.service.update.categoryNotLeaf",
                        "事件只能挂在叶子分类下");
            }
        }

        // 变更事件编码时，验证事件编码是否重复
        if (!entity.getCode().equals(inputDto.getCode())
                && webhookEventDao.countByCode(inputDto.getCode()) > 0) {
            throw new BIamBusinessException("biam.webhookEvent.service.update.codeAlreadyExists", "事件编码已经存在");
        }

        BIamWebhookEventEntity updateEntity = new BIamWebhookEventEntity();
        updateEntity.setId(inputDto.getId());
        updateEntity.setCategoryId(inputDto.getCategoryId());
        updateEntity.setCode(inputDto.getCode());
        updateEntity.setName(inputDto.getName());
        updateEntity.setPayloadSchema(inputDto.getPayloadSchema());
        updateEntity.setSort(inputDto.getSort());
        updateEntity.setDescription(inputDto.getDescription());
        return webhookEventDao.update(updateEntity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateStatus(BIamWebhookEventUpdateStatusInputDto inputDto) {
        BIamWebhookEventEntity entity = webhookEventDao.getById(inputDto.getId());
        if (null == entity) {
            return 0;
        }

        BIamWebhookEventEntity updateEntity = new BIamWebhookEventEntity();
        updateEntity.setId(inputDto.getId());
        updateEntity.setStatus(inputDto.getStatus());
        return webhookEventDao.update(updateEntity);
    }

    @Override
    public BIamWebhookEventDetailOutputDto detail(IdRequest request) {
        BIamWebhookEventEntity entity = webhookEventDao.getById(request.getId());
        if (null == entity) {
            return null;
        }
        return JSONUtil.toBean(JSONUtil.toJsonStr(entity), BIamWebhookEventDetailOutputDto.class);
    }

    @Override
    public Map<String, BIamWebhookEventSimpleOutputDto> mapByIdSet(IdSetRequest request) {
        if (null == request || null == request.getIdSet() || request.getIdSet().isEmpty()) {
            return Collections.emptyMap();
        }

        return webhookEventDao.listSimpleByIdSet(request.getIdSet()).stream()
                .collect(Collectors.toMap(BIamWebhookEventEntity::getId,
                        entity -> JSONUtil.toBean(JSONUtil.toJsonStr(entity),
                                BIamWebhookEventSimpleOutputDto.class)));
    }

    @Override
    public Page<BIamWebhookEventListOutputDto> selectPage(BIamWebhookEventPageQueryInputDto inputDto) {
        Page<BIamWebhookEventEntity> page = webhookEventDao.selectPage(inputDto);
        Page<BIamWebhookEventListOutputDto> pageResult =
                new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        if (CollectionUtil.isEmpty(page.getRecords())) {
            return pageResult;
        }

        List<BIamWebhookEventListOutputDto> recordList = JSONUtil.toList(JSONUtil.toJsonStr(page.getRecords()),
                BIamWebhookEventListOutputDto.class);

        // 显式订阅该事件的接收端数量（分类订阅不在此口径内）
        Set<String> eventIdSet = recordList.stream()
                .map(BIamWebhookEventListOutputDto::getId)
                .collect(Collectors.toSet());
        Map<String, Long> subscriberCountMap = webhookEventSubscriptionDao.countSubscribeByEventIdSet(eventIdSet);
        for (BIamWebhookEventListOutputDto record : recordList) {
            record.setSubscriberCount(subscriberCountMap.getOrDefault(record.getId(), 0L));
        }

        pageResult.setRecords(recordList);
        return pageResult;
    }
}
