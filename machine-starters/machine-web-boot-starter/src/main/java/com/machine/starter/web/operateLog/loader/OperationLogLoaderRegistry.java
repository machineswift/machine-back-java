package com.machine.starter.web.operateLog.loader;

import com.machine.sdk.base.envm.base.ModuleEntityEnum;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 操作日志业务快照加载器注册表
 */
@Slf4j
public class OperationLogLoaderRegistry {

    private final Map<ModuleEntityEnum, Map<String, OperationLogEntityLoader>> loaders = new ConcurrentHashMap<>();


    public void register(ModuleEntityEnum moduleEntity,
                         String methodName,
                         OperationLogEntityLoader loader) {
        if (moduleEntity == null || methodName == null || loader == null) {
            return;
        }
        Map<String, OperationLogEntityLoader> byMethod =
                loaders.computeIfAbsent(moduleEntity, _ -> new ConcurrentHashMap<>());
        OperationLogEntityLoader exist = byMethod.put(methodName, loader);
        if (exist != null) {
            log.warn("操作日志快照加载器重复注册，后注册者将覆盖前者。moduleEntity={}，method={}",
                    moduleEntity, methodName);
        }
    }


    public OperationLogEntityLoader get(ModuleEntityEnum moduleEntity,
                                        String methodName) {
        if (moduleEntity == null) {
            return null;
        }
        Map<String, OperationLogEntityLoader> byMethod = loaders.get(moduleEntity);
        if (byMethod == null || byMethod.isEmpty()) {
            return null;
        }
        return byMethod.get(methodName);
    }

}
