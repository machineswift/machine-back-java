package com.machine.app.admin.scm.product.business;

import com.machine.app.admin.scm.product.controller.vo.request.ScmProductCreateRequestVo;
import com.machine.app.admin.scm.product.controller.vo.request.ScmProductOffSaleRequestVo;
import com.machine.app.admin.scm.product.controller.vo.request.ScmProductQueryPageRequestVo;
import com.machine.app.admin.scm.product.controller.vo.request.ScmProductUpdateFreightTemplateRequestVo;
import com.machine.app.admin.scm.product.controller.vo.request.ScmProductUpdateRequestVo;
import com.machine.app.admin.scm.product.controller.vo.response.ScmProductDetailResponseVo;
import com.machine.app.admin.scm.product.controller.vo.response.ScmProductListResponseVo;
import com.machine.app.admin.scm.product.controller.vo.response.ScmProductSimpleListResponseVo;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.response.PageResponse;

public interface IScmProductBusiness {

    String create(ScmProductCreateRequestVo request);

    void deleteById(IdRequest request);

    void update(ScmProductUpdateRequestVo request);

    void updateFreightTemplate(ScmProductUpdateFreightTemplateRequestVo request);

    void submitAudit(IdRequest request);

    void withdrawAudit(IdRequest request);

    void onSale(IdRequest request);

    void offSale(ScmProductOffSaleRequestVo request);

    void systemOffSale(ScmProductOffSaleRequestVo request);

    ScmProductDetailResponseVo getById(IdRequest request);

    PageResponse<ScmProductSimpleListResponseVo> pageSimple(ScmProductQueryPageRequestVo request);

    PageResponse<ScmProductListResponseVo> pageExpand(ScmProductQueryPageRequestVo request);
}
