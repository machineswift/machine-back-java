package com.machine.starter.web.operateLog.loader.scm;

import com.machine.client.scm.category.IScmBackCategoryClient;
import com.machine.client.scm.category.dto.output.ScmBackCategoryListOutputDto;
import com.machine.starter.web.operateLog.OperationLogSnapshotCache;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * SCM 操作日志快照公共工具。
 */
final class ScmSnapshotSupport {

    private ScmSnapshotSupport() {
    }

    /**
     * 后台分类 ID -> 分类快照，用于把关联关系渲染成含名称/编码的 diff。
     * <p>
     * 后台分类全量列表在一次请求内复用（before/after 及多个关联快照共享），避免重复远程调用。
     */
    static Map<String, ScmBackCategoryListOutputDto> loadBackCategoryMap(IScmBackCategoryClient backCategoryClient) {
        if (backCategoryClient == null) {
            return Map.of();
        }
        return indexById(
                OperationLogSnapshotCache.get("SCM_BACK_CATEGORY_ALL", backCategoryClient::listAll),
                ScmBackCategoryListOutputDto::getId);
    }

    /**
     * 按 ID 建立索引；空列表或 null 返回空 Map，避免调用方空指针。
     */
    static <T> Map<String, T> indexById(List<T> list,
                                        Function<T, String> idGetter) {
        if (list == null || list.isEmpty()) {
            return Map.of();
        }
        return list.stream()
                .collect(Collectors.toMap(idGetter, Function.identity(), (a, b) -> a));
    }
}
