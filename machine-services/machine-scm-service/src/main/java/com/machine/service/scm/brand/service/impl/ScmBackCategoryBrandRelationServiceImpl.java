package com.machine.service.scm.brand.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import com.machine.client.scm.brand.dto.output.ScmBrandConfigBackCategoryRelationOutputDto;
import com.machine.sdk.base.model.dto.IdCountDto;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.request.IdSetRequest;
import com.machine.service.scm.brand.dao.IScmBackCategoryBrandRelationDao;
import com.machine.service.scm.brand.service.IScmBackCategoryBrandRelationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ScmBackCategoryBrandRelationServiceImpl implements IScmBackCategoryBrandRelationService {

    @Autowired
    private IScmBackCategoryBrandRelationDao relationDao;

    @Override
    public List<ScmBrandConfigBackCategoryRelationOutputDto> listByBrandId(IdRequest request) {
        return relationDao.listByBrandId(request.getId()).stream()
                .map(entity -> JSONUtil.toBean(JSONUtil.toJsonStr(entity),
                        ScmBrandConfigBackCategoryRelationOutputDto.class))
                .collect(Collectors.toList());
    }

    @Override
    public List<ScmBrandConfigBackCategoryRelationOutputDto> listByBackCategoryId(IdRequest request) {
        return relationDao.listByBackCategoryId(request.getId()).stream()
                .map(entity -> JSONUtil.toBean(JSONUtil.toJsonStr(entity),
                        ScmBrandConfigBackCategoryRelationOutputDto.class))
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, Integer> mapBackCategoryCountByBrandIdSet(IdSetRequest request) {
        if (CollectionUtil.isEmpty(request.getIdSet())) {
            return Map.of();
        }
        return toCountMap(relationDao.countBackCategoryByBrandIdSet(request.getIdSet()));
    }

    @Override
    public Map<String, Integer> mapBrandCountByBackCategoryIdSet(IdSetRequest request) {
        if (CollectionUtil.isEmpty(request.getIdSet())) {
            return Map.of();
        }
        return toCountMap(relationDao.countBrandByBackCategoryIdSet(request.getIdSet()));
    }

    private Map<String, Integer> toCountMap(List<IdCountDto> countDtoList) {
        if (CollectionUtil.isEmpty(countDtoList)) {
            return Map.of();
        }
        return countDtoList.stream()
                .collect(Collectors.toMap(IdCountDto::getId, dto -> dto.getCount().intValue()));
    }
}
