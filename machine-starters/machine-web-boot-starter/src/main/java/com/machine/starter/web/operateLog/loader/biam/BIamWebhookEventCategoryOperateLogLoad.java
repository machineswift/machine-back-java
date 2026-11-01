package com.machine.starter.web.operateLog.loader.biam;

import com.machine.client.iam.biam.webhook.IBIamWebhookEventCategoryClient;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEventCategoryDetailOutputDto;
import com.machine.sdk.base.envm.base.ModuleEntityEnum;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.starter.web.operateLog.diff.dto.ParentChangeSnapshot;
import com.machine.starter.web.operateLog.loader.AbstractModuleOperateLogLoad;
import com.machine.starter.web.operateLog.loader.OperationLogLoaderRegistry;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Configuration;

/**
 * 操作日志 BIAM_WEBHOOK_EVENT_CATEGORY 业务快照加载器注册。
 */
@Slf4j
@Configuration
public class BIamWebhookEventCategoryOperateLogLoad extends AbstractModuleOperateLogLoad {

    private final ObjectProvider<IBIamWebhookEventCategoryClient> webhookEventCategoryClientProvider;

    public BIamWebhookEventCategoryOperateLogLoad(
            OperationLogLoaderRegistry registry,
            ObjectProvider<IBIamWebhookEventCategoryClient> webhookEventCategoryClientProvider) {
        super(registry);
        this.webhookEventCategoryClientProvider = webhookEventCategoryClientProvider;
    }

    @PostConstruct
    public void registerLoaders() {
        IBIamWebhookEventCategoryClient client = webhookEventCategoryClientProvider.getIfAvailable();
        if (client == null) {
            log.debug("未配置 IBIamWebhookEventCategoryClient，跳过操作日志 BIAM_WEBHOOK_EVENT_CATEGORY 快照加载器注册");
            return;
        }

        // 修改分类：返回分类详情对象，对比工具按字段对比
        registry.register(ModuleEntityEnum.BIAM_WEBHOOK_EVENT_CATEGORY, "update",
                entityId -> loadDetail(entityId, client::detail));

        // 删除分类：删除前加载分类详情快照，供 diff 记录被删对象
        registry.register(ModuleEntityEnum.BIAM_WEBHOOK_EVENT_CATEGORY, "delete",
                entityId -> loadDetail(entityId, client::detail));

        // 修改分类父节点：返回 分类 + 父节点名称 快照对象（关系变更，携带 name 便于审计）
        registry.register(ModuleEntityEnum.BIAM_WEBHOOK_EVENT_CATEGORY, "updateParent",
                entityId -> load4UpdateParent(client, entityId));
    }

    private ParentChangeSnapshot load4UpdateParent(IBIamWebhookEventCategoryClient client,
                                                   Object entityId) {
        Object detail = loadDetail(entityId, client::detail);
        if (!(detail instanceof BIamWebhookEventCategoryDetailOutputDto category)) {
            return null;
        }
        ParentChangeSnapshot snapshot = new ParentChangeSnapshot();
        snapshot.setId(category.getId());
        snapshot.setName(category.getName());
        snapshot.setParentId(category.getParentId());
        if (category.getParentId() != null) {
            BIamWebhookEventCategoryDetailOutputDto parent =
                    client.detail(new IdRequest(category.getParentId()));
            if (parent != null) {
                snapshot.setParentName(parent.getName());
            }
        }
        return snapshot;
    }
}
