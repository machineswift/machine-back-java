package com.machine.starter.web.operateLog.loader.scm;

import com.machine.client.scm.attribute.IScmAttributeValueClient;
import com.machine.client.scm.attribute.IScmBackCategoryAttributeValueRelationClient;
import com.machine.client.scm.attribute.dto.output.ScmAttributeValueDetailOutputDto;
import com.machine.client.scm.attribute.dto.output.ScmBackCategoryAttributeValueRelationDetailOutputDto;
import com.machine.client.scm.category.IScmBackCategoryClient;
import com.machine.client.scm.category.dto.output.ScmBackCategoryListOutputDto;
import com.machine.sdk.base.envm.base.ModuleEntityEnum;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.starter.web.operateLog.loader.AbstractModuleOperateLogLoad;
import com.machine.starter.web.operateLog.loader.OperationLogLoaderRegistry;
import jakarta.annotation.PostConstruct;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 操作日志 SCM 模块-属性值 业务快照加载器注册。
 */
@Slf4j
@Configuration
public class ScmAttributeValueOperateLogLoad extends AbstractModuleOperateLogLoad {

    private final ObjectProvider<IScmAttributeValueClient> scmAttributeValueClientProvider;

    private final ObjectProvider<IScmBackCategoryAttributeValueRelationClient> backCategoryAttributeValueRelationClientProvider;

    private final ObjectProvider<IScmBackCategoryClient> scmBackCategoryClientProvider;

    public ScmAttributeValueOperateLogLoad(OperationLogLoaderRegistry registry,
                                           ObjectProvider<IScmAttributeValueClient> scmAttributeValueClientProvider,
                                           ObjectProvider<IScmBackCategoryAttributeValueRelationClient> backCategoryAttributeValueRelationClientProvider,
                                           ObjectProvider<IScmBackCategoryClient> scmBackCategoryClientProvider) {
        super(registry);
        this.scmAttributeValueClientProvider = scmAttributeValueClientProvider;
        this.backCategoryAttributeValueRelationClientProvider = backCategoryAttributeValueRelationClientProvider;
        this.scmBackCategoryClientProvider = scmBackCategoryClientProvider;
    }

    @PostConstruct
    public void registerLoaders() {
        IScmAttributeValueClient scmAttributeValueClient = scmAttributeValueClientProvider.getIfAvailable();
        if (scmAttributeValueClient == null) {
            log.debug("未配置 IScmAttributeValueClient，跳过操作日志 SCM_ATTRIBUTE_VALUE 快照加载器注册");
            return;
        }

        registry.register(ModuleEntityEnum.SCM_ATTRIBUTE_VALUE, "update",
                entityId -> loadDetail(entityId, scmAttributeValueClient::getById));
        // 删除属性值：删除前加载属性值详情快照，供 diff 记录被删对象
        registry.register(ModuleEntityEnum.SCM_ATTRIBUTE_VALUE, "deleteById",
                entityId -> loadDetail(entityId, scmAttributeValueClient::getById));

        // 修改关联后台分类：属性值详情本身不含关联，必须额外加载关联后台分类（含名称），否则 diff 恒为空
        IScmBackCategoryAttributeValueRelationClient relationClient =
                backCategoryAttributeValueRelationClientProvider.getIfAvailable();
        IScmBackCategoryClient backCategoryClient = scmBackCategoryClientProvider.getIfAvailable();
        if (null == relationClient || null == backCategoryClient) {
            log.debug("未配置属性值后台分类关联 client，跳过操作日志 SCM_ATTRIBUTE_VALUE updateBackCategory 快照加载器注册");
        } else {
            registry.register(ModuleEntityEnum.SCM_ATTRIBUTE_VALUE, "updateBackCategory",
                    entityId -> load4UpdateBackCategory(scmAttributeValueClient,
                            relationClient, backCategoryClient, entityId));
        }
    }

    /**
     * 修改关联后台分类：快照 = 属性值详情 + 关联后台分类列表（含分类名称/编码，便于 diff 阅读）。
     */
    private BackCategorySnapshot load4UpdateBackCategory(IScmAttributeValueClient attributeValueClient,
                                                        IScmBackCategoryAttributeValueRelationClient relationClient,
                                                        IScmBackCategoryClient backCategoryClient,
                                                        Object entityId) {
        if (entityId == null) {
            return null;
        }

        String attributeValueId = String.valueOf(entityId);
        BackCategorySnapshot snapshot = new BackCategorySnapshot();
        snapshot.setAttributeValue(attributeValueClient.getById(new IdRequest(attributeValueId)));

        List<ScmBackCategoryAttributeValueRelationDetailOutputDto> relationList =
                relationClient.listByAttributeValueId(new IdRequest(attributeValueId));
        if (relationList == null || relationList.isEmpty()) {
            snapshot.setBackCategoryList(List.of());
            return snapshot;
        }

        Map<String, ScmBackCategoryListOutputDto> backCategoryMap =
                ScmSnapshotSupport.loadBackCategoryMap(backCategoryClient);
        List<ScmBackCategorySnapshotItem> itemList = new ArrayList<>(relationList.size());
        for (ScmBackCategoryAttributeValueRelationDetailOutputDto relation : relationList) {
            ScmBackCategoryListOutputDto backCategory = backCategoryMap.get(relation.getBackCategoryId());
            ScmBackCategorySnapshotItem item = new ScmBackCategorySnapshotItem();
            item.setBackCategoryId(relation.getBackCategoryId());
            item.setBackCategoryCode(null == backCategory ? null : backCategory.getCode());
            item.setBackCategoryName(null == backCategory ? null : backCategory.getName());
            item.setSort(relation.getSort());
            item.setFeatures(relation.getFeatures());
            itemList.add(item);
        }
        snapshot.setBackCategoryList(itemList);
        return snapshot;
    }

    @Data
    public static class BackCategorySnapshot {

        private ScmAttributeValueDetailOutputDto attributeValue;

        private List<ScmBackCategorySnapshotItem> backCategoryList;
    }
}
