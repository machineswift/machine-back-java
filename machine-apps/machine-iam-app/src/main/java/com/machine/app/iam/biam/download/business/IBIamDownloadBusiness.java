package com.machine.app.iam.biam.download.business;

import com.machine.app.iam.biam.download.controller.vo.request.BIamDownloadPageRequestVo;
import com.machine.app.iam.biam.download.controller.vo.response.BIamDownloadDetailResponseVo;
import com.machine.app.iam.biam.download.controller.vo.response.BIamDownloadListResponseVo;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.response.PageResponse;

public interface IBIamDownloadBusiness {

    void retry(IdRequest request);

    BIamDownloadDetailResponseVo detail(IdRequest request);

    PageResponse<BIamDownloadListResponseVo> pageExpand(BIamDownloadPageRequestVo request);

    String url(String attachmentId);

}
