package com.machine.service.scm.brand.service;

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

import java.util.List;
import java.util.Map;

public interface IScmBrandConfigService {

    String create(ScmBrandConfigCreateInputDto inputDto);

    void deleteById(IdRequest request);

    void update(ScmBrandConfigUpdateInputDto inputDto);

    void updateStatus(ScmBrandConfigUpdateStatusInputDto inputDto);

    void updateBackCategory(ScmBrandConfigUpdateBackCategoryInputDto inputDto);

    ScmBrandConfigDetailOutputDto getById(IdRequest request);

    PageResponse<ScmBrandConfigListOutputDto> selectPage(ScmBrandConfigQueryPageInputDto inputDto);

    List<ScmBrandConfigListOutputDto> listByBrandIdSet(IdSetRequest request);

    Map<String, ScmBrandConfigIndexDocOutputDto> mapIndexDocByIdSet(IdSetRequest request);
}
