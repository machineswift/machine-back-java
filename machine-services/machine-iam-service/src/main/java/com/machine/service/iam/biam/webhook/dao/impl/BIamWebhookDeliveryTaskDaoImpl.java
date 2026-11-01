package com.machine.service.iam.biam.webhook.dao.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.AbstractWrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookDeliveryTaskPageQueryInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookDeliveryTaskStatisticsInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookDeliveryTaskTrendInputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookDeliveryTaskTrendOutputDto;
import com.machine.sdk.base.envm.biam.webhook.BIamWebhookDeliveryTaskStatusEnum;
import com.machine.service.iam.biam.webhook.dao.IBIamWebhookDeliveryTaskDao;
import com.machine.service.iam.biam.webhook.dao.mapper.BIamWebhookDeliveryTaskMapper;
import com.machine.service.iam.biam.webhook.dao.mapper.entity.BIamWebhookDeliveryTaskEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Repository
public class BIamWebhookDeliveryTaskDaoImpl implements IBIamWebhookDeliveryTaskDao {

    private static final String STATUS_COLUMN = "status";
    private static final String COUNT_ALIAS = "cnt";

    @Autowired
    private BIamWebhookDeliveryTaskMapper webhookDeliveryTaskMapper;

    @Override
    public String insert(BIamWebhookDeliveryTaskEntity entity) {
        webhookDeliveryTaskMapper.insert(entity);
        return entity.getId();
    }

    @Override
    public int updateStatus(String id,
                            Collection<BIamWebhookDeliveryTaskStatusEnum> expectedStatusSet,
                            BIamWebhookDeliveryTaskStatusEnum targetStatus) {
        if (CollectionUtil.isEmpty(expectedStatusSet)) {
            return 0;
        }

        boolean resetNextRetryTime = BIamWebhookDeliveryTaskStatusEnum.PENDING == targetStatus;

        BIamWebhookDeliveryTaskEntity entity = new BIamWebhookDeliveryTaskEntity();
        entity.setStatus(targetStatus);

        LambdaUpdateWrapper<BIamWebhookDeliveryTaskEntity> wrapper =
                new LambdaUpdateWrapper<BIamWebhookDeliveryTaskEntity>()
                        .eq(BIamWebhookDeliveryTaskEntity::getId, id)
                        .in(BIamWebhookDeliveryTaskEntity::getStatus, expectedStatusSet);
        if (resetNextRetryTime) {
            // 回到待投递时需要清掉上一轮的重试时间，否则会被卡死补偿任务立即再次补发
            wrapper.set(BIamWebhookDeliveryTaskEntity::getNextRetryTime, null);
        }
        return webhookDeliveryTaskMapper.update(entity, wrapper);
    }

    @Override
    public int updateAttemptResult(String id,
                                   BIamWebhookDeliveryTaskStatusEnum targetStatus,
                                   int attemptNo,
                                   long attemptTime,
                                   Long nextRetryTime,
                                   Long successTime) {
        BIamWebhookDeliveryTaskEntity entity = new BIamWebhookDeliveryTaskEntity();
        entity.setStatus(targetStatus);
        entity.setLastAttemptTime(attemptTime);
        entity.setSuccessTime(successTime);

        // next_retry_time 需要支持置空，用 set() 显式写入；仅推进待投递任务
        LambdaUpdateWrapper<BIamWebhookDeliveryTaskEntity> wrapper =
                new LambdaUpdateWrapper<BIamWebhookDeliveryTaskEntity>()
                        .eq(BIamWebhookDeliveryTaskEntity::getId, id)
                        .eq(BIamWebhookDeliveryTaskEntity::getStatus, BIamWebhookDeliveryTaskStatusEnum.PENDING)
                        // 乱序/重投的旧消息不允许把已执行次数改小
                        .setSql("attempt_count = GREATEST(attempt_count, " + Math.max(attemptNo, 1) + ")")
                        .set(BIamWebhookDeliveryTaskEntity::getNextRetryTime, nextRetryTime);
        return webhookDeliveryTaskMapper.update(entity, wrapper);
    }

    @Override
    public Map<String, Long> countGroupByStatus(BIamWebhookDeliveryTaskStatisticsInputDto inputDto) {
        List<Map<String, Object>> rows = webhookDeliveryTaskMapper.countGroupByStatus(inputDto);
        if (CollectionUtil.isEmpty(rows)) {
            return Collections.emptyMap();
        }

        Map<String, Long> result = new HashMap<>(rows.size());
        for (Map<String, Object> row : rows) {
            Object status = row.get(STATUS_COLUMN);
            if (null == status) {
                continue;
            }
            result.put(status.toString(), toLong(row.get(COUNT_ALIAS)));
        }
        return result;
    }

    @Override
    public Map<String, Object> selectPendingSummary() {
        Map<String, Object> row = webhookDeliveryTaskMapper.selectPendingSummary();
        return null == row ? Collections.emptyMap() : row;
    }

    @Override
    public BIamWebhookDeliveryTaskEntity getById(String id) {
        return webhookDeliveryTaskMapper.selectById(id);
    }

    @Override
    public List<BIamWebhookDeliveryTaskEntity> listByEventRecordId(String eventRecordId) {
        if (StrUtil.isEmpty(eventRecordId)) {
            return Collections.emptyList();
        }

        LambdaQueryWrapper<BIamWebhookDeliveryTaskEntity> wrapper =
                new LambdaQueryWrapper<BIamWebhookDeliveryTaskEntity>()
                        .eq(BIamWebhookDeliveryTaskEntity::getEventRecordId, eventRecordId);
        return webhookDeliveryTaskMapper.selectList(wrapper);
    }

