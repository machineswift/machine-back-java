package com.machine.starter.search.index.brand;

import com.machine.starter.search.index.IndexManager;

import java.util.Set;

/**
 * 品牌索引治理入口。
 */
public class BrandIndexManager {

    private final IndexManager indexManager;

    public BrandIndexManager(IndexManager indexManager) {
        this.indexManager = indexManager;
    }

    public String readAlias() {
        return indexManager.readAlias(BrandIndexDefinition.DEFINITION);
    }

    public String writeAlias() {
        return indexManager.writeAlias(BrandIndexDefinition.DEFINITION);
    }

    public void ensureIndex() {
        indexManager.ensureIndex(BrandIndexDefinition.DEFINITION);
    }

    public String createNextIndex() {
        return indexManager.createNextIndex(BrandIndexDefinition.DEFINITION);
    }

    public void switchAlias(String index) {
        indexManager.switchAlias(BrandIndexDefinition.DEFINITION, index);
    }

    public void refreshIndex(String index) {
        indexManager.refresh(index);
    }

    public String currentWriteIndex() {
        return indexManager.currentWriteIndex(BrandIndexDefinition.DEFINITION);
    }

    public Set<String> aliasIndices(String alias) {
        return indexManager.aliasIndices(alias);
    }

}
