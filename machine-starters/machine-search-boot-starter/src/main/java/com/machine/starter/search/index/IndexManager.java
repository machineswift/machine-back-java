package com.machine.starter.search.index;

import java.util.Set;

/**
 * 索引生命周期管理：创建、版本滚动、别名切换、刷新。
 */
public interface IndexManager {

    String readAlias(IndexDefinition definition);

    String writeAlias(IndexDefinition definition);

    /**
     * 确保读别名存在；不存在时按最新版本创建物理索引并挂载读写别名。
     */
    void ensureIndex(IndexDefinition definition);

    /**
     * 创建下一个版本的物理索引，不切换别名。
     */
    String createNextIndex(IndexDefinition definition);

    /**
     * 将读写别名原子切换到指定物理索引。
     */
    void switchAlias(IndexDefinition definition,
                     String index);

    void refresh(String index);

    /**
     * 当前写别名指向的物理索引。
     */
    String currentWriteIndex(IndexDefinition definition);

    Set<String> aliasIndices(String alias);

}
