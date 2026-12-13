package com.machine.client.search.brand;

import com.machine.client.search.brand.dto.input.BrandSearchPageInputDto;
import com.machine.client.search.brand.dto.output.BrandSearchDocOutputDto;
import com.machine.sdk.base.config.OpenFeignMaxTimeConfig;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.response.PageResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name = "machine-search-service",
        path = "machine-search-service/server/search/brand",
        configuration = OpenFeignMaxTimeConfig.class)
public interface ISearchBrandClient {

    @PostMapping("sync")
    void sync(@RequestBody @Validated BrandSearchDocOutputDto document);

    @PostMapping("delete")
    void delete(@RequestBody @Validated IdRequest request);

    @PostMapping("reconcile")
    void reconcile();

    /**
     * 分页查询品牌ID（有序），total 为该条件下的总数
     */
    @PostMapping("page_ids")
    PageResponse<String> pageIds(@RequestBody @Validated BrandSearchPageInputDto inputDto);

}
