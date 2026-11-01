package com.machine.client.scm.brand;

import com.machine.client.scm.brand.dto.output.ScmBrandConfigBackCategoryRelationOutputDto;
import com.machine.sdk.base.config.OpenFeignMinTimeConfig;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.request.IdSetRequest;
import jakarta.validation.Valid;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Map;

@FeignClient(name = "machine-scm-service",
        path = "machine-scm-service/server/scm/brand/back_category_brand_relation",
        configuration = OpenFeignMinTimeConfig.class)
public interface IScmBackCategoryBrandRelationClient {

    @PostMapping("list_by_brandId")
    List<ScmBrandConfigBackCategoryRelationOutputDto> listByBrandId(@RequestBody @Valid IdRequest request);

    @PostMapping("list_by_back_category")
    List<ScmBrandConfigBackCategoryRelationOutputDto> listByBackCategoryId(@RequestBody @Valid IdRequest request);

    @PostMapping("map_back_category_count")
    Map<String, Integer> mapBackCategoryCountByBrandIdSet(@RequestBody @Valid IdSetRequest request);

    @PostMapping("map_brand_count")
    Map<String, Integer> mapBrandCountByBackCategoryIdSet(@RequestBody @Valid IdSetRequest request);

}
