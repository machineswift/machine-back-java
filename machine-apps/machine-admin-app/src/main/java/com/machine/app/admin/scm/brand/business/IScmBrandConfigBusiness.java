package com.machine.app.admin.scm.brand.business;

import com.machine.app.admin.data.brand.controller.vo.response.DataBrandSimpleListResponseVo;
import com.machine.app.admin.scm.brand.controller.vo.request.ScmBrandConfigCreateRequestVo;
import com.machine.app.admin.scm.brand.controller.vo.request.ScmBrandConfigQueryPageRequestVo;
import com.machine.app.admin.scm.brand.controller.vo.request.ScmBrandConfigSelectableBrandQueryRequestVo;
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

    /**
     * 分页查询「可选品牌」：data 品牌按前端传入的业务域配置状态过滤
     */
    PageResponse<DataBrandSimpleListResponseVo> pageSelectable(ScmBrandConfigSelectableBrandQueryRequestVo request);

    PageResponse<ScmBrandConfigListResponseVo> pageExpand(ScmBrandConfigQueryPageRequestVo request);

}
