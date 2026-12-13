package com.machine.service.iam.biam.webhook.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.machine.client.data.leaf.IDataLeaf4IamCodeClient;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEndpointCreateInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEndpointPageQueryInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEndpointUpdateInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEndpointUpdatePauseInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEndpointUpdateStatusInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEndpointUpdateSubscriptionInputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEndpointCacheOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEndpointDetailOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEndpointListOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEndpointSimpleOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEndpointStatusCountOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEndpointSubscriptionOutputDto;
import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.sdk.base.envm.biam.webhook.BIamWebhookSubscriptionActionEnum;
import com.machine.sdk.base.exception.biam.BIamBusinessException;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.request.IdSetRequest;
import com.machine.service.iam.biam.identity.dao.IBIamOauth2RegisteredClientDao;
import com.machine.service.iam.biam.identity.dao.mapper.entity.BIamOauth2RegisteredClientEntity;
import com.machine.service.iam.biam.webhook.dao.IBIamWebhookEndpointDao;
import com.machine.service.iam.biam.webhook.dao.IBIamWebhookEventCategoryDao;
import com.machine.service.iam.biam.webhook.dao.IBIamWebhookEventCategorySubscriptionDao;
import com.machine.service.iam.biam.webhook.dao.IBIamWebhookEventDao;
import com.machine.service.iam.biam.webhook.dao.IBIamWebhookEventSubscriptionDao;
import com.machine.service.iam.biam.webhook.dao.mapper.entity.BIamWebhookEndpointEntity;
import com.machine.service.iam.biam.webhook.dao.mapper.entity.BIamWebhookEventCategoryEntity;
import com.machine.service.iam.biam.webhook.dao.mapper.entity.BIamWebhookEventCategorySubscriptionEntity;
import com.machine.service.iam.biam.webhook.dao.mapper.entity.BIamWebhookEventEntity;
import com.machine.service.iam.biam.webhook.dao.mapper.entity.BIamWebhookEventSubscriptionEntity;
import com.machine.service.iam.biam.webhook.service.IBIamWebhookDeliveryTaskService;
import com.machine.service.iam.biam.webhook.service.IBIamWebhookEndpointService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Webhook 接收端
 */
@Slf4j
@Service
public class BIamWebhookEndpointServiceImpl implements IBIamWebhookEndpointService {

    @Autowired
    private IBIamWebhookEndpointDao webhookEndpointDao;

    @Autowired
    private IBIamOauth2RegisteredClientDao oauth2RegisteredClientDao;

    @Autowired
    private IDataLeaf4IamCodeClient leafClient;

    @Autowired
    private IBIamWebhookEventSubscriptionDao webhookEventSubscriptionDao;

    @Autowired
    private IBIamWebhookEventCategorySubscriptionDao webhookEventCategorySubscriptionDao;

    @Autowired
    private IBIamWebhookEventDao webhookEventDao;

    @Autowired
    private IBIamWebhookEventCategoryDao webhookEventCategoryDao;

    @Autowired
    private IBIamWebhookDeliveryTaskService webhookDeliveryTaskService;

