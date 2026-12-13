package com.machine.client.scm.product;

import com.machine.client.scm.product.dto.input.ScmSpuAuditInputDto;
import com.machine.client.scm.product.dto.input.ScmSpuChangeIdentityInputDto;
import com.machine.client.scm.product.dto.input.ScmSpuCreateInputDto;
import com.machine.client.scm.product.dto.input.ScmSpuQueryPageInputDto;
import com.machine.client.scm.product.dto.input.ScmSpuUpdateInputDto;
import com.machine.client.scm.product.dto.input.ScmSpuUpdateStatusInputDto;
import com.machine.client.scm.product.dto.output.ScmSpuDetailOutputDto;
import com.machine.client.scm.product.dto.output.ScmSpuListOutputDto;
import com.machine.sdk.base.config.OpenFeignMinTimeConfig;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.request.IdSetRequest;
import com.machine.sdk.base.model.response.PageResponse;
import jakarta.validation.Valid;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name = "machine-scm-service",
        path = "machine-scm-service/server/scm/product/spu",
        configuration = OpenFeignMinTimeConfig.class)
public interface IScmSpuClient {

    @PostMapping("create")
    String create(@RequestBody @Valid ScmSpuCreateInputDto inputDto);

    @PostMapping("delete")
    void deleteById(@RequestBody @Valid IdRequest request);

    @PostMapping("update")
    void update(@RequestBody @Valid ScmSpuUpdateInputDto inputDto);

    @PostMapping("update_status")
    void updateStatus(@RequestBody @Valid ScmSpuUpdateStatusInputDto inputDto);

    @PostMapping("change_identity")
    void changeIdentity(@RequestBody @Valid ScmSpuChangeIdentityInputDto inputDto);

    @PostMapping("submit_audit")
    void submitAudit(@RequestBody @Valid IdRequest request);

    @PostMapping("withdraw_audit")
    void withdrawAudit(@RequestBody @Valid IdRequest request);

    @PostMapping("audit")
    void audit(@RequestBody @Valid ScmSpuAuditInputDto inputDto);

    @PostMapping("detail")
    ScmSpuDetailOutputDto getById(@RequestBody @Valid IdRequest request);

    @PostMapping("list_by_id_set")
    List<ScmSpuListOutputDto> listByIdSet(@RequestBody @Valid IdSetRequest request);

    @PostMapping("select_page")
    PageResponse<ScmSpuListOutputDto> selectPage(@RequestBody @Valid ScmSpuQueryPageInputDto inputDto);
}
