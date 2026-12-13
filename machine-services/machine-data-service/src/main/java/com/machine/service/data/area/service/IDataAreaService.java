package com.machine.service.data.area.service;

import com.machine.client.data.area.dto.input.DataAreaCreateInputDto;
import com.machine.client.data.area.dto.input.DataAreaUpdateInputDto;
import com.machine.client.data.area.dto.input.DataAreaUpdateParentInputDto;
import com.machine.client.data.area.dto.output.DataAreaDetailOutputDto;
import com.machine.client.data.area.dto.output.DataAreaTreeOutputDto;
import com.machine.sdk.base.envm.data.area.DataCountryEnum;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.tool.Tuples;

public interface IDataAreaService {

    String create(DataAreaCreateInputDto inputDto);

    int delete(IdRequest request);

    int update(DataAreaUpdateInputDto inputDto);

    int updateParent(DataAreaUpdateParentInputDto inputDto);

    DataAreaDetailOutputDto detail(IdRequest request);

    Tuples.Tuple2<String, DataAreaTreeOutputDto> treeAll(DataCountryEnum country);
}
