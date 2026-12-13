package com.machine.service.scm.brand.search;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.machine.client.scm.brand.dto.output.ScmBrandConfigIndexDocOutputDto;
import com.machine.client.scm.category.dto.output.ScmBackCategoryTreeSimpleOutputDto;
import com.machine.sdk.base.tool.TreeUtil;
import com.machine.service.scm.brand.dao.entity.ScmBackCategoryBrandRelationEntity;
import com.machine.service.scm.brand.dao.entity.ScmBrandConfigEntity;
import com.machine.starter.redis.cache.scm.RedisScmBackCategoryCache;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * SCM 域索引文档装配：后台分类路径 = 自身 + 全部祖先（等价原 SQL 的 recursionSubId 展开）。
 */
@Slf4j
@Component
public class ScmBrandIndexDocAssembler {

    @Autowired
    private RedisScmBackCategoryCache backCategoryCache;

    public ScmBrandConfigIndexDocOutputDto assemble(ScmBrandConfigEntity config,
                                                    List<ScmBackCategoryBrandRelationEntity> relations) {
        ScmBrandConfigIndexDocOutputDto doc = new ScmBrandConfigIndexDocOutputDto();
        doc.setConfigId(config.getId());
        doc.setBrandId(config.getBrandId());
        doc.setStatus(null == config.getStatus() ? null : config.getStatus().getCode());
        doc.setFeatures(config.getFeatures());
        doc.setCreateBy(config.getCreateBy());
        doc.setCreateTime(config.getCreateTime());
        doc.setUpdateBy(config.getUpdateBy());
        doc.setUpdateTime(config.getUpdateTime());

        Set<String> backCategoryIdSet = CollectionUtil.isEmpty(relations) ? Set.of() : relations.stream()
                .map(ScmBackCategoryBrandRelationEntity::getBackCategoryId)
                .filter(StrUtil::isNotBlank)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        doc.setBackCategoryIds(backCategoryIdSet);
        doc.setBackCategoryCount(backCategoryIdSet.size());
        doc.setBackCategoryPathIds(toBackCategoryPathIds(backCategoryIdSet));
        return doc;
    }

    public Set<String> toBackCategoryPathIds(Set<String> backCategoryIdSet) {
        if (CollectionUtil.isEmpty(backCategoryIdSet)) {
            return Set.of();
        }
        ScmBackCategoryTreeSimpleOutputDto tree = backCategoryCache.treeSimple();
        if (null == tree) {
            return backCategoryIdSet;
        }

        Map<String, List<ScmBackCategoryTreeSimpleOutputDto>> nodeListMap =
                TreeUtil.getParentNodeListMap(tree, backCategoryIdSet);
        // 先并入自身，避免分类不在树中（脏数据/缓存未刷新）时按该分类完全查不到
        Set<String> pathIds = new LinkedHashSet<>(backCategoryIdSet);
        for (List<ScmBackCategoryTreeSimpleOutputDto> nodeList : nodeListMap.values()) {
            for (ScmBackCategoryTreeSimpleOutputDto node : nodeList) {
                if (tree.getId().equals(node.getId())) {
                    continue;
                }
                pathIds.add(node.getId());
            }
        }
        return pathIds;
    }

}