    @Override
    public Page<BIamWebhookDeliveryTaskEntity> selectPage(BIamWebhookDeliveryTaskPageQueryInputDto inputDto) {
        IPage<BIamWebhookDeliveryTaskEntity> page = new Page<>(inputDto.getCurrent(), inputDto.getSize());
        return webhookDeliveryTaskMapper.selectPage(inputDto, page);
    }

    @Override
    public List<BIamWebhookDeliveryTaskTrendOutputDto> trend(BIamWebhookDeliveryTaskTrendInputDto inputDto) {
        return webhookDeliveryTaskMapper.trend(inputDto);
    }

    @Override
    public List<BIamWebhookDeliveryTaskEntity> listStuck(long retryBefore,
                                                         long firstAttemptBefore,
                                                         int limit) {
        LambdaQueryWrapper<BIamWebhookDeliveryTaskEntity> wrapper =
                new LambdaQueryWrapper<BIamWebhookDeliveryTaskEntity>()
                        .eq(BIamWebhookDeliveryTaskEntity::getStatus, BIamWebhookDeliveryTaskStatusEnum.PENDING);
        applyStuckCondition(wrapper, retryBefore, firstAttemptBefore);
        wrapper.orderByAsc(BIamWebhookDeliveryTaskEntity::getCreateTime)
                .last("limit " + Math.max(limit, 1));
        return webhookDeliveryTaskMapper.selectList(wrapper);
    }

    /**
     * 认领待修复任务：条件与 {@link #listStuck} 一致，只有把重试时间占位成功的调用方才能补发消息
     */
    @Override
    public int claimForRepair(String id,
                              long retryBefore,
                              long firstAttemptBefore,
                              long nextRetryTime) {
        LambdaUpdateWrapper<BIamWebhookDeliveryTaskEntity> wrapper =
                new LambdaUpdateWrapper<BIamWebhookDeliveryTaskEntity>()
                        .set(BIamWebhookDeliveryTaskEntity::getNextRetryTime, nextRetryTime)
                        .eq(BIamWebhookDeliveryTaskEntity::getId, id)
                        .eq(BIamWebhookDeliveryTaskEntity::getStatus, BIamWebhookDeliveryTaskStatusEnum.PENDING);
        applyStuckCondition(wrapper, retryBefore, firstAttemptBefore);
        return webhookDeliveryTaskMapper.update(null, wrapper);
    }

    @Override
    public int claimFirstAttemptResend(String id,
                                       long createBefore,
                                       long nextRetryTime) {
        LambdaUpdateWrapper<BIamWebhookDeliveryTaskEntity> wrapper =
                new LambdaUpdateWrapper<BIamWebhookDeliveryTaskEntity>()
                        .set(BIamWebhookDeliveryTaskEntity::getNextRetryTime, nextRetryTime)
                        .eq(BIamWebhookDeliveryTaskEntity::getId, id)
                        .eq(BIamWebhookDeliveryTaskEntity::getStatus, BIamWebhookDeliveryTaskStatusEnum.PENDING)
                        .eq(BIamWebhookDeliveryTaskEntity::getAttemptCount, 0)
                        .isNull(BIamWebhookDeliveryTaskEntity::getNextRetryTime)
                        .lt(BIamWebhookDeliveryTaskEntity::getCreateTime, createBefore);
        return webhookDeliveryTaskMapper.update(null, wrapper);
    }

    @Override
    public List<BIamWebhookDeliveryTaskEntity> listByEndpointIdAndStatus(String webhookEndpointId,
                                                                        BIamWebhookDeliveryTaskStatusEnum status,
                                                                        int limit) {
        LambdaQueryWrapper<BIamWebhookDeliveryTaskEntity> wrapper =
                new LambdaQueryWrapper<BIamWebhookDeliveryTaskEntity>()
                        .eq(BIamWebhookDeliveryTaskEntity::getWebhookEndpointId, webhookEndpointId)
                        .eq(BIamWebhookDeliveryTaskEntity::getStatus, status)
                        .orderByAsc(BIamWebhookDeliveryTaskEntity::getCreateTime)
                        .last("limit " + Math.max(limit, 1));
        return webhookDeliveryTaskMapper.selectList(wrapper);
    }

    /**
     * 卡死判定：
     * 1）已到重试时间但超时未重试（消息丢失）
     * 2）从未投递过且创建时间早于阈值（首投消息丢失）
     * 3）执行过但没有下一次重试时间（执行记录写入失败导致状态未推进）
     */
    private <W extends AbstractWrapper<BIamWebhookDeliveryTaskEntity,
            SFunction<BIamWebhookDeliveryTaskEntity, ?>, W>> void applyStuckCondition(
            W wrapper,
            long retryBefore,
            long firstAttemptBefore) {
        wrapper.and(w -> w
                .nested(n -> n.isNotNull(BIamWebhookDeliveryTaskEntity::getNextRetryTime)
                        .lt(BIamWebhookDeliveryTaskEntity::getNextRetryTime, retryBefore))
                .or(o -> o.eq(BIamWebhookDeliveryTaskEntity::getAttemptCount, 0)
                        .isNull(BIamWebhookDeliveryTaskEntity::getNextRetryTime)
                        .lt(BIamWebhookDeliveryTaskEntity::getCreateTime, firstAttemptBefore))
                .or(o -> o.gt(BIamWebhookDeliveryTaskEntity::getAttemptCount, 0)
                        .isNull(BIamWebhookDeliveryTaskEntity::getNextRetryTime)
                        .isNotNull(BIamWebhookDeliveryTaskEntity::getLastAttemptTime)
                        .lt(BIamWebhookDeliveryTaskEntity::getLastAttemptTime, retryBefore)));
    }

    private long toLong(Object value) {
        return ObjectUtil.isEmpty(value) ? 0L : ((Number) value).longValue();
    }
}
