package com.machine.app.admin.scm.brand.business;

import com.machine.app.admin.scm.brand.controller.vo.request.ScmSeriesCreateRequestVo;
import com.machine.app.admin.scm.brand.controller.vo.request.ScmSeriesQueryListRequestVo;
import com.machine.app.admin.scm.brand.controller.vo.request.ScmSeriesUpdateRequestVo;
import com.machine.app.admin.scm.brand.controller.vo.request.ScmSeriesUpdateStatusRequestVo;
import com.machine.app.admin.scm.brand.controller.vo.response.ScmSeriesDetailResponseVo;
import com.machine.app.admin.scm.brand.controller.vo.response.ScmSeriesListResponseVo;
import com.machine.app.admin.scm.brand.controller.vo.response.ScmSeriesSimpleListResponseVo;
import com.machine.sdk.base.model.request.IdRequest;

import java.util.List;

public interface IScmSeriesBusiness {

    String create(ScmSeriesCreateRequestVo request);

    void deleteById(IdRequest request);

    void update(ScmSeriesUpdateRequestVo request);

    void updateStatus(ScmSeriesUpdateStatusRequestVo request);

    ScmSeriesDetailResponseVo getById(IdRequest request);

    List<ScmSeriesSimpleListResponseVo> listSimple(ScmSeriesQueryListRequestVo request);

    List<ScmSeriesListResponseVo> listExpand(ScmSeriesQueryListRequestVo request);

}
