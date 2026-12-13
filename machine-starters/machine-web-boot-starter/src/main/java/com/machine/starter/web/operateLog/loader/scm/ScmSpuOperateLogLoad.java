package com.machine.starter.web.operateLog.loader.scm;

import com.machine.client.scm.product.IScmSpuClient;
import com.machine.sdk.base.envm.base.ModuleEntityEnum;
import com.machine.starter.web.operateLog.loader.AbstractModuleOperateLogLoad;
import com.machine.starter.web.operateLog.loader.OperationLogLoaderRegistry;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Configuration;

/**
 * 操作日志 SCM 模块-SPU 业务快照加载器注册。
 */
@Slf4j
@Configuration
public class ScmSpuOperateLogLoad extends AbstractModuleOperateLogLoad {

    private final ObjectProvider<IScmSpuClient> scmSpuClientProvider;

    public ScmSpuOperateLogLoad(OperationLogLoaderRegistry registry,
                                ObjectProvider<IScmSpuClient> scmSpuClientProvider) {
        super(registry);
        this.scmSpuClientProvider = scmSpuClientProvider;
    }

    @PostConstruct
    public void registerLoaders() {
        IScmSpuClient scmSpuClient = scmSpuClientProvider.getIfAvailable();
        if (scmSpuClient != null) {
            // 删除SPU：删除前加载SPU详情快照，供 diff 记录被删对象
            registry.register(ModuleEntityEnum.SCM_SPU, "deleteById",
                    entityId -> loadDetail(entityId, scmSpuClient::getById));
            registry.register(ModuleEntityEnum.SCM_SPU, "update",
                    entityId -> loadDetail(entityId, scmSpuClient::getById));
            // 变更身份信息：快照为SPU详情，diff 记录类目/品牌/编码/关键属性变化
            registry.register(ModuleEntityEnum.SCM_SPU, "changeIdentity",
                    entityId -> loadDetail(entityId, scmSpuClient::getById));
            // 提交/撤回审核：快照为SPU详情，diff 记录审核状态流转
            registry.register(ModuleEntityEnum.SCM_SPU, "submitAudit",
                    entityId -> loadDetail(entityId, scmSpuClient::getById));
            registry.register(ModuleEntityEnum.SCM_SPU, "withdrawAudit",
                    entityId -> loadDetail(entityId, scmSpuClient::getById));
        } else {
            log.debug("未配置 IScmSpuClient，跳过操作日志 SCM_SPU 快照加载器注册");
        }
    }
}
