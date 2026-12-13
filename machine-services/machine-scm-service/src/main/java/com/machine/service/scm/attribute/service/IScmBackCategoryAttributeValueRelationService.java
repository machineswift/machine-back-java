package com.machine.service.scm.attribute.service;

import com.machine.client.scm.attribute.dto.output.ScmBackCategoryAttributeValueRelationDetailOutputDto;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.request.IdSetRequest;

import java.util.List;
import java.util.Map;

public interface IScmBackCategoryAttributeValueRelationService {

    /**
     * 按属性值查询关联的后台分类
     */
    List<ScmBackCategoryAttributeValueRelationDetailOutputDto> listByAttributeValueId(IdRequest request);

    /**
     * 按后台分类查询关联的属性值
     */
    List<ScmBackCategoryAttributeValueRelationDetailOutputDto> listByBackCategoryId(IdRequest request);

    /**
     * 按属性值ID集合统计关联的后台分类数
     */
    Map<String, Integer> mapBackCategoryCountByAttributeValueIdSet(IdSetRequest request);

}
