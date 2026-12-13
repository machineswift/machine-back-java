package com.machine.service.scm.product.service;

import com.machine.client.scm.product.dto.input.ScmSpuAuditInputDto;
import com.machine.client.scm.product.dto.input.ScmSpuChangeIdentityInputDto;
import com.machine.client.scm.product.dto.input.ScmSpuCreateInputDto;
import com.machine.client.scm.product.dto.input.ScmSpuQueryPageInputDto;
import com.machine.client.scm.product.dto.input.ScmSpuUpdateInputDto;
import com.machine.client.scm.product.dto.input.ScmSpuUpdateStatusInputDto;
import com.machine.client.scm.product.dto.output.ScmSpuDetailOutputDto;
import com.machine.client.scm.product.dto.output.ScmSpuListOutputDto;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.request.IdSetRequest;
import com.machine.sdk.base.model.response.PageResponse;

import java.util.List;

public interface IScmSpuService {

    String create(ScmSpuCreateInputDto inputDto);

    void deleteById(IdRequest request);

    void update(ScmSpuUpdateInputDto inputDto);

    /**
     * 修改状态（列表开关）
     */
    void updateStatus(ScmSpuUpdateStatusInputDto inputDto);

    /**
     * 变更身份信息（类目/品牌/编码/关键属性）：仅未提交/已拒绝/已取消状态允许
     */
    void changeIdentity(ScmSpuChangeIdentityInputDto inputDto);

    /**
     * 提交审核：未提交/已拒绝/已取消 → 待审核
     */
    void submitAudit(IdRequest request);

    /**
     * 撤回审核：待审核 → 已取消
     */
    void withdrawAudit(IdRequest request);

    /**
     * 审核结果回调（流程引擎调用）：待审核 → 已通过/已拒绝
     */
    void audit(ScmSpuAuditInputDto inputDto);

    ScmSpuDetailOutputDto getById(IdRequest request);

    List<ScmSpuListOutputDto> listByIdSet(IdSetRequest request);

    PageResponse<ScmSpuListOutputDto> selectPage(ScmSpuQueryPageInputDto inputDto);
}
