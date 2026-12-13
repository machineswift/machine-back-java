package com.machine.service.scm.series.service;

import com.machine.client.scm.series.dto.input.ScmSeriesCreateInputDto;
import com.machine.client.scm.series.dto.input.ScmSeriesQueryListInputDto;
import com.machine.client.scm.series.dto.input.ScmSeriesUpdateInputDto;
import com.machine.client.scm.series.dto.input.ScmSeriesUpdateStatusInputDto;
import com.machine.client.scm.series.dto.output.ScmSeriesDetailOutputDto;
import com.machine.client.scm.series.dto.output.ScmSeriesListOutputDto;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.request.IdSetRequest;

import java.util.List;

public interface IScmSeriesService {

    String create(ScmSeriesCreateInputDto inputDto);

    void deleteById(IdRequest request);

    void update(ScmSeriesUpdateInputDto inputDto);

    void updateStatus(ScmSeriesUpdateStatusInputDto inputDto);

    ScmSeriesDetailOutputDto getById(IdRequest request);

    List<ScmSeriesListOutputDto> list(ScmSeriesQueryListInputDto inputDto);

    List<ScmSeriesListOutputDto> listByIdSet(IdSetRequest request);
}
