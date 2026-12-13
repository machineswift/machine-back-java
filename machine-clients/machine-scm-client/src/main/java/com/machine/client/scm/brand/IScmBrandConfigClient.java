package com.machine.client.scm.brand;

import com.machine.client.scm.brand.dto.input.ScmBrandConfigCreateInputDto;
import com.machine.client.scm.brand.dto.input.ScmBrandConfigQueryPageInputDto;
import com.machine.client.scm.brand.dto.input.ScmBrandConfigUpdateBackCategoryInputDto;
import com.machine.client.scm.brand.dto.input.ScmBrandConfigUpdateInputDto;
import com.machine.client.scm.brand.dto.input.ScmBrandConfigUpdateStatusInputDto;
import com.machine.client.scm.brand.dto.output.ScmBrandConfigDetailOutputDto;
import com.machine.client.scm.brand.dto.output.ScmBrandConfigIndexDocOutputDto;
import com.machine.client.scm.brand.dto.output.ScmBrandConfigListOutputDto;
import com.machine.sdk.base.config.OpenFeignMinTimeConfig;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.request.IdSetRequest;
import com.machine.sdk.base.model.response.PageResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import jakarta.validation.Valid;

import java.util.List;
import java.util.Map;

@FeignClient(name = "machine-scm-service",
        path = "machine-scm-service/server/scm/brand/brand_config",
        configuration = OpenFeignMinTimeConfig.class)
public interface IScmBrandConfigClient {

    @PostMapping("create")
    String create(@RequestBody @Valid ScmBrandConfigCreateInputDto inputDto);

    @PostMapping("delete")
    void deleteById(@RequestBody @Valid IdRequest request);

    @PostMapping("update")
    void update(@RequestBody @Valid ScmBrandConfigUpdateInputDto inputDto);

    @PostMapping("update_status")
    void updateStatus(@RequestBody @Valid ScmBrandConfigUpdateStatusInputDto inputDto);

    @PostMapping("update_back_category")
    void updateBackCategory(@RequestBody @Valid ScmBrandConfigUpdateBackCategoryInputDto inputDto);

    @PostMapping("detail")
    ScmBrandConfigDetailOutputDto getById(@RequestBody @Valid IdRequest request);

    @PostMapping("select_page")
    PageResponse<ScmBrandConfigListOutputDto> selectPage(@RequestBody @Valid ScmBrandConfigQueryPageInputDto inputDto);

    @PostMapping("list_by_brand_id_set")
    List<ScmBrandConfigListOutputDto> listByBrandIdSet(@RequestBody @Valid IdSetRequest request);

    @PostMapping("map_index_doc_by_id_set")
    Map<String, ScmBrandConfigIndexDocOutputDto> mapIndexDocByIdSet(@RequestBody @Valid IdSetRequest request);
}
