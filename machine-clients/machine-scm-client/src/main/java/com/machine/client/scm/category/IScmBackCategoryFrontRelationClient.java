package com.machine.client.scm.category;

import com.machine.client.scm.category.dto.output.ScmBackCategoryFrontRelationDetailOutputDto;
import com.machine.client.scm.category.dto.output.ScmBackCategoryFrontRelationListOutputDto;
import com.machine.sdk.base.config.OpenFeignMinTimeConfig;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.request.IdSetRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import jakarta.validation.Valid;

import java.util.List;
import java.util.Map;

@FeignClient(name = "machine-scm-service", path = "machine-scm-service/server/scm/category/back_category_front_relation",
        configuration = OpenFeignMinTimeConfig.class)
public interface IScmBackCategoryFrontRelationClient {

    @PostMapping("detail")
    ScmBackCategoryFrontRelationDetailOutputDto getById(@RequestBody @Valid IdRequest request);

    @GetMapping("listAll")
    List<ScmBackCategoryFrontRelationListOutputDto> listAll();

    @PostMapping("list_by_frontCategoryId")
    List<ScmBackCategoryFrontRelationListOutputDto> listByFrontCategoryId(@RequestBody @Valid IdRequest request);

    @PostMapping("list_by_backCategoryId")
    List<ScmBackCategoryFrontRelationListOutputDto> listByBackCategoryId(@RequestBody @Valid IdRequest request);

    /**
     * 按前台分类统计关联的后台分类数量
     */
    @PostMapping("map_back_category_count")
    Map<String, Integer> mapBackCategoryCountByFrontCategoryIdSet(@RequestBody @Valid IdSetRequest request);

    /**
     * 按后台分类统计关联的前台分类数量
     */
    @PostMapping("map_front_category_count")
    Map<String, Integer> mapFrontCategoryCountByBackCategoryIdSet(@RequestBody @Valid IdSetRequest request);

}