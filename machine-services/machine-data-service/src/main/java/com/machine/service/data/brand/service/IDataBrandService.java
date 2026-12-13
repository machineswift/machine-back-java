package com.machine.service.data.brand.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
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

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface IDataBrandService  {

    String create(DataBrandCreateInputDto inputDto);

    int delete(IdRequest request);

    int update(DataBrandUpdateInputDto inputDto);

    int updateStatus(DataBrandUpdateStatusInputDto inputDto);

    int updateLogoAttachmentId(DataBrandUpdateLogoAttachmentIdInputDto inputDto);

    int updateParent(DataBrandUpdateParentIdInputDto inputDto);

    void updateCategory(DataBrandUpdateCategoryInputDto inputDto);

    boolean exists(IdRequest request);

    DataBrandDetailOutputDto detail(IdRequest request);

    List<DataBrandDetailOutputDto> listAncestorById(IdRequest request);

    Set<String> listHasChildrenIdSet(IdSetRequest request);

    Map<String, DataBrandDetailOutputDto> mapByIdSet(IdSetRequest request);

    /**
     * 查询单个品牌的索引文档，品牌不存在时返回 null
     */
    DataBrandIndexDocOutputDto getIndexDoc(String id);

    /**
     * keyset 游标翻页导出索引文档
     */
    DataBrandIndexDocPageOutputDto listIndexDocPage(DataBrandIndexDocQueryInputDto inputDto);

    Page<DataBrandListOutputDto> page(DataBrandQueryPageInputDto inputDto);

    Page<DataBrandListOutputDto> childrenPage(DataBrandQueryChildrenInputDto inputDto);

}
