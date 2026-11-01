package com.machine.service.scm.brand.server;

import com.machine.client.scm.brand.IScmBackCategoryBrandRelationClient;
import com.machine.client.scm.brand.dto.output.ScmBrandConfigBackCategoryRelationOutputDto;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.request.IdSetRequest;
import com.machine.service.scm.brand.service.IScmBackCategoryBrandRelationService;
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
@RequestMapping("server/scm/brand/back_category_brand_relation")
public class ScmBackCategoryBrandRelationServer implements IScmBackCategoryBrandRelationClient {

    @Autowired
    private IScmBackCategoryBrandRelationService backCategoryBrandRelationService;

    @Override
    @PostMapping("list_by_brandId")
    public List<ScmBrandConfigBackCategoryRelationOutputDto> listByBrandId(
            @RequestBody @Validated IdRequest request) {
        return backCategoryBrandRelationService.listByBrandId(request);
    }

    @Override
    @PostMapping("list_by_back_category")
    public List<ScmBrandConfigBackCategoryRelationOutputDto> listByBackCategoryId(
            @RequestBody @Validated IdRequest request) {
        return backCategoryBrandRelationService.listByBackCategoryId(request);
    }

    @Override
    @PostMapping("map_back_category_count")
    public Map<String, Integer> mapBackCategoryCountByBrandIdSet(@RequestBody @Validated IdSetRequest request) {
        return backCategoryBrandRelationService.mapBackCategoryCountByBrandIdSet(request);
    }

    @Override
    @PostMapping("map_brand_count")
    public Map<String, Integer> mapBrandCountByBackCategoryIdSet(@RequestBody @Validated IdSetRequest request) {
        return backCategoryBrandRelationService.mapBrandCountByBackCategoryIdSet(request);
    }
}
