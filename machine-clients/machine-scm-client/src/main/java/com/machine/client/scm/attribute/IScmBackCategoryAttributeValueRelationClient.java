package com.machine.client.scm.attribute;

import com.machine.client.scm.attribute.dto.output.ScmBackCategoryAttributeValueRelationDetailOutputDto;
import com.machine.sdk.base.config.OpenFeignMinTimeConfig;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.request.IdSetRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

@FeignClient(name = "machine-scm-service", path = "machine-scm-service/server/scm/attribute/back_category_attribute_value_relation",
        configuration = OpenFeignMinTimeConfig.class)
public interface IScmBackCategoryAttributeValueRelationClient {

    @PostMapping("list_by_attribute_value")
    List<ScmBackCategoryAttributeValueRelationDetailOutputDto> listByAttributeValueId(@RequestBody @Valid IdRequest request);

    @PostMapping("list_by_back_category")
    List<ScmBackCategoryAttributeValueRelationDetailOutputDto> listByBackCategoryId(@RequestBody @Valid IdRequest request);

    @PostMapping("map_back_category_count")
    Map<String, Integer> mapBackCategoryCountByAttributeValueIdSet(@RequestBody @Valid IdSetRequest request);
}
