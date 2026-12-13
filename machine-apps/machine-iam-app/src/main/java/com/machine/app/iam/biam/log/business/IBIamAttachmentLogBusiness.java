package com.machine.app.iam.biam.log.business;

import com.machine.app.iam.biam.log.controller.vo.request.BIamAttachmentLogQueryPageRequestVo;
import com.machine.app.iam.biam.log.controller.vo.response.BIamAttachmentLogDetailResponseVo;
import com.machine.app.iam.biam.log.controller.vo.response.BIamAttachmentLogExpandListResponseVo;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.response.PageResponse;

/**
 * 附件操作日志业务接口。
 */
public interface IBIamAttachmentLogBusiness {

    /**
     * 附件操作日志详情
     */
    BIamAttachmentLogDetailResponseVo detail(IdRequest request);

    /**
     * 附件操作日志分页查询
     */
    PageResponse<BIamAttachmentLogExpandListResponseVo> pageExpand(BIamAttachmentLogQueryPageRequestVo request);
}
