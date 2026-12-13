package com.machine.app.mq.brand.business.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.machine.app.mq.brand.business.IBrandIndexSyncBusiness;
import com.machine.client.data.brand.IDataBrandCategoryRelationClient;
import com.machine.client.data.brand.IDataBrandClient;
import com.machine.client.data.brand.dto.output.DataBrandCategoryRelationOutputDto;
import com.machine.client.data.brand.dto.output.DataBrandCategoryTreeSimpleOutputDto;
import com.machine.client.data.brand.dto.output.DataBrandDetailOutputDto;
import com.machine.client.scm.brand.IScmBackCategoryBrandRelationClient;
import com.machine.client.scm.brand.IScmBrandConfigClient;
import com.machine.client.scm.brand.dto.output.ScmBrandConfigBackCategoryRelationOutputDto;
import com.machine.client.scm.brand.dto.output.ScmBrandConfigListOutputDto;
import com.machine.client.scm.category.dto.output.ScmBackCategoryTreeSimpleOutputDto;
import com.machine.client.search.brand.ISearchBrandClient;
import com.machine.client.search.brand.dto.output.BrandSearchDataDocOutputDto;
import com.machine.client.search.brand.dto.output.BrandSearchDocOutputDto;
import com.machine.client.search.brand.dto.output.BrandSearchScmDocOutputDto;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.request.IdSetRequest;
import com.machine.sdk.base.tool.TreeUtil;
import com.machine.starter.redis.cache.data.RedisDataBrandCategoryCache;
import com.machine.starter.redis.cache.scm.RedisScmBackCategoryCache;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static com.machine.sdk.base.constant.CommonDataConstant.BrandCategory.DATA_BRAND_CATEGORY_VIRTUAL_NODE;
import static com.machine.starter.redis.constant.RedisLockPrefixConstant.Search.LOCK_SEARCH_BRAND_INDEX_SYNC;

@Slf4j
@Component
public class BrandIndexSyncBusinessImpl implements IBrandIndexSyncBusiness {

    @Autowired
    private RedissonClient redissonClient;

    @Autowired
    private RedisScmBackCategoryCache backCategoryCache;

    @Autowired
    private RedisDataBrandCategoryCache brandCategoryCache;

    @Autowired
    private ISearchBrandClient searchBrandClient;

    @Autowired
    private IDataBrandClient dataBrandClient;

    @Autowired
    private IScmBrandConfigClient scmBrandConfigClient;

    @Autowired
    private IDataBrandCategoryRelationClient brandCategoryRelationClient;

    @Autowired
    private IScmBackCategoryBrandRelationClient backCategoryBrandRelationClient;


    @Override
    public void sync(String brandId) {
        if (StrUtil.isBlank(brandId)) {
            return;
        }

        RLock lock = redissonClient.getLock(LOCK_SEARCH_BRAND_INDEX_SYNC + brandId);
        try {
            lock.lock();

            DataBrandDetailOutputDto brand = dataBrandClient.detail(new IdRequest(brandId));
            if (null == brand) {
                log.info("品牌主数据不存在，删除索引文档，brandId={}", brandId);
                searchBrandClient.delete(new IdRequest(brandId));
                return;
            }

            BrandSearchDocOutputDto document = assemble(brand);
            searchBrandClient.sync(document);
            log.info("品牌索引同步完成，brandId={}", brandId);
        } finally {
            lock.unlock();
        }
    }

    /**
     * 由主数据、SCM 配置与分类树缓存装配完整的索引文档
     */
    private BrandSearchDocOutputDto assemble(DataBrandDetailOutputDto brand) {
        BrandSearchDocOutputDto document = new BrandSearchDocOutputDto();
        document.setBrandId(brand.getId());
        document.setData(toData(brand));
        document.setScm(toScm(brand.getId()));
        return document;
    }

    private BrandSearchDataDocOutputDto toData(DataBrandDetailOutputDto source) {
        BrandSearchDataDocOutputDto target = new BrandSearchDataDocOutputDto();
        target.setCode(source.getCode());
        target.setName(source.getName());
        target.setNameEn(source.getNameEn());
        target.setNamePinyinFull(source.getNamePinyinFull());
        target.setNamePinyinInitial(source.getNamePinyinInitial());
        target.setStatus(source.getStatus().getCode());
        target.setSort(source.getSort());
        target.setLogoAttachmentId(source.getLogoAttachmentId());
        target.setDescription(source.getDescription());
        target.setCreateBy(source.getCreateBy());
        target.setCreateTime(source.getCreateTime());
        target.setUpdateBy(source.getUpdateBy());
        target.setUpdateTime(source.getUpdateTime());

        Set<String> categoryIdSet = listCategoryIdSet(source.getId());
        target.setCategoryIds(categoryIdSet);
        target.setUnassignedCategory(CollectionUtil.isEmpty(categoryIdSet));
        target.setCategoryPathIds(toCategoryPathIds(categoryIdSet));
        return target;
    }

