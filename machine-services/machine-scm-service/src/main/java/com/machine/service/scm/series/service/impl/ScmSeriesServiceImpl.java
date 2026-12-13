package com.machine.service.scm.series.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.machine.client.data.leaf.IDataLeaf4ScmCodeClient;
import com.machine.client.scm.category.dto.output.ScmBackCategoryTreeSimpleOutputDto;
import com.machine.client.scm.series.dto.ScmSeriesBackCategoryItemDto;
import com.machine.client.scm.series.dto.input.ScmSeriesCreateInputDto;
import com.machine.client.scm.series.dto.input.ScmSeriesQueryListInputDto;
import com.machine.client.scm.series.dto.input.ScmSeriesUpdateInputDto;
import com.machine.client.scm.series.dto.input.ScmSeriesUpdateStatusInputDto;
import com.machine.client.scm.series.dto.output.ScmSeriesBackCategoryRelationOutputDto;
import com.machine.client.scm.series.dto.output.ScmSeriesDetailOutputDto;
import com.machine.client.scm.series.dto.output.ScmSeriesListOutputDto;
import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.sdk.base.exception.scm.ScmBusinessException;
import com.machine.sdk.base.model.dto.IdCountDto;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.request.IdSetRequest;
import com.machine.sdk.base.tool.TreeUtil;
import com.machine.service.scm.brand.dao.IScmBrandConfigDao;
import com.machine.service.scm.series.dao.IScmBackCategorySeriesRelationDao;
import com.machine.service.scm.series.dao.IScmSeriesDao;
import com.machine.service.scm.series.dao.entity.ScmBackCategorySeriesRelationEntity;
import com.machine.service.scm.series.dao.entity.ScmSeriesEntity;
import com.machine.service.scm.series.service.IScmSeriesService;
import com.machine.service.scm.product.dao.IScmSpuDao;
import com.machine.starter.redis.cache.scm.RedisScmBackCategoryCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ScmSeriesServiceImpl implements IScmSeriesService {

    @Autowired
    private IScmSeriesDao seriesDao;

    @Autowired
    private IScmBackCategorySeriesRelationDao relationDao;

    @Autowired
    private IScmSpuDao spuDao;

    @Autowired
    private IScmBrandConfigDao brandConfigDao;

    @Autowired
    private RedisScmBackCategoryCache cacheScmBackCategory;

    @Autowired
    private IDataLeaf4ScmCodeClient leaf4ScmCodeClient;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String create(ScmSeriesCreateInputDto inputDto) {
        if (brandConfigDao.getByBrandId(inputDto.getBrandId()) == null) {
            throw new ScmBusinessException("scm.series.service.create.brandNotConfigured", "品牌未配置，请先完成品牌配置");
        }
        if (seriesDao.getByBrandIdAndName(inputDto.getBrandId(), inputDto.getName()) != null) {
            throw new ScmBusinessException("scm.series.service.create.nameExists", "同一品牌下系列名称已存在");
        }

        ScmSeriesEntity entity = new ScmSeriesEntity();
        entity.setBrandId(inputDto.getBrandId());
        // 编码由数据服务统一生成
        entity.setCode(leaf4ScmCodeClient.seriesCode());
        entity.setName(inputDto.getName());
        // 新增固定为禁用，启用需通过状态修改接口单独开启
        entity.setStatus(StatusEnum.DISABLE);
        entity.setSort(inputDto.getSort());
        entity.setFeatures(inputDto.getFeatures());
        String id = seriesDao.insert(entity);

        replaceBackCategoryRelation(id, inputDto.getBackCategoryItemList());
        return id;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteById(IdRequest request) {
        ScmSeriesEntity entity = seriesDao.getById(request.getId());
        if (entity == null) {
            return;
        }
        if (StatusEnum.ENABLE.equals(entity.getStatus())) {
            throw new ScmBusinessException("scm.series.service.delete.enableStatus", "启用状态不能删除");
        }
        if (spuDao.countBySeriesId(request.getId()) > 0) {
            throw new ScmBusinessException("scm.series.service.delete.boundSpu", "系列已被SPU使用，不能删除");
        }
        // 级联清理系列与后台分类的关联
        relationDao.deleteBySeriesId(request.getId());
        seriesDao.deleteById(request.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(ScmSeriesUpdateInputDto inputDto) {
        ScmSeriesEntity entity = seriesDao.getById(inputDto.getId());
        if (entity == null) {
            throw new ScmBusinessException("scm.series.service.update.notExists", "商品系列不存在");
        }
        if (seriesDao.countByNameExcludeId(entity.getBrandId(), inputDto.getName(), inputDto.getId()) > 0) {
            throw new ScmBusinessException("scm.series.service.update.nameExists", "同一品牌下系列名称已存在");
        }

        entity.setName(inputDto.getName());
        entity.setSort(inputDto.getSort());
        entity.setFeatures(inputDto.getFeatures());
        seriesDao.updateById(entity);

        // null 表示不修改关联，空列表表示清空
        if (inputDto.getBackCategoryItemList() != null) {
            replaceBackCategoryRelation(entity.getId(), inputDto.getBackCategoryItemList());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(ScmSeriesUpdateStatusInputDto inputDto) {
        ScmSeriesEntity entity = seriesDao.getById(inputDto.getId());
        if (entity == null) {
            throw new ScmBusinessException("scm.series.service.updateStatus.notExists", "商品系列不存在");
        }
        entity.setStatus(inputDto.getStatus());
        seriesDao.updateById(entity);
    }

    @Override
    public ScmSeriesDetailOutputDto getById(IdRequest request) {
        ScmSeriesEntity entity = seriesDao.getById(request.getId());
        if (entity == null) {
            return null;
        }
        ScmSeriesDetailOutputDto outputDto =
                JSONUtil.toBean(JSONUtil.toJsonStr(entity), ScmSeriesDetailOutputDto.class);
        outputDto.setBackCategoryItemList(relationDao.listBySeriesId(entity.getId()).stream()
                .map(relation -> JSONUtil.toBean(JSONUtil.toJsonStr(relation),
                        ScmSeriesBackCategoryRelationOutputDto.class))
                .collect(Collectors.toList()));
        return outputDto;
    }

    @Override
    public List<ScmSeriesListOutputDto> list(ScmSeriesQueryListInputDto inputDto) {
        Set<String> backCategoryIdIn = null;
        if (CollectionUtil.isNotEmpty(inputDto.getBackCategoryIdSet())) {
            backCategoryIdIn = cacheScmBackCategory.recursionSubIdSet(inputDto.getBackCategoryIdSet());
            if (backCategoryIdIn.isEmpty()) {
                return List.of();
            }
        }

        List<ScmSeriesEntity> entityList = seriesDao.list(inputDto, backCategoryIdIn);
        if (CollectionUtil.isEmpty(entityList)) {
            return List.of();
        }

        List<ScmSeriesListOutputDto> records = entityList.stream()
                .map(entity -> JSONUtil.toBean(JSONUtil.toJsonStr(entity), ScmSeriesListOutputDto.class))
                .collect(Collectors.toList());

        Set<String> seriesIdSet = records.stream()
                .map(ScmSeriesListOutputDto::getId)
                .collect(Collectors.toSet());
        Map<String, Long> countMap = relationDao.countBySeriesIdSet(seriesIdSet).stream()
                .collect(Collectors.toMap(IdCountDto::getId, IdCountDto::getCount, (a, b) -> a));
        for (ScmSeriesListOutputDto record : records) {
            record.setBackCategoryNumber(countMap.getOrDefault(record.getId(), 0L).intValue());
        }
        return records;
    }

    @Override
    public List<ScmSeriesListOutputDto> listByIdSet(IdSetRequest request) {
        if (null == request || CollectionUtil.isEmpty(request.getIdSet())) {
            return List.of();
        }
        List<ScmSeriesEntity> entityList = seriesDao.listByIdSet(request.getIdSet());
        if (CollectionUtil.isEmpty(entityList)) {
            return List.of();
        }
        return entityList.stream()
                .map(entity -> JSONUtil.toBean(JSONUtil.toJsonStr(entity), ScmSeriesListOutputDto.class))
                .collect(Collectors.toList());
    }

    /**
     * 全量替换系列与后台分类的关联
     */
    private void replaceBackCategoryRelation(String seriesId,
                                             List<ScmSeriesBackCategoryItemDto> itemList) {
        List<ScmSeriesBackCategoryItemDto> safeList =
                CollectionUtil.isEmpty(itemList) ? List.of() : itemList;

        Map<String, ScmSeriesBackCategoryItemDto> itemMap = new LinkedHashMap<>(safeList.size());
        for (ScmSeriesBackCategoryItemDto item : safeList) {
            if (StrUtil.isBlank(item.getBackCategoryId())) {
                continue;
            }
            if (itemMap.put(item.getBackCategoryId(), item) != null) {
                throw new ScmBusinessException(
                        "scm.series.service.relation.backCategoryRepeat", "后台分类不能重复");
            }
        }

        if (!itemMap.isEmpty()) {
            ScmBackCategoryTreeSimpleOutputDto tree = cacheScmBackCategory.treeSimple();
            Map<String, List<ScmBackCategoryTreeSimpleOutputDto>> parentNodeListMap =
                    TreeUtil.getParentNodeListMap(tree, itemMap.keySet());
            for (String backCategoryId : itemMap.keySet()) {
                if (CollectionUtil.isEmpty(parentNodeListMap.get(backCategoryId))) {
                    throw new ScmBusinessException(
                            "scm.series.service.relation.backCategoryNotExists", "后台分类不存在");
                }
            }
        }

        relationDao.deleteBySeriesId(seriesId);
        if (itemMap.isEmpty()) {
            return;
        }

        List<ScmBackCategorySeriesRelationEntity> relations = new ArrayList<>(itemMap.size());
        for (ScmSeriesBackCategoryItemDto item : itemMap.values()) {
            ScmBackCategorySeriesRelationEntity relation = new ScmBackCategorySeriesRelationEntity();
            relation.setSeriesId(seriesId);
            relation.setBackCategoryId(item.getBackCategoryId());
            relation.setSort(item.getSort());
            relations.add(relation);
        }
        relationDao.insertBatch(relations);
    }
}
