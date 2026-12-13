package com.machine.starter.web.operateLog.loader.scm;

import com.machine.client.scm.freight.IScmFreightTemplateClient;
import com.machine.sdk.base.envm.base.ModuleEntityEnum;
import com.machine.starter.web.operateLog.loader.AbstractModuleOperateLogLoad;
import com.machine.starter.web.operateLog.loader.OperationLogLoaderRegistry;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Configuration;

/**
 * 操作日志 SCM 模块-运费模板 业务快照加载器注册。
 */
@Slf4j
@Configuration
public class ScmFreightTemplateOperateLogLoad extends AbstractModuleOperateLogLoad {

    private final ObjectProvider<IScmFreightTemplateClient> scmFreightTemplateClientProvider;

    public ScmFreightTemplateOperateLogLoad(OperationLogLoaderRegistry registry,
                                            ObjectProvider<IScmFreightTemplateClient> scmFreightTemplateClientProvider) {
        super(registry);
        this.scmFreightTemplateClientProvider = scmFreightTemplateClientProvider;
    }

    @PostConstruct
    public void registerLoaders() {
        IScmFreightTemplateClient scmFreightTemplateClient = scmFreightTemplateClientProvider.getIfAvailable();
        if (scmFreightTemplateClient != null) {
            registry.register(ModuleEntityEnum.SCM_FREIGHT_TEMPLATE, "update",
                    entityId -> loadDetail(entityId, scmFreightTemplateClient::getById));
            // 设置默认运费模板：快照为模板详情，diff 记录默认标记变化
            registry.register(ModuleEntityEnum.SCM_FREIGHT_TEMPLATE, "setDefault",
                    entityId -> loadDetail(entityId, scmFreightTemplateClient::getById));
            // 删除运费模板：删除前加载模板详情快照，供 diff 记录被删对象
            registry.register(ModuleEntityEnum.SCM_FREIGHT_TEMPLATE, "deleteById",
                    entityId -> loadDetail(entityId, scmFreightTemplateClient::getById));
        } else {
            log.debug("未配置 IScmFreightTemplateClient，跳过操作日志 SCM_FREIGHT_TEMPLATE 快照加载器注册");
        }
    }
}