    private BrandSearchScmDocOutputDto toScm(String brandId) {
        List<ScmBrandConfigListOutputDto> configList =
                scmBrandConfigClient.listByBrandIdSet(new IdSetRequest(Set.of(brandId)));
        if (CollectionUtil.isEmpty(configList)) {
            return null;
        }

        ScmBrandConfigListOutputDto config = configList.getFirst();
        BrandSearchScmDocOutputDto target = new BrandSearchScmDocOutputDto();
        target.setConfigId(config.getId());
        target.setStatus(null == config.getStatus() ? null : config.getStatus().getCode());
        target.setFeatures(config.getFeatures());
        target.setCreateBy(config.getCreateBy());
        target.setCreateTime(config.getCreateTime());
        target.setUpdateBy(config.getUpdateBy());
        target.setUpdateTime(config.getUpdateTime());

        Set<String> backCategoryIdSet = listBackCategoryIdSet(brandId);
        target.setBackCategoryIds(backCategoryIdSet);
        target.setBackCategoryCount(backCategoryIdSet.size());
        target.setBackCategoryPathIds(toBackCategoryPathIds(backCategoryIdSet));
        return target;
    }

    private Set<String> listCategoryIdSet(String brandId) {
        List<DataBrandCategoryRelationOutputDto> relations =
                brandCategoryRelationClient.listByBrandId(new IdRequest(brandId));
        if (CollectionUtil.isEmpty(relations)) {
            return Set.of();
        }
        return relations.stream()
                .map(DataBrandCategoryRelationOutputDto::getCategoryId)
                .filter(StrUtil::isNotBlank)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private Set<String> listBackCategoryIdSet(String brandId) {
        List<ScmBrandConfigBackCategoryRelationOutputDto> relations =
                backCategoryBrandRelationClient.listByBrandId(new IdRequest(brandId));
        if (CollectionUtil.isEmpty(relations)) {
            return Set.of();
        }
        return relations.stream()
                .map(ScmBrandConfigBackCategoryRelationOutputDto::getBackCategoryId)
                .filter(StrUtil::isNotBlank)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    /**
     * 分类路径 = 自身 + 全部祖先（排除根节点与【未分配】虚拟节点）
     */
    private Set<String> toCategoryPathIds(Set<String> categoryIdSet) {
        if (CollectionUtil.isEmpty(categoryIdSet)) {
            return Set.of();
        }
        DataBrandCategoryTreeSimpleOutputDto tree = brandCategoryCache.treeAllSimple();
        if (null == tree) {
            return categoryIdSet;
        }

        Map<String, List<DataBrandCategoryTreeSimpleOutputDto>> nodeListMap =
                TreeUtil.getParentNodeListMap(tree, categoryIdSet);

        Set<String> pathIds = new LinkedHashSet<>(categoryIdSet);
        for (List<DataBrandCategoryTreeSimpleOutputDto> nodeList : nodeListMap.values()) {
            for (DataBrandCategoryTreeSimpleOutputDto node : nodeList) {
                if (DATA_BRAND_CATEGORY_VIRTUAL_NODE.equals(node.getId()) || tree.getId().equals(node.getId())) {
                    continue;
                }
                pathIds.add(node.getId());
            }
        }
        return pathIds;
    }

    /**
     * 后台分类路径 = 自身 + 全部祖先（排除根节点）
     */
    private Set<String> toBackCategoryPathIds(Set<String> backCategoryIdSet) {
        if (CollectionUtil.isEmpty(backCategoryIdSet)) {
            return Set.of();
        }
        ScmBackCategoryTreeSimpleOutputDto tree = backCategoryCache.treeSimple();
        if (null == tree) {
            return backCategoryIdSet;
        }

        Map<String, List<ScmBackCategoryTreeSimpleOutputDto>> nodeListMap =
                TreeUtil.getParentNodeListMap(tree, backCategoryIdSet);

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
