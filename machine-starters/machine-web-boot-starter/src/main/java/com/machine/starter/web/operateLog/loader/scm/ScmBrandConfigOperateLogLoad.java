package com.machine.starter.web.operateLog.loader.scm;

import com.machine.client.scm.brand.IScmBackCategoryBrandRelationClient;
import com.machine.client.scm.brand.IScmBrandConfigClient;
import com.machine.client.scm.brand.dto.output.ScmBrandConfigBackCategoryRelationOutputDto;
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
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Configuration
public class ScmBrandConfigOperateLogLoad extends AbstractModuleOperateLogLoad {

    private final ObjectProvider<IScmBrandConfigClient> scmBrandConfigClientProvider;

    private final ObjectProvider<IScmBackCategoryBrandRelationClient> scmBackCategoryBrandRelationClientProvider;

    private final ObjectProvider<IScmBackCategoryClient> scmBackCategoryClientProvider;

    public ScmBrandConfigOperateLogLoad(OperationLogLoaderRegistry registry,
                                        ObjectProvider<IScmBrandConfigClient> scmBrandConfigClientProvider,
                                        ObjectProvider<IScmBackCategoryBrandRelationClient> scmBackCategoryBrandRelationClientProvider,
                                        ObjectProvider<IScmBackCategoryClient> scmBackCategoryClientProvider) {
        super(registry);
        this.scmBrandConfigClientProvider = scmBrandConfigClientProvider;
        this.scmBackCategoryBrandRelationClientProvider = scmBackCategoryBrandRelationClientProvider;
        this.scmBackCategoryClientProvider = scmBackCategoryClientProvider;
    }

    @PostConstruct
    public void registerLoaders() {
        IScmBrandConfigClient scmBrandConfigClient = scmBrandConfigClientProvider.getIfAvailable();
        if (scmBrandConfigClient != null) {
            registry.register(ModuleEntityEnum.SCM_BRAND_CONFIG, "update",
                    entityId -> loadDetail(entityId, scmBrandConfigClient::getById));
            registry.register(ModuleEntityEnum.SCM_BRAND_CONFIG, "deleteById",
                    entityId -> loadDetail(entityId, scmBrandConfigClient::getById));
        } else {
            log.debug("未配置 IScmBrandConfigClient，跳过操作日志 SCM_BRAND_CONFIG 快照加载器注册");
        }

        // 修改关联后台分类：快照为该品牌关联的后台分类列表（含分类名称，便于 diff 阅读）
        IScmBackCategoryBrandRelationClient scmBackCategoryBrandRelationClient =
                scmBackCategoryBrandRelationClientProvider.getIfAvailable();
        IScmBackCategoryClient scmBackCategoryClient = scmBackCategoryClientProvider.getIfAvailable();
        if (null == scmBackCategoryBrandRelationClient || null == scmBackCategoryClient) {
            log.debug("未配置品牌后台分类关联 client，跳过操作日志 SCM_BRAND_CONFIG updateBackCategory 快照加载器注册");
        } else {
            registry.register(ModuleEntityEnum.SCM_BRAND_CONFIG, "updateBackCategory",
                    entityId -> load4UpdateBackCategory(scmBackCategoryBrandRelationClient, scmBackCategoryClient, entityId));
        }
    }

    /**
     * 修改关联后台分类：快照 = 关联后台分类列表（含分类名称/编码）。
     */
    private BackCategorySnapshot load4UpdateBackCategory(IScmBackCategoryBrandRelationClient relationClient,
                                                        IScmBackCategoryClient backCategoryClient,
                                                        Object entityId) {
        if (entityId == null) {
            return null;
        }

        String brandId = String.valueOf(entityId);
        List<ScmBrandConfigBackCategoryRelationOutputDto> relationList =
                relationClient.listByBrandId(new IdRequest(brandId));
        if (relationList == null || relationList.isEmpty()) {
            BackCategorySnapshot empty = new BackCategorySnapshot();
            empty.setBackCategoryList(List.of());
            return empty;
        }

        Map<String, ScmBackCategoryListOutputDto> backCategoryMap = loadBackCategoryMap(backCategoryClient);
        List<BackCategoryItem> itemList = new ArrayList<>(relationList.size());
        for (ScmBrandConfigBackCategoryRelationOutputDto relation : relationList) {
            ScmBackCategoryListOutputDto backCategory = backCategoryMap.get(relation.getBackCategoryId());
            BackCategoryItem item = new BackCategoryItem();
            item.setBackCategoryId(relation.getBackCategoryId());
            item.setBackCategoryCode(null == backCategory ? null : backCategory.getCode());
            item.setBackCategoryName(null == backCategory ? null : backCategory.getName());
            item.setRequiredFlag(relation.getRequiredFlag());
            item.setDisplayFlag(relation.getDisplayFlag());
            item.setSearchableFlag(relation.getSearchableFlag());
            item.setRecommendFlag(relation.getRecommendFlag());
            item.setSort(relation.getSort());
            item.setFeatures(relation.getFeatures());
            itemList.add(item);
        }

        BackCategorySnapshot snapshot = new BackCategorySnapshot();
        snapshot.setBackCategoryList(itemList);
        return snapshot;
    }

    private Map<String, ScmBackCategoryListOutputDto> loadBackCategoryMap(IScmBackCategoryClient backCategoryClient) {
        List<ScmBackCategoryListOutputDto> list = backCategoryClient.listAll();
        if (list == null || list.isEmpty()) {
            return Map.of();
        }
        return list.stream()
                .collect(Collectors.toMap(ScmBackCategoryListOutputDto::getId, Function.identity(), (a, b) -> a));
    }

    @Data
    public static class BackCategorySnapshot {

        private List<BackCategoryItem> backCategoryList;
    }

    @Data
    public static class BackCategoryItem {

        private String backCategoryId;

        private String backCategoryCode;

        private String backCategoryName;

        private Boolean requiredFlag;

        private Boolean displayFlag;

        private Boolean searchableFlag;

        private Boolean recommendFlag;

        private Long sort;

        private String features;
    }
}
