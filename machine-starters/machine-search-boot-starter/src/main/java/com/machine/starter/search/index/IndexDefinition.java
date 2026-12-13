package com.machine.starter.search.index;

/**
 * 逻辑索引定义：物理索引按版本号滚动，读写通过别名完成。
 */
public record IndexDefinition(String name,
                              String definitionLocation) {

    private static final String WRITE_ALIAS_SUFFIX = "_write";

    private static final String VERSION_SEPARATOR = "_v";

    public IndexDefinition {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("索引名称不能为空");
        }
        if (definitionLocation == null || definitionLocation.isBlank()) {
            throw new IllegalArgumentException("索引定义资源路径不能为空");
        }
    }

    public String readAlias(String indexPrefix) {
        return indexPrefix + "_" + name;
    }

    public String writeAlias(String indexPrefix) {
        return indexPrefix + "_" + name + WRITE_ALIAS_SUFFIX;
    }

    public String physicalIndexPrefix(String indexPrefix) {
        return indexPrefix + "_" + name + VERSION_SEPARATOR;
    }

}
