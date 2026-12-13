package com.machine.starter.search.index;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.ElasticsearchException;
import co.elastic.clients.elasticsearch.indices.GetAliasResponse;
import co.elastic.clients.elasticsearch.indices.GetIndexResponse;
import co.elastic.clients.elasticsearch.indices.get_alias.IndexAliases;
import co.elastic.clients.elasticsearch.indices.update_aliases.Action;
import com.machine.starter.search.SearchProperties;
import com.machine.starter.search.exception.ElasticsearchExceptionTranslator;
import com.machine.starter.search.exception.SearchErrorCode;
import com.machine.starter.search.exception.SearchException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;

import java.io.InputStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 基于原生 Java Client 的索引治理实现。
 */
@Slf4j
public class DefaultIndexManager implements IndexManager {

    private static final int STATUS_NOT_FOUND = 404;

    private final ElasticsearchClient client;

    private final SearchProperties properties;

    private final ElasticsearchExceptionTranslator translator;

    private final Set<String> ensured = ConcurrentHashMap.newKeySet();

    public DefaultIndexManager(ElasticsearchClient client,
                               SearchProperties properties,
                               ElasticsearchExceptionTranslator translator) {
        this.client = client;
        this.properties = properties;
        this.translator = translator;
    }

    @Override
    public String readAlias(IndexDefinition definition) {
        return definition.readAlias(properties.getIndexPrefix());
    }

    @Override
    public String writeAlias(IndexDefinition definition) {
        return definition.writeAlias(properties.getIndexPrefix());
    }

    @Override
    public void ensureIndex(IndexDefinition definition) {
        if (ensured.contains(definition.name())) {
            return;
        }
        synchronized (this) {
            if (ensured.contains(definition.name())) {
                return;
            }
            String readAlias = readAlias(definition);
            try {
                if (aliasExists(readAlias)) {
                    ensured.add(definition.name());
                    return;
                }
                if (!properties.isAutoCreateIndex()) {
                    throw new SearchException(SearchErrorCode.INDEX_INIT_FAILED,
                            "索引别名不存在且未开启自动创建：" + readAlias);
                }
                String latest = findLatestIndex(definition);
                String target = latest == null ? createNextIndex(definition) : latest;
                switchAlias(definition, target);
                ensured.add(definition.name());
            } catch (SearchException e) {
                throw e;
            } catch (Exception e) {
                throw translator.translate("ensureIndex", readAlias, null, e);
            }
        }
    }

    @Override
    public String createNextIndex(IndexDefinition definition) {
        try {
            String latest = findLatestIndex(definition);
            int nextVersion = latest == null ? 1 : parseVersion(definition, latest) + 1;
            String index = definition.physicalIndexPrefix(properties.getIndexPrefix()) + nextVersion;
            try (InputStream in = new ClassPathResource(definition.definitionLocation()).getInputStream()) {
                String body = new String(in.readAllBytes(), StandardCharsets.UTF_8);
                client.indices().create(c -> c.index(index).withJson(new StringReader(body)));
            }
            log.info("创建索引成功，index={}", index);
            return index;
        } catch (SearchException e) {
            throw e;
        } catch (Exception e) {
            throw translator.translate("createIndex", definition.name(), null, e);
        }
    }

    @Override
    public void switchAlias(IndexDefinition definition,
                            String index) {
        String readAlias = readAlias(definition);
        String writeAlias = writeAlias(definition);
        try {
            Set<String> readTargets = aliasIndices(readAlias);
            Set<String> writeTargets = aliasIndices(writeAlias);

            List<Action> actions = new ArrayList<>();
            for (String other : readTargets) {
                if (!other.equals(index)) {
                    actions.add(Action.of(a -> a.remove(r -> r.index(other).alias(readAlias))));
                }
            }
            for (String other : writeTargets) {
                if (!other.equals(index)) {
                    actions.add(Action.of(a -> a.remove(r -> r.index(other).alias(writeAlias))));
                }
            }
            actions.add(Action.of(a -> a.add(add -> add.index(index).alias(readAlias))));
            actions.add(Action.of(a -> a.add(add -> add.index(index).alias(writeAlias).isWriteIndex(true))));

            client.indices().updateAliases(u -> u.actions(actions));
            log.info("索引别名已切换，index={} readAlias={} writeAlias={}", index, readAlias, writeAlias);
        } catch (SearchException e) {
            throw e;
        } catch (Exception e) {
            throw translator.translate("switchAlias", index, null, e);
        }
    }

    @Override
    public void refresh(String index) {
        try {
            client.indices().refresh(r -> r.index(index));
            log.info("刷新索引成功，index={}", index);
        } catch (Exception e) {
            throw translator.translate("refreshIndex", index, null, e);
        }
    }

    @Override
    public String currentWriteIndex(IndexDefinition definition) {
        Set<String> targets = aliasIndices(writeAlias(definition));
        if (targets.isEmpty()) {
            ensureIndex(definition);
            targets = aliasIndices(writeAlias(definition));
        }
        return targets.stream().findFirst()
                .orElseThrow(() -> new SearchException(SearchErrorCode.INDEX_INIT_FAILED,
                        "索引写别名不存在：" + writeAlias(definition)));
    }

    @Override
    public Set<String> aliasIndices(String alias) {
        try {
            GetAliasResponse response = client.indices().getAlias(g -> g.name(alias));
            Map<String, IndexAliases> aliases = response.aliases();
            return aliases == null ? Set.of() : new HashSet<>(aliases.keySet());
        } catch (ElasticsearchException e) {
            if (e.status() == STATUS_NOT_FOUND) {
                return Set.of();
            }
            throw translator.translate("getAlias", alias, null, e);
        } catch (Exception e) {
            throw translator.translate("getAlias", alias, null, e);
        }
    }

    private boolean aliasExists(String alias) {
        try {
            return client.indices().existsAlias(b -> b.name(alias)).value();
        } catch (Exception e) {
            throw translator.translate("existsAlias", alias, null, e);
        }
    }

    private String findLatestIndex(IndexDefinition definition) {
        String prefix = definition.physicalIndexPrefix(properties.getIndexPrefix());
        try {
            GetIndexResponse response = client.indices().get(g -> g.index(prefix + "*"));
            return response.indices().keySet().stream()
                    .max(Comparator.comparingInt(index -> parseVersion(definition, index)))
                    .orElse(null);
        } catch (ElasticsearchException e) {
            if (e.status() == STATUS_NOT_FOUND) {
                return null;
            }
            throw translator.translate("findLatestIndex", prefix, null, e);
        } catch (Exception e) {
            throw translator.translate("findLatestIndex", prefix, null, e);
        }
    }

    private int parseVersion(IndexDefinition definition,
                             String index) {
        String prefix = definition.physicalIndexPrefix(properties.getIndexPrefix());
        if (!index.startsWith(prefix)) {
            return 0;
        }
        try {
            return Integer.parseInt(index.substring(prefix.length()));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

}
