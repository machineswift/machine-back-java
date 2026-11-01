package com.machine.service.iam.biam.webhook.dao.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEndpointPageQueryInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookMonitorEndpointPageQueryInputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookMonitorEndpointOutputDto;
import com.machine.service.iam.biam.webhook.dao.IBIamWebhookEndpointDao;
import com.machine.service.iam.biam.webhook.dao.mapper.BIamWebhookEndpointMapper;
import com.machine.service.iam.biam.webhook.dao.mapper.entity.BIamWebhookEndpointEntity;
import com.machine.starter.redis.command.CustomerRedisCommands;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static com.machine.sdk.base.constant.CommonConstant.REDIS_KEY_SEPARATOR_COLON;
import static com.machine.starter.redis.constant.RedisPrefix4BIamConstant.WebhookEndpoint.BIAM_WEBHOOK_ENDPOINT_DATA;
import static com.machine.starter.redis.constant.RedisPrefix4BIamConstant.WebhookEndpoint.BIAM_WEBHOOK_ENDPOINT_GLOBAL_VERSION_KEY;
import static com.machine.starter.redis.constant.RedisPrefix4BIamConstant.WebhookEndpoint.BIAM_WEBHOOK_ENDPOINT_ID_LIST;

@Repository
public class BIamWebhookEndpointDaoImpl implements IBIamWebhookEndpointDao {

    @Autowired
    private BIamWebhookEndpointMapper webhookEndpointMapper;

    @Autowired
    private CustomerRedisCommands customerRedisCommands;

    @Override
    public String insert(BIamWebhookEndpointEntity entity) {
        webhookEndpointMapper.insert(entity);
        clearCache(entity.getId());
        return entity.getId();
    }

    @Override
    public int delete(String id) {
        BIamWebhookEndpointEntity dbEntity = webhookEndpointMapper.selectById(id);
        if (dbEntity == null) {
            return 0;
        }
        int count = webhookEndpointMapper.deleteById(id);
        if (count > 0) {
            clearCache(id);
        }
        return count;
    }

    @Override
    public int update(BIamWebhookEndpointEntity entity) {
        BIamWebhookEndpointEntity dbEntity = webhookEndpointMapper.selectById(entity.getId());
        if (dbEntity == null) {
            return 0;
        }
        int count = webhookEndpointMapper.updateById(entity);
        if (count > 0) {
            clearCache(entity.getId());
        }
        return count;
    }

    @Override
    public void clearCache(String id) {
        String globalVersion = customerRedisCommands.get(BIAM_WEBHOOK_ENDPOINT_GLOBAL_VERSION_KEY);
        if (StrUtil.isEmpty(globalVersion)) {
            return;
        }
        customerRedisCommands.del(BIAM_WEBHOOK_ENDPOINT_DATA
                + globalVersion + REDIS_KEY_SEPARATOR_COLON + id);
        // 接收端增删改会改变可投递集合，全量ID缓存同步失效
        customerRedisCommands.del(BIAM_WEBHOOK_ENDPOINT_ID_LIST + globalVersion);
    }

    @Override
    public long countByName(String name) {
        Wrapper<BIamWebhookEndpointEntity> wrapper = new LambdaQueryWrapper<BIamWebhookEndpointEntity>()
                .eq(BIamWebhookEndpointEntity::getName, name);
        return webhookEndpointMapper.selectCount(wrapper);
    }

    @Override
    public List<Map<String, Object>> countGroupByStatusAndPauseFlag() {
        return webhookEndpointMapper.countGroupByStatusAndPauseFlag();
    }

    @Override
    public BIamWebhookEndpointEntity getById(String id) {
        return webhookEndpointMapper.selectById(id);
    }

    @Override
    public List<BIamWebhookEndpointEntity> listSimpleByIdSet(Set<String> idSet) {
        if (CollectionUtil.isEmpty(idSet)) {
            return Collections.emptyList();
        }

        Wrapper<BIamWebhookEndpointEntity> wrapper = new LambdaQueryWrapper<BIamWebhookEndpointEntity>()
                .select(BIamWebhookEndpointEntity::getId,
                        BIamWebhookEndpointEntity::getName)
                .in(BIamWebhookEndpointEntity::getId, idSet);
        return webhookEndpointMapper.selectList(wrapper);
    }

    @Override
    public List<String> listDeliveryEndpointId() {
        return webhookEndpointMapper.listDeliveryEndpointId();
    }

    @Override
    public Page<BIamWebhookEndpointEntity> selectPage(BIamWebhookEndpointPageQueryInputDto inputDto) {
        IPage<BIamWebhookEndpointEntity> page = new Page<>(inputDto.getCurrent(), inputDto.getSize());
        return webhookEndpointMapper.selectPage(inputDto, page);
    }

    @Override
    public Page<BIamWebhookMonitorEndpointOutputDto> selectMonitorPage(BIamWebhookMonitorEndpointPageQueryInputDto inputDto) {
        IPage<BIamWebhookMonitorEndpointOutputDto> page = new Page<>(inputDto.getCurrent(), inputDto.getSize());
        return webhookEndpointMapper.selectMonitorPage(inputDto, page);
    }

}
