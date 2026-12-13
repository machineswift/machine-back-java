package com.machine.service.scm.category.service;

import com.machine.client.scm.category.dto.output.ScmBackCategoryFrontRelationDetailOutputDto;
import com.machine.client.scm.category.dto.output.ScmBackCategoryFrontRelationListOutputDto;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.request.IdSetRequest;

import java.util.List;
import java.util.Map;

public interface IScmBackCategoryFrontRelationService {

    ScmBackCategoryFrontRelationDetailOutputDto getById(IdRequest request);

    List<ScmBackCategoryFrontRelationListOutputDto> listAll();

    List<ScmBackCategoryFrontRelationListOutputDto> listByFrontCategoryId(IdRequest request);

    List<ScmBackCategoryFrontRelationListOutputDto> listByBackCategoryId(IdRequest request);

    /**
     * 按前台分类统计关联的后台分类数量
     */
    Map<String, Integer> mapBackCategoryCountByFrontCategoryIdSet(IdSetRequest request);

    /**
     * 按后台分类统计关联的前台分类数量
     */
    Map<String, Integer> mapFrontCategoryCountByBackCategoryIdSet(IdSetRequest request);

}