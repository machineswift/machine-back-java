package com.machine.service.scm.attribute.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import com.machine.client.scm.attribute.dto.output.ScmBackCategoryAttributeValueRelationDetailOutputDto;
import com.machine.sdk.base.model.dto.IdCountDto;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.request.IdSetRequest;
import com.machine.service.scm.attribute.dao.IScmBackCategoryAttributeValueRelationDao;
import com.machine.service.scm.attribute.service.IScmBackCategoryAttributeValueRelationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ScmBackCategoryAttributeValueRelationServiceImpl implements IScmBackCategoryAttributeValueRelationService {

    @Autowired
    private IScmBackCategoryAttributeValueRelationDao relationDao;

    @Override
    public List<ScmBackCategoryAttributeValueRelationDetailOutputDto> listByAttributeValueId(IdRequest request) {
        return JSONUtil.toList(
                JSONUtil.toJsonStr(relationDao.listByAttributeValueIdSet(Set.of(request.getId()))),
                ScmBackCategoryAttributeValueRelationDetailOutputDto.class);
    }

    @Override
    public List<ScmBackCategoryAttributeValueRelationDetailOutputDto> listByBackCategoryId(IdRequest request) {
        return JSONUtil.toList(
                JSONUtil.toJsonStr(relationDao.listByBackCategoryIdSet(Set.of(request.getId()))),
                ScmBackCategoryAttributeValueRelationDetailOutputDto.class);
    }

    @Override
    public Map<String, Integer> mapBackCategoryCountByAttributeValueIdSet(IdSetRequest request) {
        if (CollectionUtil.isEmpty(request.getIdSet())) {
            return Map.of();
        }
        List<IdCountDto> countDtoList =
                relationDao.countBackCategoryByAttributeValueIdSet(request.getIdSet());
        if (CollectionUtil.isEmpty(countDtoList)) {
            return Map.of();
        }
        return countDtoList.stream()
                .collect(Collectors.toMap(IdCountDto::getId, dto -> dto.getCount().intValue()));
    }

}
