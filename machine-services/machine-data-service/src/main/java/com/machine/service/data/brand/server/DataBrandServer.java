package com.machine.service.data.brand.server;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.machine.client.data.brand.IDataBrandClient;
import com.machine.client.data.brand.dto.input.DataBrandCreateInputDto;
import com.machine.client.data.brand.dto.input.DataBrandIndexDocQueryInputDto;
import com.machine.client.data.brand.dto.input.DataBrandQueryChildrenInputDto;
import com.machine.client.data.brand.dto.input.DataBrandQueryPageInputDto;
import com.machine.client.data.brand.dto.input.DataBrandUpdateCategoryInputDto;
import com.machine.client.data.brand.dto.input.DataBrandUpdateInputDto;
import com.machine.client.data.brand.dto.input.DataBrandUpdateLogoAttachmentIdInputDto;
import com.machine.client.data.brand.dto.input.DataBrandUpdateParentIdInputDto;
import com.machine.client.data.brand.dto.input.DataBrandUpdateStatusInputDto;
import com.machine.client.data.brand.dto.output.DataBrandDetailOutputDto;
import com.machine.client.data.brand.dto.output.DataBrandIndexDocOutputDto;
import com.machine.client.data.brand.dto.output.DataBrandIndexDocPageOutputDto;
import com.machine.client.data.brand.dto.output.DataBrandListOutputDto;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.request.IdSetRequest;
import com.machine.sdk.base.model.response.PageResponse;
import com.machine.service.data.brand.service.IDataBrandService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Slf4j
@RestController
@RequestMapping("server/data/brand")
public class DataBrandServer implements IDataBrandClient {

    @Autowired
    private IDataBrandService brandService;

    @Override
    @PostMapping("create")
    public String create(@RequestBody @Validated DataBrandCreateInputDto inputDto) {
        log.info("创建品牌， inputDto={}", JSONUtil.toJsonStr(inputDto));
        return brandService.create(inputDto);
    }

    @Override
    @PostMapping("delete")
    public int delete(@RequestBody @Validated IdRequest request) {
        log.info("删除品牌， inputDto={}", JSONUtil.toJsonStr(request));
        return brandService.delete(request);
    }

    @Override
    @PostMapping("update")
    public int update(@RequestBody @Validated DataBrandUpdateInputDto inputDto) {
        log.info("修改品牌， inputDto={}", JSONUtil.toJsonStr(inputDto));
        return brandService.update(inputDto);
    }

    @Override
    @PostMapping("update_status")
    public int updateStatus(@RequestBody @Validated DataBrandUpdateStatusInputDto inputDto) {
        log.info("修改品牌状态， inputDto={}", JSONUtil.toJsonStr(inputDto));
        return brandService.updateStatus(inputDto);
    }

    @Override
    @PostMapping("update_logo_attachmentId")
    public int updateLogoAttachmentId(@RequestBody @Validated DataBrandUpdateLogoAttachmentIdInputDto inputDto) {
        log.info("修改品牌LOGO附件， inputDto={}", JSONUtil.toJsonStr(inputDto));
        return brandService.updateLogoAttachmentId(inputDto);
    }

    @Override
    @PostMapping("update_parent")
    public int updateParent(@RequestBody @Validated DataBrandUpdateParentIdInputDto inputDto) {
        log.info("修改品牌父节， inputDto={}", JSONUtil.toJsonStr(inputDto));
        return brandService.updateParent(inputDto);
    }

    @Override
    @PostMapping("update_category")
    public void updateCategory(@RequestBody @Validated DataBrandUpdateCategoryInputDto inputDto) {
        log.info("修改品牌分类， inputDto={}", JSONUtil.toJsonStr(inputDto));
        brandService.updateCategory(inputDto);
    }

    @Override
    @PostMapping("exists")
    public boolean exists(@RequestBody @Validated IdRequest request) {
        return brandService.exists(request);
    }

    @Override
    @PostMapping("detail")
    public DataBrandDetailOutputDto detail(@RequestBody @Validated IdRequest request) {
        return brandService.detail(request);
    }

    @Override
    @PostMapping("list_ancestor")
    public List<DataBrandDetailOutputDto> listAncestorById(@RequestBody @Validated IdRequest request) {
        return brandService.listAncestorById(request);
    }

    @Override
    @PostMapping("list_has_children_idSet")
    public Set<String> listHasChildrenIdSet(@RequestBody @Validated IdSetRequest request) {
        return brandService.listHasChildrenIdSet(request);
    }

    @Override
    @PostMapping("map_by_idSet")
    public Map<String, DataBrandDetailOutputDto> mapByIdSet(@RequestBody @Validated IdSetRequest request) {
        return brandService.mapByIdSet(request);
    }

    @Override
    @PostMapping("get_index_doc")
    public DataBrandIndexDocOutputDto getIndexDoc(@RequestBody @Validated IdRequest request) {
        return brandService.getIndexDoc(request.getId());
    }

    @Override
    @PostMapping("list_index_doc_page")
    public DataBrandIndexDocPageOutputDto listIndexDocPage(@RequestBody @Validated DataBrandIndexDocQueryInputDto inputDto) {
        return brandService.listIndexDocPage(inputDto);
    }

    @Override
    @PostMapping("page")
    public PageResponse<DataBrandListOutputDto> page(@RequestBody @Validated DataBrandQueryPageInputDto inputDto) {
        Page<DataBrandListOutputDto> pageResult = brandService.page(inputDto);
        return new PageResponse<>(
                pageResult.getCurrent(),
                pageResult.getSize(),
                pageResult.getTotal(),
                pageResult.getRecords());
    }

    @Override
    @PostMapping("children_page")
    public PageResponse<DataBrandListOutputDto> childrenPage(@RequestBody @Validated DataBrandQueryChildrenInputDto inputDto) {
        Page<DataBrandListOutputDto> pageResult = brandService.childrenPage(inputDto);
        return new PageResponse<>(
                pageResult.getCurrent(),
                pageResult.getSize(),
                pageResult.getTotal(),
                pageResult.getRecords());
    }

}