    /**
     * 接收端恢复可投递后单次续投「已暂停」任务的上限
     */
    private static final int PAUSED_REQUEUE_LIMIT = 200;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String create(BIamWebhookEndpointCreateInputDto inputDto) {
        // 验证关联客户端是否存在
        BIamOauth2RegisteredClientEntity client = oauth2RegisteredClientDao.findByClientId(inputDto.getClientId());
        if (null == client) {
            throw new BIamBusinessException("biam.webhookEndpoint.service.create.clientIdNotExists", "关联客户端不存在");
        }

        // 验证接收端名称是否重复
        if (webhookEndpointDao.countByName(inputDto.getName()) > 0) {
            throw new BIamBusinessException("biam.webhookEndpoint.service.create.nameAlreadyExists", "接收端名称已经存在");
        }

        BIamWebhookEndpointEntity entity = new BIamWebhookEndpointEntity();
        // 生成编码
        entity.setCode(leafClient.webhookEndpointCode());
        entity.setName(inputDto.getName());
        entity.setStatus(StatusEnum.ENABLE);
        entity.setPauseFlag(Boolean.FALSE);
        entity.setClientId(client.getClientId());
        entity.setEndpointUrl(inputDto.getEndpointUrl());
        entity.setEndpointSecret(inputDto.getEndpointSecret());
        entity.setRetryPolicy(inputDto.getRetryPolicy());
        entity.setDescription(inputDto.getDescription());
        return webhookEndpointDao.insert(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int delete(IdRequest request) {
        BIamWebhookEndpointEntity entity = webhookEndpointDao.getById(request.getId());
        if (null == entity) {
            return 0;
        }

        if (StatusEnum.ENABLE == entity.getStatus()) {
            throw new BIamBusinessException("biam.webhookEndpoint.service.delete.enableStatus", "启用状态不能删除");
        }

        if (webhookEventSubscriptionDao.countByEndpointId(entity.getId()) > 0
                || webhookEventCategorySubscriptionDao.countByEndpointId(entity.getId()) > 0) {
            throw new BIamBusinessException("biam.webhookEndpoint.service.delete.hasSubscription",
                    "接收端存在订阅关系不能删除");
        }

        return webhookEndpointDao.delete(entity.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int update(BIamWebhookEndpointUpdateInputDto inputDto) {
        BIamWebhookEndpointEntity entity = webhookEndpointDao.getById(inputDto.getId());
        if (null == entity) {
            return 0;
        }

        // 变更客户端时，验证客户端是否存在
        if (!entity.getClientId().equals(inputDto.getClientId())) {
            BIamOauth2RegisteredClientEntity client =
                    oauth2RegisteredClientDao.findByClientId(inputDto.getClientId());
            if (null == client) {
                throw new BIamBusinessException("biam.webhookEndpoint.service.update.clientIdNotExists", "关联客户端不存在");
            }
        }

        // 变更名称时，验证名称是否重复
        if (!entity.getName().equals(inputDto.getName())
                && webhookEndpointDao.countByName(inputDto.getName()) > 0) {
            throw new BIamBusinessException("biam.webhookEndpoint.service.update.nameAlreadyExists", "接收端名称已经存在");
        }

        BIamWebhookEndpointEntity updateEntity = new BIamWebhookEndpointEntity();
        updateEntity.setId(inputDto.getId());
        updateEntity.setName(inputDto.getName());
        updateEntity.setClientId(inputDto.getClientId());
        updateEntity.setEndpointUrl(inputDto.getEndpointUrl());
        if (StrUtil.isNotBlank(inputDto.getEndpointSecret())) {
            updateEntity.setEndpointSecret(inputDto.getEndpointSecret());
        }
        updateEntity.setRetryPolicy(inputDto.getRetryPolicy());
        updateEntity.setDescription(inputDto.getDescription());
        return webhookEndpointDao.update(updateEntity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateStatus(BIamWebhookEndpointUpdateStatusInputDto inputDto) {
        BIamWebhookEndpointEntity entity = webhookEndpointDao.getById(inputDto.getId());
        if (null == entity) {
            return 0;
        }

        BIamWebhookEndpointEntity updateEntity = new BIamWebhookEndpointEntity();
        updateEntity.setId(inputDto.getId());
        updateEntity.setStatus(inputDto.getStatus());
        int result = webhookEndpointDao.update(updateEntity);
        if (result > 0 && StatusEnum.ENABLE == inputDto.getStatus()) {
            requeuePausedTasks(entity.getId());
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updatePause(BIamWebhookEndpointUpdatePauseInputDto inputDto) {
        BIamWebhookEndpointEntity entity = webhookEndpointDao.getById(inputDto.getId());
        if (null == entity) {
            return 0;
        }

        BIamWebhookEndpointEntity updateEntity = new BIamWebhookEndpointEntity();
        updateEntity.setId(inputDto.getId());
        updateEntity.setPauseFlag(inputDto.getPauseFlag());
        int result = webhookEndpointDao.update(updateEntity);
        // 恢复投递时把因暂停中断的任务续投（仅启用且未暂停的接收端才允许）
        if (result > 0 && Boolean.FALSE.equals(inputDto.getPauseFlag()) && StatusEnum.ENABLE == entity.getStatus()) {
            requeuePausedTasks(entity.getId());
        }
        return result;
    }

    /**
     * 接收端恢复可投递后续投「已暂停」任务，失败不影响接收端配置变更本身
     */
    private void requeuePausedTasks(String webhookEndpointId) {
        try {
            int requeued = webhookDeliveryTaskService.requeuePaused(webhookEndpointId, PAUSED_REQUEUE_LIMIT);
            if (requeued > 0) {
                log.info("Webhook接收端恢复可投递，续投已暂停任务，webhookEndpointId={} 数量={}",
                        webhookEndpointId, requeued);
            }
        } catch (Exception e) {
            log.error("Webhook接收端恢复可投递续投任务失败，webhookEndpointId={}", webhookEndpointId, e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSubscription(BIamWebhookEndpointUpdateSubscriptionInputDto inputDto) {
        BIamWebhookEndpointEntity entity = webhookEndpointDao.getById(inputDto.getId());
        if (null == entity) {
            return;
        }

        List<BIamWebhookEndpointUpdateSubscriptionInputDto.EventSubscription> eventSubscriptionList =
                inputDto.getEventSubscriptions();

        // 验证事件id是否重复
        Set<String> eventIdSet = eventSubscriptionList.stream()
                .map(BIamWebhookEndpointUpdateSubscriptionInputDto.EventSubscription::getEventId)
                .collect(Collectors.toSet());
        if (eventIdSet.size() != eventSubscriptionList.size()) {
            throw new BIamBusinessException("biam.webhookEndpoint.service.updateSubscription.eventIdDuplicate",
                    "事件id重复");
        }

        // 验证事件是否存在
        if (!eventIdSet.isEmpty() && webhookEventDao.countByIdSet(eventIdSet) != eventIdSet.size()) {
            throw new BIamBusinessException("biam.webhookEndpoint.service.updateSubscription.eventNotExists",
                    "事件不存在");
        }

        // 验证事件分类是否存在
        Set<String> categoryIdSet = inputDto.getCategoryIdSet();
        if (!categoryIdSet.isEmpty() && webhookEventCategoryDao.countByIdSet(categoryIdSet) != categoryIdSet.size()) {
            throw new BIamBusinessException("biam.webhookEndpoint.service.updateSubscription.categoryNotExists",
                    "事件分类不存在");
        }

        updateEventSubscription(entity.getId(), eventSubscriptionList);
        updateCategorySubscription(entity.getId(), categoryIdSet);

        webhookEndpointDao.clearCache(entity.getId());
    }

    @Override
    public BIamWebhookEndpointDetailOutputDto detail(IdRequest request) {
        BIamWebhookEndpointEntity entity = webhookEndpointDao.getById(request.getId());
        if (null == entity) {
            return null;
        }
        return JSONUtil.toBean(JSONUtil.toJsonStr(entity), BIamWebhookEndpointDetailOutputDto.class);
    }

    @Override
    public BIamWebhookEndpointCacheOutputDto detailCache(IdRequest request) {
        BIamWebhookEndpointEntity entity = webhookEndpointDao.getById(request.getId());
        if (null == entity) {
            return null;
        }

        BIamWebhookEndpointCacheOutputDto outputDto = new BIamWebhookEndpointCacheOutputDto();
        outputDto.setId(entity.getId());
        outputDto.setCode(entity.getCode());
        outputDto.setName(entity.getName());
        outputDto.setStatus(entity.getStatus());
        outputDto.setPauseFlag(entity.getPauseFlag());
        outputDto.setClientId(entity.getClientId());
        outputDto.setEndpointUrl(entity.getEndpointUrl());
        outputDto.setEndpointSecret(entity.getEndpointSecret());
        outputDto.setRetryPolicy(entity.getRetryPolicy());
        outputDto.setEventSubscriptions(resolveEventSubscription(entity.getId()));
        return outputDto;
    }

    @Override
    public BIamWebhookEndpointSubscriptionOutputDto detailSubscription(IdRequest request) {
        return buildSubscription(request.getId());
    }

    @Override
    public Map<String, BIamWebhookEndpointSimpleOutputDto> mapByIdSet(IdSetRequest request) {
        if (null == request || CollectionUtil.isEmpty(request.getIdSet())) {
            return Collections.emptyMap();
        }

        return webhookEndpointDao.listSimpleByIdSet(request.getIdSet()).stream()
                .collect(Collectors.toMap(BIamWebhookEndpointEntity::getId,
                        entity -> JSONUtil.toBean(JSONUtil.toJsonStr(entity),
                                BIamWebhookEndpointSimpleOutputDto.class)));
    }

    @Override
    public Page<BIamWebhookEndpointListOutputDto> selectPage(BIamWebhookEndpointPageQueryInputDto inputDto) {
        Page<BIamWebhookEndpointEntity> page = webhookEndpointDao.selectPage(inputDto);
        Page<BIamWebhookEndpointListOutputDto> pageResult =
                new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        pageResult.setRecords(JSONUtil.toList(JSONUtil.toJsonStr(page.getRecords()),
                BIamWebhookEndpointListOutputDto.class));
        return pageResult;
    }

    @Override
    public BIamWebhookEndpointStatusCountOutputDto statusCount() {
        List<Map<String, Object>> rows = webhookEndpointDao.countGroupByStatusAndPauseFlag();

        long enabledCount = 0L;
        long disabledCount = 0L;
        long pausedCount = 0L;
        for (Map<String, Object> row : rows) {
            long count = null == row.get("cnt") ? 0L : ((Number) row.get("cnt")).longValue();
            if (StatusEnum.ENABLE.getCode().equals(String.valueOf(row.get("status")))) {
                enabledCount += count;
            } else if (StatusEnum.DISABLE.getCode().equals(String.valueOf(row.get("status")))) {
                disabledCount += count;
            }
            if (Boolean.TRUE.equals(row.get("pause_flag"))) {
                pausedCount += count;
            }
        }

        BIamWebhookEndpointStatusCountOutputDto outputDto = new BIamWebhookEndpointStatusCountOutputDto();
        outputDto.setEnabledCount(enabledCount);
        outputDto.setDisabledCount(disabledCount);
        outputDto.setPausedCount(pausedCount);
        return outputDto;
    }

    @Override
    public List<String> listDeliveryEndpointId() {
        return webhookEndpointDao.listDeliveryEndpointId();
    }

    /**
     * 全量覆盖事件订阅关系
     */
    private void updateEventSubscription(String webhookEndpointId,
                                         List<BIamWebhookEndpointUpdateSubscriptionInputDto.EventSubscription> inputList) {
        Map<String, BIamWebhookEventSubscriptionEntity> dbEntityMap =
                webhookEventSubscriptionDao.listByEndpointId(webhookEndpointId).stream()
                        .collect(Collectors.toMap(BIamWebhookEventSubscriptionEntity::getEventId,
                                Function.identity()));

        Set<String> submitEventIdSet = inputList.stream()
                .map(BIamWebhookEndpointUpdateSubscriptionInputDto.EventSubscription::getEventId)
                .collect(Collectors.toSet());

        // 删除本次未提交的订阅关系
        Set<String> deleteIdSet = dbEntityMap.values().stream()
                .filter(dbEntity -> !submitEventIdSet.contains(dbEntity.getEventId()))
                .map(BIamWebhookEventSubscriptionEntity::getId)
                .collect(Collectors.toSet());
        webhookEventSubscriptionDao.deleteByIdSet(deleteIdSet);

        for (BIamWebhookEndpointUpdateSubscriptionInputDto.EventSubscription input : inputList) {
            BIamWebhookEventSubscriptionEntity dbEntity = dbEntityMap.get(input.getEventId());
            if (null == dbEntity) {
                BIamWebhookEventSubscriptionEntity insertEntity = new BIamWebhookEventSubscriptionEntity();
                insertEntity.setWebhookEndpointId(webhookEndpointId);
                insertEntity.setEventId(input.getEventId());
                insertEntity.setAction(input.getAction());
                webhookEventSubscriptionDao.insert(insertEntity);
                continue;
            }

            if (dbEntity.getAction() != input.getAction()) {
                webhookEventSubscriptionDao.updateAction(dbEntity.getId(), input.getAction());
            }
        }
    }

    /**
     * 全量覆盖事件分类订阅关系
     */
    private void updateCategorySubscription(String webhookEndpointId,
                                            Set<String> categoryIdSet) {
        List<BIamWebhookEventCategorySubscriptionEntity> dbEntityList =
                webhookEventCategorySubscriptionDao.listByEndpointId(webhookEndpointId);

        Set<String> dbCategoryIdSet = dbEntityList.stream()
                .map(BIamWebhookEventCategorySubscriptionEntity::getCategoryId)
                .collect(Collectors.toSet());

        // 删除本次未提交的订阅关系
        Set<String> deleteIdSet = dbEntityList.stream()
                .filter(dbEntity -> !categoryIdSet.contains(dbEntity.getCategoryId()))
                .map(BIamWebhookEventCategorySubscriptionEntity::getId)
                .collect(Collectors.toSet());
        webhookEventCategorySubscriptionDao.deleteByIdSet(deleteIdSet);

        // 新增本次提交且不存在的订阅关系
        List<BIamWebhookEventCategorySubscriptionEntity> insertEntityList = new ArrayList<>();
        for (String categoryId : categoryIdSet) {
            if (dbCategoryIdSet.contains(categoryId)) {
                continue;
            }
            BIamWebhookEventCategorySubscriptionEntity insertEntity = new BIamWebhookEventCategorySubscriptionEntity();
            insertEntity.setWebhookEndpointId(webhookEndpointId);
            insertEntity.setCategoryId(categoryId);
            insertEntityList.add(insertEntity);
        }
        insertEntityList.forEach(webhookEventCategorySubscriptionDao::insert);
    }


    private BIamWebhookEndpointSubscriptionOutputDto buildSubscription(String webhookEndpointId) {
        BIamWebhookEndpointSubscriptionOutputDto outputDto = new BIamWebhookEndpointSubscriptionOutputDto();
        outputDto.setCategoryIdSet(webhookEventCategorySubscriptionDao.listByEndpointId(webhookEndpointId).stream()
                .map(BIamWebhookEventCategorySubscriptionEntity::getCategoryId)
                .collect(Collectors.toSet()));
        outputDto.setEventSubscriptions(webhookEventSubscriptionDao.listByEndpointId(webhookEndpointId).stream()
                .map(subscription -> {
                    BIamWebhookEndpointSubscriptionOutputDto.EventSubscription eventSubscription =
                            new BIamWebhookEndpointSubscriptionOutputDto.EventSubscription();
                    eventSubscription.setEventId(subscription.getEventId());
                    eventSubscription.setAction(subscription.getAction());
                    return eventSubscription;
                })
                .collect(Collectors.toList()));
        return outputDto;
    }

    /**
     * 解析接收端订阅事件
     */
    private List<BIamWebhookEndpointCacheOutputDto.EventSubscription> resolveEventSubscription(String webhookEndpointId) {
        Set<String> categoryIdSet = webhookEventCategorySubscriptionDao.listByEndpointId(webhookEndpointId).stream()
                .map(BIamWebhookEventCategorySubscriptionEntity::getCategoryId)
                .collect(Collectors.toSet());
        Set<String> recursionCategoryIdSet = recursionCategoryIdSet(categoryIdSet);

        // 分类订阅默认全部为订阅
        List<BIamWebhookEventEntity> categoryEventList =
                webhookEventDao.listEnabledSimpleByCategoryIdSet(recursionCategoryIdSet);
        Map<String, BIamWebhookEventEntity> eventMap = categoryEventList.stream()
                .collect(Collectors.toMap(BIamWebhookEventEntity::getId, Function.identity(),
                        (oldValue, newValue) -> oldValue));
        Map<String, BIamWebhookSubscriptionActionEnum> actionMap = new LinkedHashMap<>();
        for (BIamWebhookEventEntity event : categoryEventList) {
            actionMap.put(event.getId(), BIamWebhookSubscriptionActionEnum.SUBSCRIBE);
        }

        // 事件级订阅覆盖分类订阅
        List<BIamWebhookEventSubscriptionEntity> eventSubscriptionList =
                webhookEventSubscriptionDao.listByEndpointId(webhookEndpointId);
        Set<String> missingEventIdSet = new HashSet<>();
        for (BIamWebhookEventSubscriptionEntity subscription : eventSubscriptionList) {
            actionMap.put(subscription.getEventId(), subscription.getAction());
            if (!eventMap.containsKey(subscription.getEventId())) {
                missingEventIdSet.add(subscription.getEventId());
            }
        }

        // 补充事件编码、名称；已禁用或已删除的事件查不到，直接忽略
        if (CollectionUtil.isNotEmpty(missingEventIdSet)) {
            for (BIamWebhookEventEntity event : webhookEventDao.listEnabledSimpleByIdSet(missingEventIdSet)) {
                eventMap.put(event.getId(), event);
            }
        }

        List<BIamWebhookEndpointCacheOutputDto.EventSubscription> eventSubscriptionListResult =
                new ArrayList<>(eventMap.size());
        for (Map.Entry<String, BIamWebhookSubscriptionActionEnum> entry : actionMap.entrySet()) {
            BIamWebhookEventEntity event = eventMap.get(entry.getKey());
            if (null == event) {
                continue;
            }
            BIamWebhookEndpointCacheOutputDto.EventSubscription eventSubscription =
                    new BIamWebhookEndpointCacheOutputDto.EventSubscription();
            eventSubscription.setEventId(event.getId());
            eventSubscription.setCode(event.getCode());
            eventSubscription.setName(event.getName());
            eventSubscription.setAction(entry.getValue());
            eventSubscriptionListResult.add(eventSubscription);
        }
        return eventSubscriptionListResult;
    }

    /**
     * 分类id集合递归补全子分类
     */
    private Set<String> recursionCategoryIdSet(Set<String> categoryIdSet) {
        if (CollectionUtil.isEmpty(categoryIdSet)) {
            return Collections.emptySet();
        }

        Map<String, List<String>> childrenMap = webhookEventCategoryDao.listAll().stream()
                .collect(Collectors.groupingBy(BIamWebhookEventCategoryEntity::getParentId,
                        Collectors.mapping(BIamWebhookEventCategoryEntity::getId, Collectors.toList())));

        Set<String> categoryIdResultSet = new HashSet<>();
        Deque<String> categoryIdStack = new ArrayDeque<>(categoryIdSet);
        while (!categoryIdStack.isEmpty()) {
            String categoryId = categoryIdStack.pop();
            if (!categoryIdResultSet.add(categoryId)) {
                continue;
            }
            for (String childId : childrenMap.getOrDefault(categoryId, Collections.emptyList())) {
                categoryIdStack.push(childId);
            }
        }
        return categoryIdResultSet;
    }
}
