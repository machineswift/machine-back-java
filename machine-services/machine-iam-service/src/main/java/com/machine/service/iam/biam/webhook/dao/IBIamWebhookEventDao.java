package com.machine.service.iam.biam.webhook.dao;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEventPageQueryInputDto;
import com.machine.service.iam.biam.webhook.dao.mapper.entity.BIamWebhookEventEntity;

import java.util.List;
import java.util.Set;

public interface IBIamWebhookEventDao {

    String insert(BIamWebhookEventEntity entity);

    int delete(String id);

    int update(BIamWebhookEventEntity entity);

    long countByIdSet(Set<String> idSet);

    long countByCode(String code);

    /**
     * 投递任务已改为按事件编码冗余，删除校验也按事件编码统计
     */
    long countDeliveryTaskByEventCode(String eventCode);

    BIamWebhookEventEntity getById(String id);

    boolean existsByCategoryId(String categoryId);

    List<BIamWebhookEventEntity> listSimpleByIdSet(Set<String> idSet);

    /**
     * 按分类id集合批量查询启用状态的事件（id、分类id、编码、名称）
     */
    List<BIamWebhookEventEntity> listEnabledSimpleByCategoryIdSet(Set<String> categoryIdSet);

    /**
     * 批量查询启用状态的事件（id、编码、名称）
     */
    List<BIamWebhookEventEntity> listEnabledSimpleByIdSet(Set<String> idSet);

    Page<BIamWebhookEventEntity> selectPage(BIamWebhookEventPageQueryInputDto inputDto);
}
