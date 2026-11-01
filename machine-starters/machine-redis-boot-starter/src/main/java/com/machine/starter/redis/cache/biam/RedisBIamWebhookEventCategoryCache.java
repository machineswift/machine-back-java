package com.machine.starter.redis.cache.biam;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.machine.client.iam.biam.webhook.IBIamWebhookEventCategoryClient;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEventCategoryTreeSimpleOutputDto;
import com.machine.sdk.base.tool.TreeUtil;
import com.machine.sdk.base.tool.Tuples;
import com.machine.starter.redis.command.CustomerRedisCommands;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

import static com.machine.starter.redis.constant.RedisPrefix4BIamConstant.WebhookEventCategory.BIAM_WEBHOOK_EVENT_CATEGORY_TREE_DATA;
import static com.machine.starter.redis.constant.RedisPrefix4BIamConstant.WebhookEventCategory.BIAM_WEBHOOK_EVENT_CATEGORY_TREE_KEY;

@Slf4j
@Component
public class RedisBIamWebhookEventCategoryCache {

    private final AtomicReference<String> version = new AtomicReference<>();
    private volatile BIamWebhookEventCategoryTreeSimpleOutputDto cachedData;

    @Autowired
    private CustomerRedisCommands customerRedisCommands;

    @Autowired
    private IBIamWebhookEventCategoryClient webhookEventCategoryClient;

    public Set<String> recursionListSubId(String categoryId) {
        BIamWebhookEventCategoryTreeSimpleOutputDto tree = treeAllSimple();
        BIamWebhookEventCategoryTreeSimpleOutputDto node = TreeUtil.findNode(tree, categoryId);
        if (null == node) {
            return Set.of();
        }
        return TreeUtil.collectAllNodes(node).stream()
                .map(BIamWebhookEventCategoryTreeSimpleOutputDto::getId)
                .collect(Collectors.toSet());
    }

    public Set<String> recursionListSubId(Set<String> categoryIdSet) {
        // 获取Tree
        BIamWebhookEventCategoryTreeSimpleOutputDto allTree = treeAllSimple();

        // 找到指定的节点
        List<BIamWebhookEventCategoryTreeSimpleOutputDto> nodeList = new ArrayList<>();
        for (String categoryId : categoryIdSet) {
            BIamWebhookEventCategoryTreeSimpleOutputDto node = TreeUtil.findNode(allTree, categoryId);
            if (null != node) {
                nodeList.add(node);
            }
        }

        // 获取节点以及子节点的所有数据
        Set<String> idSet = new HashSet<>();
        for (BIamWebhookEventCategoryTreeSimpleOutputDto node : nodeList) {
            idSet.addAll(TreeUtil.collectAllNodes(node).stream()
                    .map(BIamWebhookEventCategoryTreeSimpleOutputDto::getId)
                    .toList());
        }
        return idSet;
    }

    public BIamWebhookEventCategoryTreeSimpleOutputDto treeAllSimple() {
        String keyCode = customerRedisCommands.get(BIAM_WEBHOOK_EVENT_CATEGORY_TREE_KEY);
        if (StrUtil.isNotEmpty(keyCode) && keyCode.equals(version.get()) && cachedData != null) {
            return copyTree(cachedData);
        }

        synchronized (this) {
            String recheckVersion = customerRedisCommands.get(BIAM_WEBHOOK_EVENT_CATEGORY_TREE_KEY);
            if (StrUtil.isNotEmpty(recheckVersion)
                    && recheckVersion.equals(version.get())
                    && cachedData != null) {
                return copyTree(cachedData);
            }

            BIamWebhookEventCategoryTreeSimpleOutputDto tree = null;
            if (StrUtil.isNotEmpty(recheckVersion)) {
                String treeJson = customerRedisCommands.get(BIAM_WEBHOOK_EVENT_CATEGORY_TREE_DATA + recheckVersion);
                if (StrUtil.isNotEmpty(treeJson)) {
                    tree = JSONUtil.toBean(treeJson, BIamWebhookEventCategoryTreeSimpleOutputDto.class);
                }
            }

            if (tree == null) {
                Tuples.Tuple2<String, BIamWebhookEventCategoryTreeSimpleOutputDto> result =
                        webhookEventCategoryClient.treeAllSimple();
                recheckVersion = result._1();
                tree = result._2();
            }

            cachedData = tree;
            version.set(recheckVersion);
            return copyTree(cachedData);
        }
    }

    private BIamWebhookEventCategoryTreeSimpleOutputDto copyTree(BIamWebhookEventCategoryTreeSimpleOutputDto source) {
        if (source == null) {
            return null;
        }
        BIamWebhookEventCategoryTreeSimpleOutputDto target = new BIamWebhookEventCategoryTreeSimpleOutputDto();
        target.setId(source.getId());
        target.setParentId(source.getParentId());
        target.setName(source.getName());
        target.setSort(source.getSort());
        target.setCode(source.getCode());

        if (CollectionUtil.isNotEmpty(source.getChildren())) {
            List<BIamWebhookEventCategoryTreeSimpleOutputDto> children =
                    new ArrayList<>(source.getChildren().size());
            for (BIamWebhookEventCategoryTreeSimpleOutputDto child : source.getChildren()) {
                children.add(copyTree(child));
            }
            target.setChildren(children);
        } else {
            target.setChildren(List.of());
        }
        return target;
    }
}
