package com.machine.service.iam.biam.webhook.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.machine.client.data.leaf.IDataLeaf4IamCodeClient;
import com.machine.client.data.leaf.IDataLeaf4RedisClient;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEventCategoryCreateInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEventCategoryUpdateInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEventCategoryUpdateParentInputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEventCategoryDetailOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEventCategoryTreeSimpleOutputDto;
import com.machine.sdk.base.exception.biam.BIamBusinessException;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.tool.TreeUtil;
import com.machine.sdk.base.tool.Tuples;
import com.machine.service.iam.biam.webhook.dao.IBIamWebhookEventCategoryDao;
import com.machine.service.iam.biam.webhook.dao.IBIamWebhookEventCategorySubscriptionDao;
import com.machine.service.iam.biam.webhook.dao.IBIamWebhookEventDao;
import com.machine.service.iam.biam.webhook.dao.mapper.entity.BIamWebhookEventCategoryEntity;
import com.machine.service.iam.biam.webhook.service.IBIamWebhookEventCategoryService;
import com.machine.starter.redis.cache.biam.RedisBIamWebhookEventCategoryCache;
import com.machine.starter.redis.command.CustomerRedisCommands;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

import static com.machine.sdk.base.constant.CommonBIamConstant.WebhookEventCategory.BIAM_WEBHOOK_EVENT_CATEGORY_ROOT_ID;
import static com.machine.sdk.base.constant.CommonBIamConstant.WebhookEventCategory.BIAM_WEBHOOK_EVENT_CATEGORY_ROOT_PARENT_ID;
import static com.machine.starter.redis.constant.RedisLockPrefixConstant.Iam.LOCK_IAM_WEBHOOK_EVENT_CATEGORY_TREE;
import static com.machine.starter.redis.constant.RedisPrefix4BIamConstant.WebhookEventCategory.BIAM_WEBHOOK_EVENT_CATEGORY_TREE_DATA;
import static com.machine.starter.redis.constant.RedisPrefix4BIamConstant.WebhookEventCategory.BIAM_WEBHOOK_EVENT_CATEGORY_TREE_KEY;

/**
 * Webhook 事件分类
 */
@Slf4j
@Service
public class BIamWebhookEventCategoryServiceImpl implements IBIamWebhookEventCategoryService {

    @Autowired
    private RedissonClient redissonClient;

    @Autowired
    private CustomerRedisCommands customerRedisCommands;

    @Autowired
    private RedisBIamWebhookEventCategoryCache webhookEventCategoryCache;

    @Autowired
    private IBIamWebhookEventCategoryDao webhookEventCategoryDao;

    @Autowired
    private IBIamWebhookEventDao webhookEventDao;

    @Autowired
    private IBIamWebhookEventCategorySubscriptionDao webhookEventCategorySubscriptionDao;

    @Autowired
    private IDataLeaf4IamCodeClient leafClient;

