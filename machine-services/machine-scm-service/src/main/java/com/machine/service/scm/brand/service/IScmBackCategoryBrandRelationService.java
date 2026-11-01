package com.machine.service.scm.brand.service;

import com.machine.client.scm.brand.dto.output.ScmBrandConfigBackCategoryRelationOutputDto;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.request.IdSetRequest;

import java.util.List;
import java.util.Map;

public interface IScmBackCategoryBrandRelationService {

    List<ScmBrandConfigBackCategoryRelationOutputDto> listByBrandId(IdRequest request);

    List<ScmBrandConfigBackCategoryRelationOutputDto> listByBackCategoryId(IdRequest request);

    Map<String, Integer> mapBackCategoryCountByBrandIdSet(IdSetRequest request);

    Map<String, Integer> mapBrandCountByBackCategoryIdSet(IdSetRequest request);

}
