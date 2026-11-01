package com.machine.starter.web.operateLog.loader.biam;

import com.machine.client.iam.biam.webhook.IBIamWebhookEventClient;
import com.machine.sdk.base.envm.base.ModuleEntityEnum;
import com.machine.starter.web.operateLog.loader.AbstractModuleOperateLogLoad;
import com.machine.starter.web.operateLog.loader.OperationLogLoaderRegistry;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Configuration;

/**
 * 操作日志 BIAM_WEBHOOK_EVENT 业务快照加载器注册。
 */
@Slf4j
@Configuration
public class BIamWebhookEventOperateLogLoad extends AbstractModuleOperateLogLoad {

    private final ObjectProvider<IBIamWebhookEventClient> webhookEventClientProvider;

    public BIamWebhookEventOperateLogLoad(
            OperationLogLoaderRegistry registry,
            ObjectProvider<IBIamWebhookEventClient> webhookEventClientProvider) {
        super(registry);
        this.webhookEventClientProvider = webhookEventClientProvider;
    }

    @PostConstruct
    public void registerLoaders() {
        IBIamWebhookEventClient client = webhookEventClientProvider.getIfAvailable();
        if (client == null) {
            log.debug("未配置 IBIamWebhookEventClient，跳过操作日志 BIAM_WEBHOOK_EVENT 快照加载器注册");
            return;
        }

        // 修改事件：返回事件详情对象，对比工具按字段对比
        registry.register(ModuleEntityEnum.BIAM_WEBHOOK_EVENT, "update",
                entityId -> loadDetail(entityId, client::detail));

        // 删除事件：删除前加载事件详情快照，供 diff 记录被删对象
        registry.register(ModuleEntityEnum.BIAM_WEBHOOK_EVENT, "delete",
                entityId -> loadDetail(entityId, client::detail));
    }
}
