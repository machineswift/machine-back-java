package com.machine.service.search.brand.service;

import com.machine.client.search.brand.dto.input.BrandSearchPageInputDto;
import com.machine.client.search.brand.dto.output.BrandSearchDocOutputDto;
import com.machine.sdk.base.model.response.PageResponse;


public interface ISearchBrandService {

    void syncDocument(BrandSearchDocOutputDto document);

    void delete(String brandId);

    void reconcile();

    PageResponse<String> pageIds(BrandSearchPageInputDto inputDto);

}