    @Autowired
    private IDataLeaf4RedisClient leaf4RedisClient;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String create(BIamWebhookEventCategoryCreateInputDto inputDto) {
        // 父节点是否存在
        BIamWebhookEventCategoryEntity parent = webhookEventCategoryDao.getById(inputDto.getParentId());
        if (null == parent) {
            throw new BIamBusinessException("biam.webhookEventCategory.service.create.parentIdNotExists", "父ID不存在");
        }

        // 父分类下已挂事件时，不能再新增子分类（事件只能挂在叶子分类下）
        if (webhookEventDao.existsByCategoryId(inputDto.getParentId())) {
            throw new BIamBusinessException("biam.webhookEventCategory.service.create.hasEvents",
                    "父分类下有事件，不能新增子分类");
        }

        // 验证同级名称是否重复
        BIamWebhookEventCategoryEntity sameName =
                webhookEventCategoryDao.getByParentIdAndName(inputDto.getParentId(), inputDto.getName());
        if (null != sameName) {
            throw new BIamBusinessException("biam.webhookEventCategory.service.create.nameAlreadyExists", "名称已经存在");
        }

        BIamWebhookEventCategoryEntity entity = new BIamWebhookEventCategoryEntity();
        entity.setParentId(parent.getId());
        entity.setName(inputDto.getName());
        // 生成编码
        entity.setCode(leafClient.webhookEventCategoryCode());
        entity.setSort(inputDto.getSort() == null ? 0L : inputDto.getSort());
        return webhookEventCategoryDao.insert(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int delete(IdRequest request) {
        BIamWebhookEventCategoryEntity entity = webhookEventCategoryDao.getById(request.getId());
        if (null == entity) {
            return 0;
        }

        if (isRoot(entity)) {
            throw new BIamBusinessException("biam.webhookEventCategory.service.delete.rootCategory", "根分类不能删除");
        }

        if (webhookEventCategoryDao.existsByParentId(entity.getId())) {
            throw new BIamBusinessException("biam.webhookEventCategory.service.delete.hasChildrenNode", "有子节点不能删除");
        }

        if (webhookEventDao.existsByCategoryId(entity.getId())) {
            throw new BIamBusinessException("biam.webhookEventCategory.service.delete.hasEvents", "分类下有事件不能删除");
        }

        if (webhookEventCategorySubscriptionDao.countByCategoryId(entity.getId()) > 0) {
            throw new BIamBusinessException("biam.webhookEventCategory.service.delete.hasSubscription",
                    "分类存在订阅关系不能删除");
        }

        return webhookEventCategoryDao.delete(entity.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int update(BIamWebhookEventCategoryUpdateInputDto inputDto) {
        BIamWebhookEventCategoryEntity entity = webhookEventCategoryDao.getById(inputDto.getId());
        if (null == entity) {
            return 0;
        }

        if (isRoot(entity)) {
            throw new BIamBusinessException("biam.webhookEventCategory.service.update.rootCategory", "根分类不能修改");
        }

        BIamWebhookEventCategoryEntity sameName =
                webhookEventCategoryDao.getByParentIdAndName(entity.getParentId(), inputDto.getName());
        if (null != sameName && !sameName.getId().equals(entity.getId())) {
            throw new BIamBusinessException("biam.webhookEventCategory.service.update.nameAlreadyExists", "名称已经存在");
        }

        BIamWebhookEventCategoryEntity updateEntity = new BIamWebhookEventCategoryEntity();
        updateEntity.setId(inputDto.getId());
        updateEntity.setName(inputDto.getName());
        updateEntity.setSort(inputDto.getSort());
        return webhookEventCategoryDao.update(updateEntity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateParent(BIamWebhookEventCategoryUpdateParentInputDto inputDto) {
        BIamWebhookEventCategoryEntity entity = webhookEventCategoryDao.getById(inputDto.getId());
        if (null == entity) {
            return 0;
        }

        if (isRoot(entity)) {
            throw new BIamBusinessException("biam.webhookEventCategory.service.updateParent.rootCategory", "根分类不能修改");
        }

        // 父节点不变直接返回
        if (entity.getParentId().equals(inputDto.getParentId())) {
            return 0;
        }

        BIamWebhookEventCategoryEntity parent = webhookEventCategoryDao.getById(inputDto.getParentId());
        if (null == parent) {
            throw new BIamBusinessException("biam.webhookEventCategory.service.updateParent.parentNotExists", "父分类不存在");
        }

        // 新父分类下已挂事件时，不能再挂子分类（事件只能挂在叶子分类下）
        if (webhookEventDao.existsByCategoryId(inputDto.getParentId())) {
            throw new BIamBusinessException("biam.webhookEventCategory.service.updateParent.hasEvents",
                    "父分类下有事件，不能挂子分类");
        }

        // 验证同级名称是否重复
        BIamWebhookEventCategoryEntity sameName =
                webhookEventCategoryDao.getByParentIdAndName(inputDto.getParentId(), entity.getName());
        if (null != sameName && !sameName.getId().equals(entity.getId())) {
            throw new BIamBusinessException("biam.webhookEventCategory.service.updateParent.nameAlreadyExists",
                    "分类名称已经存在");
        }

        // 验证父节点是否在当前节点下面
        Set<String> descendantIdSet = webhookEventCategoryCache.recursionListSubId(entity.getId());
        if (descendantIdSet.contains(inputDto.getParentId())) {
            throw new BIamBusinessException("biam.webhookEventCategory.service.updateParent.parentHasInCurrent",
                    "父节点在当前节点下面");
        }

        BIamWebhookEventCategoryEntity updateEntity = new BIamWebhookEventCategoryEntity();
        updateEntity.setId(inputDto.getId());
        updateEntity.setParentId(inputDto.getParentId());
        return webhookEventCategoryDao.update(updateEntity);
    }

    @Override
    public BIamWebhookEventCategoryDetailOutputDto detail(IdRequest request) {
        BIamWebhookEventCategoryEntity entity = webhookEventCategoryDao.getById(request.getId());
        if (null == entity) {
            return null;
        }
        return JSONUtil.toBean(JSONUtil.toJsonStr(entity), BIamWebhookEventCategoryDetailOutputDto.class);
    }

    @Override
    public Tuples.Tuple2<String, BIamWebhookEventCategoryTreeSimpleOutputDto> treeAllSimple() {
        // 获取树的动态key
        String keyCode = customerRedisCommands.get(BIAM_WEBHOOK_EVENT_CATEGORY_TREE_KEY);

        // 命中直接返回
        if (StrUtil.isNotBlank(keyCode)) {
            String treeJson = customerRedisCommands.get(BIAM_WEBHOOK_EVENT_CATEGORY_TREE_DATA + keyCode);
            if (StrUtil.isNotBlank(treeJson)) {
                return Tuples.of(keyCode,
                        JSONUtil.toBean(treeJson, BIamWebhookEventCategoryTreeSimpleOutputDto.class));
            }
        }

        // 缓存击穿
        RLock lock = redissonClient.getLock(LOCK_IAM_WEBHOOK_EVENT_CATEGORY_TREE);
        try {
            lock.lock();

            keyCode = customerRedisCommands.get(BIAM_WEBHOOK_EVENT_CATEGORY_TREE_KEY);
            if (StrUtil.isNotBlank(keyCode)) {
                String treeJson = customerRedisCommands.get(BIAM_WEBHOOK_EVENT_CATEGORY_TREE_DATA + keyCode);
                if (StrUtil.isNotBlank(treeJson)) {
                    return Tuples.of(keyCode,
                            JSONUtil.toBean(treeJson, BIamWebhookEventCategoryTreeSimpleOutputDto.class));
                }
            }

            // 重新生成树的动态key
            keyCode = leaf4RedisClient.iamWebhookEventCategoryTree();
            customerRedisCommands.setex(BIAM_WEBHOOK_EVENT_CATEGORY_TREE_KEY, keyCode, 24 * 60 * 60);

            // 查询DB组装树
            List<BIamWebhookEventCategoryEntity> entityList = webhookEventCategoryDao.listAll();
            List<BIamWebhookEventCategoryTreeSimpleOutputDto> outputDtoList = JSONUtil.toList(
                    JSONUtil.toJsonStr(entityList), BIamWebhookEventCategoryTreeSimpleOutputDto.class);
            BIamWebhookEventCategoryTreeSimpleOutputDto root = TreeUtil.buildTree(outputDtoList).stream()
                    .filter(node -> BIAM_WEBHOOK_EVENT_CATEGORY_ROOT_ID.equals(node.getId()))
                    .findFirst()
                    .orElseThrow(() -> new BIamBusinessException(
                            "biam.webhookEventCategory.service.tree.rootNotExists", "Webhook事件分类根节点不存在"));

            // Tree 数据缓存到redis
            customerRedisCommands.setex(
                    BIAM_WEBHOOK_EVENT_CATEGORY_TREE_DATA + keyCode,
                    JSONUtil.toJsonStr(root),
                    24 * 60 * 60 + 60);

            return Tuples.of(keyCode, root);
        } finally {
            lock.unlock();
        }
    }

    private boolean isRoot(BIamWebhookEventCategoryEntity entity) {
        return BIAM_WEBHOOK_EVENT_CATEGORY_ROOT_ID.equals(entity.getId())
                || BIAM_WEBHOOK_EVENT_CATEGORY_ROOT_PARENT_ID.equals(entity.getParentId());
    }
}
