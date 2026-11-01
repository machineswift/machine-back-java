package com.machine.app.iam.biam.webhook.controller.vo.response;

import com.machine.sdk.base.model.tree.TreeNode;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@Schema
@EqualsAndHashCode(callSuper = true)
public class BIamWebhookEventCategorySimpleTreeResponseVo extends TreeNode<BIamWebhookEventCategorySimpleTreeResponseVo> {

    @Schema(description = "编码")
    private String code;
}
