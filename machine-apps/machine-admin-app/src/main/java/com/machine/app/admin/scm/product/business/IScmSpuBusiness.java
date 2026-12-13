package com.machine.app.admin.scm.product.business;

import com.machine.app.admin.scm.product.controller.vo.request.ScmSpuChangeIdentityRequestVo;
import com.machine.app.admin.scm.product.controller.vo.request.ScmSpuCreateRequestVo;
import com.machine.app.admin.scm.product.controller.vo.request.ScmSpuQueryPageRequestVo;
import com.machine.app.admin.scm.product.controller.vo.request.ScmSpuUpdateRequestVo;
import com.machine.app.admin.scm.product.controller.vo.request.ScmSpuUpdateStatusRequestVo;
import com.machine.app.admin.scm.product.controller.vo.response.ScmSpuDetailResponseVo;
import com.machine.app.admin.scm.product.controller.vo.response.ScmSpuListResponseVo;
import com.machine.app.admin.scm.product.controller.vo.response.ScmSpuSimpleListResponseVo;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.response.PageResponse;

public interface IScmSpuBusiness {

    String create(ScmSpuCreateRequestVo request);

    void deleteById(IdRequest request);

    void update(ScmSpuUpdateRequestVo request);

    /**
     * 修改状态（列表开关）
     */
    void updateStatus(ScmSpuUpdateStatusRequestVo request);

    /**
     * 变更 SPU 身份信息（类目/品牌/编码/关键属性），仅未提交/已拒绝/已取消状态允许
     */
    void changeIdentity(ScmSpuChangeIdentityRequestVo request);

    /**
     * 提交审核：未提交/已拒绝/已取消 → 待审核
     */
    void submitAudit(IdRequest request);

    /**
     * 撤回审核：待审核 → 已取消
     */
    void withdrawAudit(IdRequest request);

    ScmSpuDetailResponseVo getById(IdRequest request);

    /**
     * 分页查询「SPU简要信息」：供组件弹窗选择使用，不做品牌/类目名称回填
     */
    PageResponse<ScmSpuSimpleListResponseVo> pageSimple(ScmSpuQueryPageRequestVo request);

    PageResponse<ScmSpuListResponseVo> pageExpand(ScmSpuQueryPageRequestVo request);
}
