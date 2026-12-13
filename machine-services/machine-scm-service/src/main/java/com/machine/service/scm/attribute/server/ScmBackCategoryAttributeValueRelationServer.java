package com.machine.service.scm.attribute.server;

import com.machine.client.scm.attribute.IScmBackCategoryAttributeValueRelationClient;
import com.machine.client.scm.attribute.dto.output.ScmBackCategoryAttributeValueRelationDetailOutputDto;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.request.IdSetRequest;
import com.machine.service.scm.attribute.service.IScmBackCategoryAttributeValueRelationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("server/scm/attribute/back_category_attribute_value_relation")
public class ScmBackCategoryAttributeValueRelationServer implements IScmBackCategoryAttributeValueRelationClient {

    @Autowired
    private IScmBackCategoryAttributeValueRelationService relationService;

    @Override
    @PostMapping("list_by_attribute_value")
    public List<ScmBackCategoryAttributeValueRelationDetailOutputDto> listByAttributeValueId(
            @RequestBody @Validated IdRequest request) {
        log.info("查询属性值关联的后台分类，attributeValueId={}", request.getId());
        return relationService.listByAttributeValueId(request);
    }

    @Override
    @PostMapping("list_by_back_category")
    public List<ScmBackCategoryAttributeValueRelationDetailOutputDto> listByBackCategoryId(
            @RequestBody @Validated IdRequest request) {
        log.info("查询后台分类关联的属性值，backCategoryId={}", request.getId());
        return relationService.listByBackCategoryId(request);
    }

    @Override
    @PostMapping("map_back_category_count")
    public Map<String, Integer> mapBackCategoryCountByAttributeValueIdSet(@RequestBody @Validated IdSetRequest request) {
        return relationService.mapBackCategoryCountByAttributeValueIdSet(request);
    }
}
