package com.machine.service.data.brand.search;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.machine.client.data.brand.dto.output.DataBrandCategoryTreeSimpleOutputDto;
import com.machine.client.data.brand.dto.output.DataBrandIndexDocOutputDto;
import com.machine.sdk.base.tool.TreeUtil;
import com.machine.service.data.brand.dao.IDataBrandCategoryRelationDao;
import com.machine.service.data.brand.dao.mapper.entity.DataBrandCategoryRelationEntity;
import com.machine.service.data.brand.dao.mapper.entity.DataBrandEntity;
import com.machine.starter.redis.cache.data.RedisDataBrandCategoryCache;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static com.machine.sdk.base.constant.CommonDataConstant.BrandCategory.DATA_BRAND_CATEGORY_VIRTUAL_NODE;

/**
 * 品牌索引文档装配：
 * categoryPathIds = 分类自身+全部祖先，支持「选父含子」（等价原 SQL 的 recursionListSubId 展开）。
 */
@Slf4j
@Component
public class DataBrandIndexDocAssembler {

    @Autowired
    private IDataBrandCategoryRelationDao brandCategoryRelationDao;

    @Autowired
    private RedisDataBrandCategoryCache brandCategoryCache;

    public DataBrandIndexDocOutputDto assemble(DataBrandEntity brand) {
        if (brand == null) {
            return null;
        }
        List<DataBrandCategoryRelationEntity> relations =
                brandCategoryRelationDao.listByBrandId(brand.getId());
        return assemble(brand, toCategoryIdSet(relations));
    }

    public List<DataBrandIndexDocOutputDto> assemble(List<DataBrandEntity> brands) {
        if (CollectionUtil.isEmpty(brands)) {
            return List.of();
        }
        Set<String> brandIdSet = brands.stream().map(DataBrandEntity::getId).collect(Collectors.toSet());
        List<DataBrandCategoryRelationEntity> relations = brandCategoryRelationDao.listByBrandIdSet(brandIdSet);
        Map<String, Set<String>> brandIdToCategoryIds = relations.stream()
                .collect(Collectors.groupingBy(DataBrandCategoryRelationEntity::getBrandId,
                        Collectors.mapping(DataBrandCategoryRelationEntity::getCategoryId,
                                Collectors.toCollection(LinkedHashSet::new))));

        List<DataBrandIndexDocOutputDto> result = new ArrayList<>(brands.size());
        for (DataBrandEntity brand : brands) {
            result.add(assemble(brand, brandIdToCategoryIds.getOrDefault(brand.getId(), Set.of())));
        }
        return result;
    }

    private DataBrandIndexDocOutputDto assemble(DataBrandEntity brand,
                                                Set<String> categoryIdSet) {
        DataBrandIndexDocOutputDto doc = new DataBrandIndexDocOutputDto();
        doc.setBrandId(brand.getId());
        doc.setCode(brand.getCode());
        doc.setName(brand.getName());
        doc.setNameEn(brand.getNameEn());
        doc.setNamePinyinFull(brand.getNamePinyinFull());
        doc.setNamePinyinInitial(brand.getNamePinyinInitial());
        doc.setStatus(null == brand.getStatus() ? null : brand.getStatus().getCode());
        doc.setSort(brand.getSort());
        doc.setLogoAttachmentId(brand.getLogoAttachmentId());
        doc.setDescription(brand.getDescription());
        doc.setCreateBy(brand.getCreateBy());
        doc.setCreateTime(brand.getCreateTime());
        doc.setUpdateBy(brand.getUpdateBy());
        doc.setUpdateTime(brand.getUpdateTime());

        doc.setCategoryIds(categoryIdSet);
        doc.setUnassignedCategory(CollectionUtil.isEmpty(categoryIdSet));
        doc.setCategoryPathIds(toCategoryPathIds(categoryIdSet));
        return doc;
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
        // 先并入自身，避免分类不在树中（脏数据/缓存未刷新）时按该分类完全查不到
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

    private Set<String> toCategoryIdSet(List<DataBrandCategoryRelationEntity> relations) {
        if (CollectionUtil.isEmpty(relations)) {
            return Set.of();
        }
        return relations.stream()
                .map(DataBrandCategoryRelationEntity::getCategoryId)
                .filter(StrUtil::isNotBlank)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

}
