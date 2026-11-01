package com.machine.app.admin.scm.brand.business;

import com.machine.app.admin.scm.brand.controller.vo.request.ScmBrandConfigCreateRequestVo;
import com.machine.app.admin.scm.brand.controller.vo.request.ScmBrandConfigQueryPageRequestVo;
import com.machine.app.admin.scm.brand.controller.vo.request.ScmBrandConfigUpdateBackCategoryRequestVo;
import com.machine.app.admin.scm.brand.controller.vo.request.ScmBrandConfigUpdateRequestVo;
import com.machine.app.admin.scm.brand.controller.vo.request.ScmBrandConfigUpdateStatusRequestVo;
import com.machine.app.admin.scm.brand.controller.vo.response.ScmBrandConfigDetailResponseVo;
import com.machine.app.admin.scm.brand.controller.vo.response.ScmBrandConfigListResponseVo;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.response.PageResponse;

public interface IScmBrandConfigBusiness {

    String create(ScmBrandConfigCreateRequestVo request);

    void deleteById(IdRequest request);

    void update(ScmBrandConfigUpdateRequestVo request);

    void updateStatus(ScmBrandConfigUpdateStatusRequestVo request);

    void updateBackCategory(ScmBrandConfigUpdateBackCategoryRequestVo request);

    ScmBrandConfigDetailResponseVo getById(IdRequest request);

    PageResponse<ScmBrandConfigListResponseVo> pageExpand(ScmBrandConfigQueryPageRequestVo request);
}
