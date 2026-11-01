package com.machine.app.iam.biam.webhook.business;

import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookEventCategoryCreateRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookEventCategoryUpdateParentRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.request.BIamWebhookEventCategoryUpdateRequestVo;
import com.machine.app.iam.biam.webhook.controller.vo.response.BIamWebhookEventCategoryDetailResponseVo;
import com.machine.app.iam.biam.webhook.controller.vo.response.BIamWebhookEventCategorySimpleTreeResponseVo;
import com.machine.sdk.base.model.request.IdRequest;

public interface IBIamWebhookEventCategoryBusiness {

    String create(BIamWebhookEventCategoryCreateRequestVo request);

    void delete(IdRequest request);

    void update(BIamWebhookEventCategoryUpdateRequestVo request);

    void updateParent(BIamWebhookEventCategoryUpdateParentRequestVo request);

    BIamWebhookEventCategoryDetailResponseVo detail(IdRequest request);

    BIamWebhookEventCategorySimpleTreeResponseVo treeAllSimple();
}
