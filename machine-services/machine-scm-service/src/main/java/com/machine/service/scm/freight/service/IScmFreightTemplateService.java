package com.machine.service.scm.freight.service;

import com.machine.client.scm.freight.dto.input.ScmFreightTemplateCreateInputDto;
import com.machine.client.scm.freight.dto.input.ScmFreightTemplateQueryListInputDto;
import com.machine.client.scm.freight.dto.input.ScmFreightTemplateQueryPageInputDto;
import com.machine.client.scm.freight.dto.input.ScmFreightTemplateSetDefaultInputDto;
import com.machine.client.scm.freight.dto.input.ScmFreightTemplateUpdateInputDto;
import com.machine.client.scm.freight.dto.input.ScmFreightTemplateUpdateStatusInputDto;
import com.machine.client.scm.freight.dto.output.ScmFreightTemplateDetailOutputDto;
import com.machine.client.scm.freight.dto.output.ScmFreightTemplateListOutputDto;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.response.PageResponse;

import java.util.List;

public interface IScmFreightTemplateService {

    String create(ScmFreightTemplateCreateInputDto inputDto);

    void deleteById(IdRequest request);

    void update(ScmFreightTemplateUpdateInputDto inputDto);

    void updateStatus(ScmFreightTemplateUpdateStatusInputDto inputDto);

    void setDefault(ScmFreightTemplateSetDefaultInputDto inputDto);

    ScmFreightTemplateDetailOutputDto getById(IdRequest request);

    List<ScmFreightTemplateListOutputDto> listSimple(ScmFreightTemplateQueryListInputDto inputDto);

    PageResponse<ScmFreightTemplateListOutputDto> selectPage(ScmFreightTemplateQueryPageInputDto inputDto);
}
