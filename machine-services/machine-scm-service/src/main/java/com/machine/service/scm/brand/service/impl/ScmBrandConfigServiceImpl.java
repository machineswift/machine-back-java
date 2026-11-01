package com.machine.service.scm.brand.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.machine.client.data.brand.IDataBrandClient;
import com.machine.client.scm.brand.dto.ScmBrandConfigBackCategoryItemDto;
import com.machine.client.scm.brand.dto.input.ScmBrandConfigCreateInputDto;
import com.machine.client.scm.brand.dto.input.ScmBrandConfigQueryPageInputDto;
import com.machine.client.scm.brand.dto.input.ScmBrandConfigUpdateBackCategoryInputDto;
import com.machine.client.scm.brand.dto.input.ScmBrandConfigUpdateInputDto;
import com.machine.client.scm.brand.dto.input.ScmBrandConfigUpdateStatusInputDto;
import com.machine.client.scm.brand.dto.output.ScmBrandConfigDetailOutputDto;
import com.machine.client.scm.brand.dto.output.ScmBrandConfigListOutputDto;
import com.machine.sdk.base.envm.StatusEnum;
import com.machine.sdk.base.exception.scm.ScmBusinessException;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.response.PageResponse;
import com.machine.sdk.base.tool.TreeUtil;
import com.machine.service.scm.brand.dao.IScmBackCategoryBrandRelationDao;
import com.machine.service.scm.brand.dao.IScmBrandConfigDao;
import com.machine.service.scm.brand.dao.entity.ScmBackCategoryBrandRelationEntity;
import com.machine.service.scm.brand.dao.entity.ScmBrandConfigEntity;
import com.machine.service.scm.brand.service.IScmBrandConfigService;
import com.machine.client.scm.category.dto.output.ScmBackCategoryTreeSimpleOutputDto;
import com.machine.starter.redis.cache.scm.RedisScmBackCategoryCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ScmBrandConfigServiceImpl implements IScmBrandConfigService {

    @Autowired
    private IScmBrandConfigDao brandConfigDao;

    @Autowired
    private IScmBackCategoryBrandRelationDao relationDao;

    @Autowired
    private IDataBrandClient dataBrandClient;

    @Autowired
    private RedisScmBackCategoryCache cacheScmBackCategory;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String create(ScmBrandConfigCreateInputDto inputDto) {
        if (dataBrandClient.detail(new IdRequest(inputDto.getBrandId())) == null) {
            throw new ScmBusinessException("scm.brandConfig.service.create.brandNotExists", "品牌不存在");
        }
        if (brandConfigDao.getByBrandId(inputDto.getBrandId()) != null) {
            throw new ScmBusinessException("scm.brandConfig.service.create.alreadyExists", "该品牌已存在配置");
        }
        ScmBrandConfigEntity entity = new ScmBrandConfigEntity();
        entity.setBrandId(inputDto.getBrandId());
        entity.setStatus(inputDto.getStatus());
        entity.setFeatures(inputDto.getFeatures());
        return brandConfigDao.insert(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteById(IdRequest request) {
        ScmBrandConfigEntity entity = brandConfigDao.getById(request.getId());
        if (entity == null) {
            return;
        }
        if (StatusEnum.ENABLE.equals(entity.getStatus())) {
            throw new ScmBusinessException("scm.brandConfig.service.delete.enableStatus", "启用状态不能删除");
        }
        if (relationDao.countByBrandId(entity.getBrandId()) > 0) {
            throw new ScmBusinessException("scm.brandConfig.service.delete.boundBackCategory", "已关联后台分类，不能删除");
        }
        brandConfigDao.deleteById(request.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(ScmBrandConfigUpdateInputDto inputDto) {
        ScmBrandConfigEntity entity = brandConfigDao.getById(inputDto.getId());
        if (entity == null) {
            throw new ScmBusinessException("scm.brandConfig.service.update.notExists", "品牌配置不存在");
        }
        entity.setFeatures(inputDto.getFeatures());
        brandConfigDao.updateById(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(ScmBrandConfigUpdateStatusInputDto inputDto) {
        ScmBrandConfigEntity entity = brandConfigDao.getById(inputDto.getId());
        if (entity == null) {
            throw new ScmBusinessException("scm.brandConfig.service.updateStatus.notExists", "品牌配置不存在");
        }
        entity.setStatus(inputDto.getStatus());
        brandConfigDao.updateById(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateBackCategory(ScmBrandConfigUpdateBackCategoryInputDto inputDto) {
        ScmBrandConfigEntity brandConfig = brandConfigDao.getByBrandId(inputDto.getBrandId());
        if (brandConfig == null) {
            throw new ScmBusinessException("scm.brandConfig.service.updateBackCategory.notExists", "品牌配置不存在");
        }

        List<ScmBrandConfigBackCategoryItemDto> itemList =
                CollectionUtil.isEmpty(inputDto.getBackCategoryItemList())
                        ? List.of() : inputDto.getBackCategoryItemList();

        Map<String, ScmBrandConfigBackCategoryItemDto> itemMap = new LinkedHashMap<>(itemList.size());
        for (ScmBrandConfigBackCategoryItemDto item : itemList) {
            if (StrUtil.isBlank(item.getBackCategoryId())) {
                continue;
            }
            if (itemMap.put(item.getBackCategoryId(), item) != null) {
                throw new ScmBusinessException(
                        "scm.brandConfig.service.updateBackCategory.backCategoryRepeat", "后台分类不能重复");
            }
        }
        Set<String> backCategoryIdSet = itemMap.keySet();

        if (CollectionUtil.isNotEmpty(backCategoryIdSet)) {
            ScmBackCategoryTreeSimpleOutputDto tree = cacheScmBackCategory.treeSimple();
            Map<String, List<ScmBackCategoryTreeSimpleOutputDto>> parentNodeListMap =
                    TreeUtil.getParentNodeListMap(tree, backCategoryIdSet);
            for (String backCategoryId : backCategoryIdSet) {
                List<ScmBackCategoryTreeSimpleOutputDto> parentNodeList = parentNodeListMap.get(backCategoryId);
                if (CollectionUtil.isEmpty(parentNodeList)) {
                    throw new ScmBusinessException(
                            "scm.brandConfig.service.updateBackCategory.backCategoryNotExists", "后台分类不存在");
                }
                boolean overlap = parentNodeList.stream()
                        .map(ScmBackCategoryTreeSimpleOutputDto::getId)
                        .anyMatch(id -> !id.equals(backCategoryId) && backCategoryIdSet.contains(id));
                if (overlap) {
                    throw new ScmBusinessException(
                            "scm.brandConfig.service.updateBackCategory.backCategoryOverlap",
                            "关联的后台分类不能存在父子关系");
                }
            }
        }

        relationDao.deleteByBrandId(inputDto.getBrandId());
        if (CollectionUtil.isEmpty(itemMap)) {
            return;
        }

        List<ScmBackCategoryBrandRelationEntity> relations = new ArrayList<>(itemMap.size());
        for (ScmBrandConfigBackCategoryItemDto item : itemMap.values()) {
            ScmBackCategoryBrandRelationEntity relation = new ScmBackCategoryBrandRelationEntity();
            relation.setBrandId(inputDto.getBrandId());
            relation.setBackCategoryId(item.getBackCategoryId());
            relation.setStatus(StatusEnum.ENABLE);
            relation.setRequiredFlag(item.getRequiredFlag());
            relation.setDisplayFlag(item.getDisplayFlag());
            relation.setSearchableFlag(item.getSearchableFlag());
            relation.setRecommendFlag(item.getRecommendFlag());
            relation.setSort(item.getSort());
            relation.setFeatures(item.getFeatures());
            relations.add(relation);
        }
        relationDao.insertBatch(relations);
    }

    @Override
    public ScmBrandConfigDetailOutputDto getById(IdRequest request) {
        ScmBrandConfigEntity entity = brandConfigDao.getById(request.getId());
        if (entity == null) {
            return null;
        }
        return JSONUtil.toBean(JSONUtil.toJsonStr(entity), ScmBrandConfigDetailOutputDto.class);
    }

    @Override
    public PageResponse<ScmBrandConfigListOutputDto> selectPage(ScmBrandConfigQueryPageInputDto inputDto) {
        Set<String> backCategoryIdIn = null;
        if (CollectionUtil.isNotEmpty(inputDto.getBackCategoryIdSet())) {
            backCategoryIdIn = new HashSet<>();
            for (String backCategoryId : inputDto.getBackCategoryIdSet()) {
                backCategoryIdIn.addAll(cacheScmBackCategory.recursionSubId(backCategoryId));
            }
            if (backCategoryIdIn.isEmpty()) {
                return new PageResponse<>(inputDto.getCurrent(), inputDto.getSize(), 0L);
            }
        }

        IPage<ScmBrandConfigEntity> page = brandConfigDao.selectPage(inputDto, backCategoryIdIn);
        if (CollectionUtil.isEmpty(page.getRecords())) {
            return new PageResponse<>(page.getCurrent(), page.getSize(), page.getTotal());
        }
        List<ScmBrandConfigListOutputDto> records = page.getRecords().stream()
                .map(entity -> JSONUtil.toBean(JSONUtil.toJsonStr(entity), ScmBrandConfigListOutputDto.class))
                .collect(Collectors.toList());
        return new PageResponse<>(page.getCurrent(), page.getSize(), page.getTotal(), records);
    }

}
