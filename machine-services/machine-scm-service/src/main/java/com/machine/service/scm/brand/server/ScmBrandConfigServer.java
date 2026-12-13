package com.machine.service.scm.brand.server;

import cn.hutool.json.JSONUtil;
import com.machine.client.scm.brand.IScmBrandConfigClient;
import com.machine.client.scm.brand.dto.input.ScmBrandConfigCreateInputDto;
import com.machine.client.scm.brand.dto.input.ScmBrandConfigQueryPageInputDto;
import com.machine.client.scm.brand.dto.input.ScmBrandConfigUpdateBackCategoryInputDto;
import com.machine.client.scm.brand.dto.input.ScmBrandConfigUpdateInputDto;
import com.machine.client.scm.brand.dto.input.ScmBrandConfigUpdateStatusInputDto;
import com.machine.client.scm.brand.dto.output.ScmBrandConfigDetailOutputDto;
import com.machine.client.scm.brand.dto.output.ScmBrandConfigIndexDocOutputDto;
import com.machine.client.scm.brand.dto.output.ScmBrandConfigListOutputDto;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.request.IdSetRequest;
import com.machine.sdk.base.model.response.PageResponse;
import com.machine.service.scm.brand.service.IScmBrandConfigService;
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
@RequestMapping("server/scm/brand/brand_config")
public class ScmBrandConfigServer implements IScmBrandConfigClient {

    @Autowired
    private IScmBrandConfigService brandConfigService;

    @Override
    @PostMapping("create")
    public String create(@RequestBody @Validated ScmBrandConfigCreateInputDto inputDto) {
        log.info("创建品牌配置，inputDto={}", JSONUtil.toJsonStr(inputDto));
        return brandConfigService.create(inputDto);
    }

    @Override
    @PostMapping("delete")
    public void deleteById(@RequestBody @Validated IdRequest request) {
        log.info("删除品牌配置，id={}", request.getId());
        brandConfigService.deleteById(request);
    }

    @Override
    @PostMapping("update")
    public void update(@RequestBody @Validated ScmBrandConfigUpdateInputDto inputDto) {
        log.info("修改品牌配置，inputDto={}", JSONUtil.toJsonStr(inputDto));
        brandConfigService.update(inputDto);
    }

    @Override
    @PostMapping("update_status")
    public void updateStatus(@RequestBody @Validated ScmBrandConfigUpdateStatusInputDto inputDto) {
        log.info("修改品牌配置状态，inputDto={}", JSONUtil.toJsonStr(inputDto));
        brandConfigService.updateStatus(inputDto);
    }

    @Override
    @PostMapping("update_back_category")
    public void updateBackCategory(@RequestBody @Validated ScmBrandConfigUpdateBackCategoryInputDto inputDto) {
        log.info("修改品牌配置关联后台分类，inputDto={}", JSONUtil.toJsonStr(inputDto));
        brandConfigService.updateBackCategory(inputDto);
    }

    @Override
    @PostMapping("detail")
    public ScmBrandConfigDetailOutputDto getById(@RequestBody @Validated IdRequest request) {
        return brandConfigService.getById(request);
    }

    @Override
    @PostMapping("select_page")
    public PageResponse<ScmBrandConfigListOutputDto> selectPage(
            @RequestBody @Validated ScmBrandConfigQueryPageInputDto inputDto) {
        return brandConfigService.selectPage(inputDto);
    }

    @Override
    @PostMapping("list_by_brand_id_set")
    public List<ScmBrandConfigListOutputDto> listByBrandIdSet(@RequestBody @Validated IdSetRequest request) {
        return brandConfigService.listByBrandIdSet(request);
    }

    @Override
    @PostMapping("map_index_doc_by_id_set")
    public Map<String, ScmBrandConfigIndexDocOutputDto> mapIndexDocByIdSet(@RequestBody @Validated IdSetRequest request) {
        return brandConfigService.mapIndexDocByIdSet(request);
    }
}
