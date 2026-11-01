package com.machine.client.iam.biam.webhook.dto.output;

import com.machine.sdk.base.model.tree.TreeNode;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class BIamWebhookEventCategoryTreeSimpleOutputDto
        extends TreeNode<BIamWebhookEventCategoryTreeSimpleOutputDto> {

    private String code;
}
