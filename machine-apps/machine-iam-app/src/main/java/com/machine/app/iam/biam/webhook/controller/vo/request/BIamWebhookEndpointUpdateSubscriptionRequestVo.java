package com.machine.app.iam.biam.webhook.controller.vo.request;

import com.machine.sdk.base.envm.biam.webhook.BIamWebhookSubscriptionActionEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Set;

@Data
@Schema
@NoArgsConstructor
public class BIamWebhookEndpointUpdateSubscriptionRequestVo {

    @NotBlank(message = "id不能为空")
    @Schema(description = "接收端id", requiredMode = Schema.RequiredMode.REQUIRED)
    private String id;

    @Valid
    @NotNull(message = "事件订阅不能为空")
    @Schema(description = "事件订阅集合（全量覆盖，空集合表示取消全部事件订阅）",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private List<EventSubscription> eventSubscriptions;

    @NotNull(message = "订阅分类不能为空")
    @Schema(description = "订阅分类id集合（全量覆盖，空集合表示取消全部分类订阅）",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private Set<String> categoryIdSet;

    @Data
    @Schema
    @NoArgsConstructor
    public static class EventSubscription {

        @NotBlank(message = "事件id不能为空")
        @Schema(description = "事件id", requiredMode = Schema.RequiredMode.REQUIRED)
        private String eventId;

        @NotNull(message = "订阅动作不能为空")
        @Schema(description = "订阅动作（BIamWebhookSubscriptionActionEnum）",
                requiredMode = Schema.RequiredMode.REQUIRED)
        private BIamWebhookSubscriptionActionEnum action;
    }
}
