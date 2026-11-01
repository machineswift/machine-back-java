package com.machine.app.iam.biam.webhook.business;

import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookDeliveryTaskBatchRetryRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookDeliveryTaskPageQueryRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.response.BIamWebhookDeliveryTaskDetailResponseVo;
import com.machine.app.iam.biam.webhook.controller.vo.response.BIamWebhookDeliveryTaskListResponseVo;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.response.PageResponse;

public interface IBIamWebhookDeliveryTaskBusiness {

    BIamWebhookDeliveryTaskDetailResponseVo detail(IdRequest request);

    PageResponse<BIamWebhookDeliveryTaskListResponseVo> pageExpand(BIamWebhookDeliveryTaskPageQueryRequestVo query);

    void retry(IdRequest request);

    /**
     * 批量重新投递，返回成功提交的条数
     */
    int batchRetry(BIamWebhookDeliveryTaskBatchRetryRequestVo request);

    void cancel(IdRequest request);

}
