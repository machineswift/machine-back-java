package com.machine.starter.web.operateLog;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * 操作日志快照请求级缓存。
 * <p>
 * before/after 两次快照加载在同一请求内共享只读的基础数据（如后台分类全量列表），
 * 避免同一次操作日志采集重复发起远程调用。缓存只在当前线程、当前请求内有效，
 * 由 {@link OperationLogAspect} 负责开启与释放，不会跨请求产生脏数据。
 */
public final class OperationLogSnapshotCache {

    private static final ThreadLocal<Map<String, Object>> CACHE = new ThreadLocal<>();

    private static final ThreadLocal<Integer> DEPTH = new ThreadLocal<>();

    private OperationLogSnapshotCache() {
    }

    /**
     * 开启缓存；嵌套调用按深度计数，只有最外层真正创建/释放。
     */
    public static void open() {
        Integer depth = DEPTH.get();
        if (depth == null || depth == 0) {
            CACHE.set(new HashMap<>());
        }
        DEPTH.set(depth == null ? 1 : depth + 1);
    }

    /**
     * 释放缓存。
     */
    public static void close() {
        Integer depth = DEPTH.get();
        if (depth == null || depth <= 1) {
            DEPTH.remove();
            CACHE.remove();
            return;
        }
        DEPTH.set(depth - 1);
    }

    /**
     * 命中缓存则直接返回，否则调用 supplier 并缓存结果；不在缓存生命周期内时直接执行。
     */
    @SuppressWarnings("unchecked")
    public static <T> T get(String key,
                            Supplier<T> supplier) {
        Map<String, Object> cache = CACHE.get();
        if (cache == null) {
            return supplier.get();
        }
        return (T) cache.computeIfAbsent(key, ignored -> supplier.get());
    }
}
