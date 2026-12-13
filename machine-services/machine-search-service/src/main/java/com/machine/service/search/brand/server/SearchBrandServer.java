package com.machine.service.search.brand.server;

import cn.hutool.json.JSONUtil;
import com.machine.client.search.brand.ISearchBrandClient;
import com.machine.client.search.brand.dto.input.BrandSearchPageInputDto;
import com.machine.client.search.brand.dto.output.BrandSearchDocOutputDto;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.response.PageResponse;
import com.machine.service.search.brand.service.ISearchBrandService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("server/search/brand")
public class SearchBrandServer implements ISearchBrandClient {

    @Autowired
    private ISearchBrandService searchBrandService;

    @Override
    @PostMapping("sync")
    public void sync(@RequestBody @Validated BrandSearchDocOutputDto document) {
        log.info("同步品牌索引文档，brandId={}", null == document ? null : document.getBrandId());
        searchBrandService.syncDocument(document);
    }

    @Override
    @PostMapping("delete")
    public void delete(@RequestBody @Validated IdRequest request) {
        log.info("删除品牌索引文档，brandId={}", request.getId());
        searchBrandService.delete(request.getId());
    }

    @Override
    @PostMapping("reconcile")
    public void reconcile() {
        log.info("触发品牌索引对账");
        searchBrandService.reconcile();
    }

    @Override
    @PostMapping("page_ids")
    public PageResponse<String> pageIds(@RequestBody @Validated BrandSearchPageInputDto inputDto) {
        log.info("品牌搜索分页查询ID，inputDto={}", JSONUtil.toJsonStr(inputDto));
        return searchBrandService.pageIds(inputDto);
    }

}