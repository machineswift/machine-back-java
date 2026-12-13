package com.machine.client.scm.freight;

import com.machine.client.scm.freight.dto.input.ScmFreightTemplateCreateInputDto;
import com.machine.client.scm.freight.dto.input.ScmFreightTemplateQueryListInputDto;
import com.machine.client.scm.freight.dto.input.ScmFreightTemplateQueryPageInputDto;
import com.machine.client.scm.freight.dto.input.ScmFreightTemplateSetDefaultInputDto;
import com.machine.client.scm.freight.dto.input.ScmFreightTemplateUpdateInputDto;
import com.machine.client.scm.freight.dto.input.ScmFreightTemplateUpdateStatusInputDto;
import com.machine.client.scm.freight.dto.output.ScmFreightTemplateDetailOutputDto;
import com.machine.client.scm.freight.dto.output.ScmFreightTemplateListOutputDto;
import com.machine.sdk.base.config.OpenFeignMinTimeConfig;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.response.PageResponse;
import jakarta.validation.Valid;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name = "machine-scm-service",
        path = "machine-scm-service/server/scm/freight/template",
        configuration = OpenFeignMinTimeConfig.class)
public interface IScmFreightTemplateClient {

    @PostMapping("create")
    String create(@RequestBody @Valid ScmFreightTemplateCreateInputDto inputDto);

    @PostMapping("delete")
    void deleteById(@RequestBody @Valid IdRequest request);

    @PostMapping("update")
    void update(@RequestBody @Valid ScmFreightTemplateUpdateInputDto inputDto);

    @PostMapping("update_status")
    void updateStatus(@RequestBody @Valid ScmFreightTemplateUpdateStatusInputDto inputDto);

    @PostMapping("set_default")
    void setDefault(@RequestBody @Valid ScmFreightTemplateSetDefaultInputDto inputDto);

    @PostMapping("detail")
    ScmFreightTemplateDetailOutputDto getById(@RequestBody @Valid IdRequest request);

    @PostMapping("list_simple")
    List<ScmFreightTemplateListOutputDto> listSimple(@RequestBody @Valid ScmFreightTemplateQueryListInputDto inputDto);

    @PostMapping("select_page")
    PageResponse<ScmFreightTemplateListOutputDto> selectPage(@RequestBody @Valid ScmFreightTemplateQueryPageInputDto inputDto);
}
