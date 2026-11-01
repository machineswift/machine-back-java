package com.machine.starter.redis.cache.biam;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.machine.client.data.leaf.IDataLeaf4RedisClient;
import com.machine.client.iam.biam.webhook.IBIamWebhookEndpointClient;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEndpointCacheOutputDto;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.starter.redis.command.CustomerRedisCommands;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

import static com.machine.sdk.base.constant.CommonConstant.REDIS_KEY_SEPARATOR_COLON;
import static com.machine.starter.redis.constant.RedisLockPrefixConstant.Iam.LOCK_IAM_WEBHOOK_ENDPOINT;
import static com.machine.starter.redis.constant.RedisLockPrefixConstant.Iam.LOCK_IAM_WEBHOOK_ENDPOINT_GLOBAL_VERSION;
import static com.machine.starter.redis.constant.RedisPrefix4BIamConstant.WebhookEndpoint.BIAM_WEBHOOK_ENDPOINT_DATA;
import static com.machine.starter.redis.constant.RedisPrefix4BIamConstant.WebhookEndpoint.BIAM_WEBHOOK_ENDPOINT_GLOBAL_VERSION_KEY;
import static com.machine.starter.redis.constant.RedisPrefix4BIamConstant.WebhookEndpoint.BIAM_WEBHOOK_ENDPOINT_ID_LIST;

/**
 * Webhook 接收端缓存（纯 Redis，失效逻辑与用户权限缓存一致）
 */
@Slf4j
@Component
public class RedisBIamWebhookEndpointCache {

    private static final long GLOBAL_VERSION_EXPIRE_SECONDS = 6 * 60 * 60;

    private static final long ENDPOINT_DATA_EXPIRE_SECONDS = 6 * 60 * 60 + 60;

    private static final long ENDPOINT_ID_LIST_EXPIRE_SECONDS = 5 * 60;

    @Autowired
    private RedissonClient redissonClient;

    @Autowired
    private CustomerRedisCommands customerRedisCommands;

    @Autowired
    private IDataLeaf4RedisClient leaf4RedisClient;

    @Autowired
    private IBIamWebhookEndpointClient webhookEndpointClient;

    /**
     * 按接收端ID获取缓存数据，接收端不存在返回 null
     */
    public BIamWebhookEndpointCacheOutputDto getByEndpointId(String endpointId) {
        if (StrUtil.isEmpty(endpointId)) {
            return null;
        }

        String globalVersion = getGlobalVersion();

        BIamWebhookEndpointCacheOutputDto outputDto = readDataFromRedis(globalVersion, endpointId);
        if (null != outputDto) {
            return outputDto;
        }

        // 缓存击穿
        RLock lock = redissonClient.getLock(LOCK_IAM_WEBHOOK_ENDPOINT + endpointId);
        try {
            lock.lock();

            outputDto = readDataFromRedis(globalVersion, endpointId);
            if (null != outputDto) {
                return outputDto;
            }

            outputDto = webhookEndpointClient.detailCache(new IdRequest(endpointId));
            if (null == outputDto) {
                return null;
            }

            customerRedisCommands.setex(buildDataKey(globalVersion, endpointId),
                    JSONUtil.toJsonStr(outputDto), ENDPOINT_DATA_EXPIRE_SECONDS);
            return outputDto;
        } finally {
            lock.unlock();
        }
    }

    /**
     * 全部可投递接收端ID（启用且未暂停）
     */
    public List<String> listAllId() {
        String globalVersion = getGlobalVersion();
        String idListKey = BIAM_WEBHOOK_ENDPOINT_ID_LIST + globalVersion;

        String idListJsonStr = customerRedisCommands.get(idListKey);
        if (StrUtil.isNotEmpty(idListJsonStr)) {
            return JSONUtil.toList(idListJsonStr, String.class);
        }

        // 缓存击穿
        RLock lock = redissonClient.getLock(LOCK_IAM_WEBHOOK_ENDPOINT_GLOBAL_VERSION);
        try {
            lock.lock();

            idListJsonStr = customerRedisCommands.get(idListKey);
            if (StrUtil.isNotEmpty(idListJsonStr)) {
                return JSONUtil.toList(idListJsonStr, String.class);
            }

            List<String> idList = webhookEndpointClient.listDeliveryEndpointId();
            customerRedisCommands.setex(idListKey, JSONUtil.toJsonStr(idList), ENDPOINT_ID_LIST_EXPIRE_SECONDS);
            return idList;
        } finally {
            lock.unlock();
        }
    }

    /**
     * 读取全局版本号；缺失时加锁取号并回填（防缓存击穿）
     */
    private String getGlobalVersion() {
        String globalVersion = customerRedisCommands.get(BIAM_WEBHOOK_ENDPOINT_GLOBAL_VERSION_KEY);
        if (StrUtil.isNotEmpty(globalVersion)) {
            return globalVersion;
        }

        // 缓存击穿
        RLock lock = redissonClient.getLock(LOCK_IAM_WEBHOOK_ENDPOINT_GLOBAL_VERSION);
        try {
            lock.lock();

            globalVersion = customerRedisCommands.get(BIAM_WEBHOOK_ENDPOINT_GLOBAL_VERSION_KEY);
            if (StrUtil.isNotEmpty(globalVersion)) {
                return globalVersion;
            }

            globalVersion = leaf4RedisClient.iamWebhookEndpoint();
            customerRedisCommands.setex(BIAM_WEBHOOK_ENDPOINT_GLOBAL_VERSION_KEY,
                    globalVersion, GLOBAL_VERSION_EXPIRE_SECONDS);
            return globalVersion;
        } finally {
            lock.unlock();
        }
    }

    private BIamWebhookEndpointCacheOutputDto readDataFromRedis(String globalVersion,
                                                                String endpointId) {
        String endpointJsonStr = customerRedisCommands.get(buildDataKey(globalVersion, endpointId));
        return StrUtil.isEmpty(endpointJsonStr)
                ? null
                : JSONUtil.toBean(endpointJsonStr, BIamWebhookEndpointCacheOutputDto.class);
    }

    private String buildDataKey(String globalVersion,
                                String endpointId) {
        return BIAM_WEBHOOK_ENDPOINT_DATA + globalVersion + REDIS_KEY_SEPARATOR_COLON + endpointId;
    }

}
