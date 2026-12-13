package com.machine.client.scm.series;

import com.machine.client.scm.series.dto.input.ScmSeriesCreateInputDto;
import com.machine.client.scm.series.dto.input.ScmSeriesQueryListInputDto;
import com.machine.client.scm.series.dto.input.ScmSeriesUpdateInputDto;
import com.machine.client.scm.series.dto.input.ScmSeriesUpdateStatusInputDto;
import com.machine.client.scm.series.dto.output.ScmSeriesDetailOutputDto;
import com.machine.client.scm.series.dto.output.ScmSeriesListOutputDto;
import com.machine.sdk.base.config.OpenFeignMinTimeConfig;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.request.IdSetRequest;
import jakarta.validation.Valid;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name = "machine-scm-service",
        path = "machine-scm-service/server/scm/brand/series",
        configuration = OpenFeignMinTimeConfig.class)
public interface IScmSeriesClient {

    @PostMapping("create")
    String create(@RequestBody @Valid ScmSeriesCreateInputDto inputDto);

    @PostMapping("delete")
    void deleteById(@RequestBody @Valid IdRequest request);

    @PostMapping("update")
    void update(@RequestBody @Valid ScmSeriesUpdateInputDto inputDto);

    @PostMapping("update_status")
    void updateStatus(@RequestBody @Valid ScmSeriesUpdateStatusInputDto inputDto);

    @PostMapping("detail")
    ScmSeriesDetailOutputDto getById(@RequestBody @Valid IdRequest request);

    @PostMapping("list")
    List<ScmSeriesListOutputDto> list(@RequestBody @Valid ScmSeriesQueryListInputDto inputDto);

    @PostMapping("list_by_id_set")
    List<ScmSeriesListOutputDto> listByIdSet(@RequestBody @Valid IdSetRequest request);
}
