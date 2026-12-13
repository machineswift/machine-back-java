package com.machine.starter.web.operateLog.loader.scm;

import com.machine.client.scm.product.IScmProductClient;
import com.machine.sdk.base.envm.base.ModuleEntityEnum;
import com.machine.starter.web.operateLog.loader.AbstractModuleOperateLogLoad;
import com.machine.starter.web.operateLog.loader.OperationLogLoaderRegistry;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Configuration;

/**
 * 操作日志 SCM 模块-商品 业务快照加载器注册。
 */
@Slf4j
@Configuration
public class ScmProductOperateLogLoad extends AbstractModuleOperateLogLoad {

    private final ObjectProvider<IScmProductClient> scmProductClientProvider;

    public ScmProductOperateLogLoad(OperationLogLoaderRegistry registry,
                                    ObjectProvider<IScmProductClient> scmProductClientProvider) {
        super(registry);
        this.scmProductClientProvider = scmProductClientProvider;
    }

    @PostConstruct
    public void registerLoaders() {
        IScmProductClient scmProductClient = scmProductClientProvider.getIfAvailable();
        if (scmProductClient != null) {
            // 删除商品：删除前加载商品详情快照，供 diff 记录被删对象
            registry.register(ModuleEntityEnum.SCM_PRODUCT, "deleteById",
                    entityId -> loadDetail(entityId, scmProductClient::getById));
            registry.register(ModuleEntityEnum.SCM_PRODUCT, "update",
                    entityId -> loadDetail(entityId, scmProductClient::getById));
            // 修改运费模板：快照为商品详情，diff 记录 freightTemplateId 变化
            registry.register(ModuleEntityEnum.SCM_PRODUCT, "updateFreightTemplate",
                    entityId -> loadDetail(entityId, scmProductClient::getById));
            // 提交/撤回审核：快照为商品详情，diff 记录审核状态流转
            registry.register(ModuleEntityEnum.SCM_PRODUCT, "submitAudit",
                    entityId -> loadDetail(entityId, scmProductClient::getById));
            registry.register(ModuleEntityEnum.SCM_PRODUCT, "withdrawAudit",
                    entityId -> loadDetail(entityId, scmProductClient::getById));
            // 上架/下架/系统下架：快照为商品详情，diff 记录销售状态变化
            registry.register(ModuleEntityEnum.SCM_PRODUCT, "onSale",
                    entityId -> loadDetail(entityId, scmProductClient::getById));
            registry.register(ModuleEntityEnum.SCM_PRODUCT, "offSale",
                    entityId -> loadDetail(entityId, scmProductClient::getById));
            registry.register(ModuleEntityEnum.SCM_PRODUCT, "systemOffSale",
                    entityId -> loadDetail(entityId, scmProductClient::getById));
        } else {
            log.debug("未配置 IScmProductClient，跳过操作日志 SCM_PRODUCT 快照加载器注册");
        }
    }
}
