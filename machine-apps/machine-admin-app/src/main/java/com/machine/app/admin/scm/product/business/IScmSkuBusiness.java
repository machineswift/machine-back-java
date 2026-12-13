package com.machine.app.admin.scm.product.business;

import com.machine.app.admin.scm.product.controller.vo.request.ScmSkuBatchCreateRequestVo;
import com.machine.app.admin.scm.product.controller.vo.request.ScmSkuBatchDeleteRequestVo;
import com.machine.app.admin.scm.product.controller.vo.request.ScmSkuBatchUpdateRequestVo;
import com.machine.app.admin.scm.product.controller.vo.request.ScmSkuQueryPageRequestVo;
import com.machine.app.admin.scm.product.controller.vo.request.ScmSkuUpdateMediaRequestVo;
import com.machine.app.admin.scm.product.controller.vo.request.ScmSkuUpdateRequestVo;
import com.machine.app.admin.scm.product.controller.vo.request.ScmSkuUpdateStatusRequestVo;
import com.machine.app.admin.scm.product.controller.vo.response.ScmSkuExpandListResponseVo;
import com.machine.app.admin.scm.product.controller.vo.response.ScmSkuDetailResponseVo;
import com.machine.app.admin.scm.product.controller.vo.response.ScmSkuListResponseVo;
import com.machine.app.admin.scm.product.controller.vo.response.ScmSkuSimpleListResponseVo;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.response.PageResponse;

import java.util.List;

public interface IScmSkuBusiness {

    void batchCreate(ScmSkuBatchCreateRequestVo request);

    void batchDelete(ScmSkuBatchDeleteRequestVo request);

    void update(ScmSkuUpdateRequestVo request);

    void batchUpdate(ScmSkuBatchUpdateRequestVo request);

    void updateMedia(ScmSkuUpdateMediaRequestVo request);

    void updateStatus(ScmSkuUpdateStatusRequestVo request);

    ScmSkuDetailResponseVo getById(IdRequest request);

    List<ScmSkuListResponseVo> listByProductId(IdRequest request);

    /**
     * 分页查询「SKU简要信息」：供组件弹窗选择使用
     */
    PageResponse<ScmSkuSimpleListResponseVo> pageSimple(ScmSkuQueryPageRequestVo request);

    PageResponse<ScmSkuExpandListResponseVo> pageExpand(ScmSkuQueryPageRequestVo request);
}
