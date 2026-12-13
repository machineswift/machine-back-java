package com.machine.app.admin.scm.freight.business;

import com.machine.app.admin.scm.freight.controller.vo.request.ScmFreightTemplateCreateRequestVo;
import com.machine.app.admin.scm.freight.controller.vo.request.ScmFreightTemplateQueryListRequestVo;
import com.machine.app.admin.scm.freight.controller.vo.request.ScmFreightTemplateQueryPageRequestVo;
import com.machine.app.admin.scm.freight.controller.vo.request.ScmFreightTemplateSetDefaultRequestVo;
import com.machine.app.admin.scm.freight.controller.vo.request.ScmFreightTemplateUpdateRequestVo;
import com.machine.app.admin.scm.freight.controller.vo.request.ScmFreightTemplateUpdateStatusRequestVo;
import com.machine.app.admin.scm.freight.controller.vo.response.ScmFreightTemplateDetailResponseVo;
import com.machine.app.admin.scm.freight.controller.vo.response.ScmFreightTemplateListResponseVo;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.response.PageResponse;

import java.util.List;

public interface IScmFreightTemplateBusiness {

    String create(ScmFreightTemplateCreateRequestVo request);

    void deleteById(IdRequest request);

    void update(ScmFreightTemplateUpdateRequestVo request);

    void updateStatus(ScmFreightTemplateUpdateStatusRequestVo request);

    void setDefault(ScmFreightTemplateSetDefaultRequestVo request);

    ScmFreightTemplateDetailResponseVo getById(IdRequest request);

    List<ScmFreightTemplateListResponseVo> listSimple(ScmFreightTemplateQueryListRequestVo request);

    PageResponse<ScmFreightTemplateListResponseVo> pageExpand(ScmFreightTemplateQueryPageRequestVo request);
}
