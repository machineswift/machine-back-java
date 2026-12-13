package com.machine.service.iam.biam.webhook.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookDeliveryTaskBatchCreateInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookDeliveryTaskBatchRetryInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookDeliveryTaskPageQueryInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookDeliveryTaskRepairInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookDeliveryTaskStatisticsInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookDeliveryTaskTrendInputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookDeliveryTaskCreatedOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookDeliveryTaskDetailOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookDeliveryTaskListOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookDeliveryTaskStatisticsOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookDeliveryTaskStatusOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookDeliveryTaskTrendOutputDto;
import com.machine.sdk.base.envm.BaseEnum;
import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.sdk.base.envm.biam.webhook.BIamWebhookDeliveryAttemptTypeEnum;
import com.machine.sdk.base.envm.biam.webhook.BIamWebhookDeliveryTaskStatusEnum;
import com.machine.sdk.base.exception.biam.BIamBusinessException;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.self.domain.WebhookDeliveryMessage;
import com.machine.sdk.self.envm.EventTypeEnum;
import com.machine.starter.mq.constant.MqWebhookTopicConstant;
import com.machine.starter.mq.producer.CustomerRocketMqPublisher;
import com.machine.starter.mq.support.MqTransactionHelper;
import com.machine.service.iam.biam.webhook.dao.IBIamWebhookDeliveryAttemptDao;
import com.machine.service.iam.biam.webhook.dao.IBIamWebhookDeliveryTaskDao;
import com.machine.service.iam.biam.webhook.dao.IBIamWebhookEndpointDao;
import com.machine.service.iam.biam.webhook.dao.IBIamWebhookEventRecordDao;
import com.machine.service.iam.biam.webhook.dao.mapper.entity.BIamWebhookDeliveryAttemptEntity;
import com.machine.service.iam.biam.webhook.dao.mapper.entity.BIamWebhookDeliveryTaskEntity;
import com.machine.service.iam.biam.webhook.dao.mapper.entity.BIamWebhookEndpointEntity;
import com.machine.service.iam.biam.webhook.dao.mapper.entity.BIamWebhookEventRecordEntity;
import com.machine.service.iam.biam.webhook.service.IBIamWebhookDeliveryTaskService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Webhook 投递任务
 */
@Slf4j
@Service
public class BIamWebhookDeliveryTaskServiceImpl implements IBIamWebhookDeliveryTaskService {

    private static final String COUNT_KEY = "cnt";
    private static final String OLDEST_TIME_KEY = "oldest_time";

    /**
     * 可重新投递的状态：最终失败、已过期、接收端不可投递导致的中断
     */
    private static final Set<BIamWebhookDeliveryTaskStatusEnum> RETRYABLE_STATUS_SET =
            EnumSet.of(BIamWebhookDeliveryTaskStatusEnum.FAILED,
                    BIamWebhookDeliveryTaskStatusEnum.EXPIRED,
                    BIamWebhookDeliveryTaskStatusEnum.PAUSED);

    /**
     * 可取消的状态：仅待投递
     */
    private static final Set<BIamWebhookDeliveryTaskStatusEnum> CANCELABLE_STATUS_SET =
            EnumSet.of(BIamWebhookDeliveryTaskStatusEnum.PENDING);

    @Autowired
    private IBIamWebhookDeliveryTaskDao webhookDeliveryTaskDao;

    @Autowired
    private IBIamWebhookDeliveryAttemptDao webhookDeliveryAttemptDao;

    @Autowired
    private IBIamWebhookEventRecordDao webhookEventRecordDao;

    @Autowired
    private IBIamWebhookEndpointDao webhookEndpointDao;

    @Autowired
    private CustomerRocketMqPublisher customerRocketMqPublisher;

    /**
     * 首投补发的最小间隔（秒），避免消息还在队列中时被重复补发
     */
    private static final long FIRST_ATTEMPT_RESEND_SECONDS = 300L;

    /**
     * 卡死判定：重试时间已过该秒数仍未重试
     */
    private static final long DEFAULT_STUCK_SECONDS = 120L;

    /**
     * 首投丢失判定：创建后该秒数仍未投递过
     */
    private static final long DEFAULT_FIRST_ATTEMPT_SECONDS = 300L;

    /**
     * 任务有效期（小时），超过后置为已过期
     */
    private static final long DEFAULT_EXPIRE_HOURS = 168L;

    @Override
    public List<BIamWebhookDeliveryTaskCreatedOutputDto> createBatch(
            BIamWebhookDeliveryTaskBatchCreateInputDto inputDto) {
        List<BIamWebhookDeliveryTaskBatchCreateInputDto.BIamWebhookDeliveryTaskCreateInputDto> taskList =
                inputDto.getTaskList();
        if (CollectionUtil.isEmpty(taskList)) {
            return Collections.emptyList();
        }

        // 按事件记录分组查出已创建的任务：同一批可能包含多个事件记录，不能只取第一条
        Map<String, Map<String, BIamWebhookDeliveryTaskEntity>> existsTaskMapByRecordId =
                new HashMap<>(2);
        for (String eventRecordId : taskList.stream()
                .map(BIamWebhookDeliveryTaskBatchCreateInputDto.BIamWebhookDeliveryTaskCreateInputDto::getEventRecordId)
                .collect(Collectors.toSet())) {
            existsTaskMapByRecordId.put(eventRecordId, webhookDeliveryTaskDao.listByEventRecordId(eventRecordId)
                    .stream()
                    .collect(Collectors.toMap(BIamWebhookDeliveryTaskEntity::getWebhookEndpointId,
                            Function.identity(), (oldValue, newValue) -> oldValue)));
        }

        List<BIamWebhookDeliveryTaskCreatedOutputDto> createdList = new ArrayList<>(taskList.size());
        for (BIamWebhookDeliveryTaskBatchCreateInputDto.BIamWebhookDeliveryTaskCreateInputDto task : taskList) {
            BIamWebhookDeliveryTaskEntity existsTask = existsTaskMapByRecordId
                    .getOrDefault(task.getEventRecordId(), Collections.emptyMap())
                    .get(task.getWebhookEndpointId());
            if (null != existsTask) {
                // 任务已存在但从未投递过（首投消息可能丢失），静默一段时间后补发一次首投消息
                long now = System.currentTimeMillis();
                long resendBefore = now - FIRST_ATTEMPT_RESEND_SECONDS * 1000;
                if (BIamWebhookDeliveryTaskStatusEnum.PENDING == existsTask.getStatus()
                        && (null == existsTask.getAttemptCount() || 0 == existsTask.getAttemptCount())
                        && null != existsTask.getCreateTime()
                        && existsTask.getCreateTime() < resendBefore
                        // 抢占成功才补发，避免并发重复投递；占位时间到点仍无进展时由补偿任务兜底
                        && webhookDeliveryTaskDao.claimFirstAttemptResend(existsTask.getId(), resendBefore,
                        now + FIRST_ATTEMPT_RESEND_SECONDS * 1000) > 0) {
                    createdList.add(buildCreatedOutput(existsTask));
                }
                continue;
            }

            BIamWebhookDeliveryTaskEntity entity = new BIamWebhookDeliveryTaskEntity();
            entity.setEventRecordId(task.getEventRecordId());
            entity.setWebhookEndpointId(task.getWebhookEndpointId());
            entity.setEventCode(task.getEventCode());
            entity.setStatus(BIamWebhookDeliveryTaskStatusEnum.PENDING);
            entity.setAttemptCount(0);
            try {
                webhookDeliveryTaskDao.insert(entity);
            } catch (DuplicateKeyException e) {
                // 并发重复投递同一事件，唯一键兜底后跳过
                log.warn("Webhook投递任务已存在忽略，webhookEndpointId={} eventRecordId={}",
                        task.getWebhookEndpointId(), task.getEventRecordId());
                continue;
            }
            createdList.add(buildCreatedOutput(entity));
        }
        return createdList;
    }

    @Override
    public BIamWebhookDeliveryTaskStatusOutputDto status(IdRequest request) {
        BIamWebhookDeliveryTaskEntity entity = webhookDeliveryTaskDao.getById(request.getId());
        if (null == entity) {
            return null;
        }
        BIamWebhookDeliveryTaskStatusOutputDto outputDto = new BIamWebhookDeliveryTaskStatusOutputDto();
        outputDto.setId(entity.getId());
        outputDto.setStatus(entity.getStatus());
        outputDto.setAttemptCount(null == entity.getAttemptCount() ? 0 : entity.getAttemptCount());
        return outputDto;
    }

    /**
     * 修复卡死任务：超过有效期置为已过期，其余按事件记录重建消息重发
     */
    @Override
    public int repairStuck(BIamWebhookDeliveryTaskRepairInputDto inputDto) {
        long now = System.currentTimeMillis();
        long stuckSeconds = null == inputDto.getStuckSeconds() ? DEFAULT_STUCK_SECONDS : inputDto.getStuckSeconds();
        long expireHours = null == inputDto.getExpireHours() ? DEFAULT_EXPIRE_HOURS : inputDto.getExpireHours();
        long retryBefore = now - stuckSeconds * 1000;
        long firstAttemptBefore = now - Math.max(stuckSeconds, DEFAULT_FIRST_ATTEMPT_SECONDS) * 1000;
        long expireBefore = now - expireHours * 60 * 60 * 1000;

        List<BIamWebhookDeliveryTaskEntity> stuckTaskList =
                webhookDeliveryTaskDao.listStuck(retryBefore, firstAttemptBefore, inputDto.getLimit());
        if (CollectionUtil.isEmpty(stuckTaskList)) {
            return 0;
        }

        int repaired = 0;
        long nextRetryTime = now + stuckSeconds * 1000;
        for (BIamWebhookDeliveryTaskEntity task : stuckTaskList) {
            if (task.getCreateTime() < expireBefore) {
                repaired += webhookDeliveryTaskDao.updateStatus(task.getId(),
                        Set.of(BIamWebhookDeliveryTaskStatusEnum.PENDING),
                        BIamWebhookDeliveryTaskStatusEnum.EXPIRED);
                continue;
            }

            // 先抢占重试时间占位，只有抢占成功的调用方补发，避免多实例/重叠执行重复投递
            if (webhookDeliveryTaskDao.claimForRepair(task.getId(), retryBefore, firstAttemptBefore,
                    nextRetryTime) == 0) {
                continue;
            }
            publishRetryDelivery(task, BIamWebhookDeliveryTaskStatusEnum.PENDING);
            repaired++;
        }
        log.info("Webhook卡死任务修复完成，扫描={} 处理={}", stuckTaskList.size(), repaired);
        return repaired;
    }

    @Override
    public BIamWebhookDeliveryTaskDetailOutputDto detail(IdRequest request) {
        BIamWebhookDeliveryTaskEntity entity = webhookDeliveryTaskDao.getById(request.getId());
        if (null == entity) {
            return null;
        }

        BIamWebhookDeliveryTaskDetailOutputDto outputDto =
                JSONUtil.toBean(JSONUtil.toJsonStr(entity), BIamWebhookDeliveryTaskDetailOutputDto.class);

        // 载荷、事件时间、链路ID、事件标识统一取自事件记录，投递任务只保存引用
        BIamWebhookEventRecordEntity eventRecord = webhookEventRecordDao.getById(entity.getEventRecordId());
        if (null != eventRecord) {
            outputDto.setEventKey(eventRecord.getEventKey());
            outputDto.setPayload(eventRecord.getPayload());
            outputDto.setEventTime(eventRecord.getEventTime());
            outputDto.setTraceId(eventRecord.getTraceId());
        }

        List<BIamWebhookDeliveryAttemptEntity> attemptEntityList =
                webhookDeliveryAttemptDao.listByDeliveryTaskId(entity.getId());
        if (CollectionUtil.isEmpty(attemptEntityList)) {
            outputDto.setAttemptList(Collections.emptyList());
        } else {
            outputDto.setAttemptList(JSONUtil.toList(JSONUtil.toJsonStr(attemptEntityList),
                    BIamWebhookDeliveryTaskDetailOutputDto.Attempt.class));
        }
        return outputDto;
    }

    @Override
    public BIamWebhookDeliveryTaskStatisticsOutputDto statistics(BIamWebhookDeliveryTaskStatisticsInputDto inputDto) {
        Map<String, Long> statusCountMap = webhookDeliveryTaskDao.countGroupByStatus(inputDto);

        long totalTaskCount = 0L;
        for (Long count : statusCountMap.values()) {
            totalTaskCount += null == count ? 0L : count;
        }

        BIamWebhookDeliveryTaskStatisticsOutputDto outputDto = new BIamWebhookDeliveryTaskStatisticsOutputDto();
        outputDto.setTotalTaskCount(totalTaskCount);
        outputDto.setSuccessTaskCount(statusCountMap.getOrDefault(BIamWebhookDeliveryTaskStatusEnum.SUCCESS.getCode(), 0L));
        outputDto.setFailedTaskCount(statusCountMap.getOrDefault(BIamWebhookDeliveryTaskStatusEnum.FAILED.getCode(), 0L));
        outputDto.setExpiredTaskCount(statusCountMap.getOrDefault(BIamWebhookDeliveryTaskStatusEnum.EXPIRED.getCode(), 0L));
        outputDto.setCancelledTaskCount(statusCountMap.getOrDefault(BIamWebhookDeliveryTaskStatusEnum.CANCELED.getCode(), 0L));
        outputDto.setPausedTaskCount(statusCountMap.getOrDefault(BIamWebhookDeliveryTaskStatusEnum.PAUSED.getCode(), 0L));

        // 积压量按当前时刻统计，不受时间范围与筛选条件影响
        Map<String, Object> pendingSummary = webhookDeliveryTaskDao.selectPendingSummary();
        outputDto.setPendingTaskCount(toLong(pendingSummary.get(COUNT_KEY)));
        outputDto.setOldestPendingTime(toLongOrNull(pendingSummary.get(OLDEST_TIME_KEY)));
        return outputDto;
    }

    @Override
    public List<BIamWebhookDeliveryTaskTrendOutputDto> trend(BIamWebhookDeliveryTaskTrendInputDto inputDto) {
        return webhookDeliveryTaskDao.trend(inputDto);
    }

    @Override
    public Page<BIamWebhookDeliveryTaskListOutputDto> selectPage(BIamWebhookDeliveryTaskPageQueryInputDto inputDto) {
        Page<BIamWebhookDeliveryTaskEntity> page = webhookDeliveryTaskDao.selectPage(inputDto);
        Page<BIamWebhookDeliveryTaskListOutputDto> pageResult =
                new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        if (CollectionUtil.isEmpty(page.getRecords())) {
            return pageResult;
        }
        pageResult.setRecords(JSONUtil.toList(JSONUtil.toJsonStr(page.getRecords()),
                BIamWebhookDeliveryTaskListOutputDto.class));
        return pageResult;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int retry(IdRequest request) {
        return retryOne(request.getId());
    }

    @Override
    public int batchRetry(BIamWebhookDeliveryTaskBatchRetryInputDto inputDto) {
        List<String> idList = inputDto.getIdList();
        if (CollectionUtil.isEmpty(idList)) {
            return 0;
        }

        Set<String> distinctIdSet = new LinkedHashSet<>(idList);
        int retried = 0;
        for (String taskId : distinctIdSet) {
            try {
                retried += retryOne(taskId);
            } catch (BIamBusinessException e) {
                log.warn("Webhook批量重新投递跳过任务，deliveryTaskId={} reason={}", taskId, e.getMessage());
            } catch (Exception e) {
                log.error("Webhook批量重新投递任务异常，deliveryTaskId={}", taskId, e);
            }
        }
        log.info("Webhook批量重新投递完成，提交={} 去重后={} 成功={}",
                idList.size(), distinctIdSet.size(), retried);
        return retried;
    }

    /**
     * 单条重新投递：状态机 CAS 认领后重发，返回受影响行数（0 表示无需处理）
     */
    private int retryOne(String taskId) {
        BIamWebhookDeliveryTaskEntity entity = webhookDeliveryTaskDao.getById(taskId);
        if (null == entity) {
            throw new BIamBusinessException("biam.webhookDeliveryTask.service.retry.notExists",
                    "投递任务不存在");
        }

        if (BIamWebhookDeliveryTaskStatusEnum.PENDING == entity.getStatus()) {
            // 立即重试：状态不变，只清空重试时间（CAS 保证并发下只有一次生效）
            int rows = webhookDeliveryTaskDao.updateStatus(entity.getId(),
                    Set.of(BIamWebhookDeliveryTaskStatusEnum.PENDING),
                    BIamWebhookDeliveryTaskStatusEnum.PENDING);
            if (rows == 0) {
                throw new BIamBusinessException("biam.webhookDeliveryTask.service.retry.statusChanged",
                        "任务状态已发生变化，请刷新后重试");
            }
            publishRetryDelivery(entity, BIamWebhookDeliveryTaskStatusEnum.PENDING);
            return rows;
        }

        if (!RETRYABLE_STATUS_SET.contains(entity.getStatus())) {
            throw new BIamBusinessException("biam.webhookDeliveryTask.service.retry.statusNotAllowed",
                    "仅失败、已过期、已暂停或待投递的任务可以重新投递，当前状态："
                            + entity.getStatus().getMessage());
        }

        BIamWebhookDeliveryTaskStatusEnum originalStatus = entity.getStatus();
        int rows = webhookDeliveryTaskDao.updateStatus(entity.getId(), RETRYABLE_STATUS_SET,
                BIamWebhookDeliveryTaskStatusEnum.PENDING);
        if (rows == 0) {
            throw new BIamBusinessException("biam.webhookDeliveryTask.service.retry.statusChanged",
                    "任务状态已发生变化，请刷新后重试");
        }

        publishRetryDelivery(entity, originalStatus);
        return rows;
    }

    /**
     * 取消投递：仅待投递任务可取消
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int cancel(IdRequest request) {
        BIamWebhookDeliveryTaskEntity entity = webhookDeliveryTaskDao.getById(request.getId());
        if (null == entity) {
            throw new BIamBusinessException("biam.webhookDeliveryTask.service.cancel.notExists",
                    "投递任务不存在");
        }
        if (!CANCELABLE_STATUS_SET.contains(entity.getStatus())) {
            throw new BIamBusinessException("biam.webhookDeliveryTask.service.cancel.statusNotAllowed",
                    "仅待投递任务可以取消，当前状态：" + entity.getStatus().getMessage());
        }

        int rows = webhookDeliveryTaskDao.updateStatus(entity.getId(), CANCELABLE_STATUS_SET,
                BIamWebhookDeliveryTaskStatusEnum.CANCELED);
        if (rows == 0) {
            throw new BIamBusinessException("biam.webhookDeliveryTask.service.cancel.statusChanged",
                    "任务状态已发生变化，请刷新后重试");
        }
        return rows;
    }

    /**
     * 接收端恢复可投递后，把该接收端「已暂停」的任务续投。
     * <p>
     * 逐个用状态机 CAS 认领，只有认领成功的任务才补发消息，天然支持并发/多实例调用。
     */
    @Override
    public int requeuePaused(String webhookEndpointId,
                             int limit) {
        BIamWebhookEndpointEntity endpoint = webhookEndpointDao.getById(webhookEndpointId);
        if (null == endpoint
                || StatusEnum.ENABLE != endpoint.getStatus()
                || Boolean.TRUE.equals(endpoint.getPauseFlag())) {
            // 接收端仍不可投递，保持暂停，等待下一次恢复
            return 0;
        }

        List<BIamWebhookDeliveryTaskEntity> pausedTaskList = webhookDeliveryTaskDao.listByEndpointIdAndStatus(
                webhookEndpointId, BIamWebhookDeliveryTaskStatusEnum.PAUSED, limit);
        if (CollectionUtil.isEmpty(pausedTaskList)) {
            return 0;
        }

        int requeued = 0;
        for (BIamWebhookDeliveryTaskEntity task : pausedTaskList) {
            int rows = webhookDeliveryTaskDao.updateStatus(task.getId(),
                    Set.of(BIamWebhookDeliveryTaskStatusEnum.PAUSED),
                    BIamWebhookDeliveryTaskStatusEnum.PENDING);
            if (rows == 0) {
                continue;
            }
            publishRetryDelivery(task, BIamWebhookDeliveryTaskStatusEnum.PAUSED);
            requeued++;
        }
        log.info("Webhook续投已暂停任务，webhookEndpointId={} 扫描={} 续投={}",
                webhookEndpointId, pausedTaskList.size(), requeued);
        return requeued;
    }

    private BIamWebhookDeliveryTaskCreatedOutputDto buildCreatedOutput(BIamWebhookDeliveryTaskEntity entity) {
        BIamWebhookDeliveryTaskCreatedOutputDto outputDto = new BIamWebhookDeliveryTaskCreatedOutputDto();
        outputDto.setId(entity.getId());
        outputDto.setWebhookEndpointId(entity.getWebhookEndpointId());
        return outputDto;
    }

    /**
     * 下一次投递序号：取「已执行次数」与「已有执行记录最大序号」的较大值加一，
     * 避免执行记录写入失败导致序号回退后与已存在记录冲突（冲突消息会被幂等逻辑直接丢弃）
     */
    private int nextAttemptNo(BIamWebhookDeliveryTaskEntity entity) {
        int attemptCount = null == entity.getAttemptCount() ? 0 : entity.getAttemptCount();
        int maxAttemptNo = webhookDeliveryAttemptDao.listByDeliveryTaskId(entity.getId()).stream()
                .map(BIamWebhookDeliveryAttemptEntity::getAttemptNo)
                .filter(java.util.Objects::nonNull)
                .mapToInt(Integer::intValue)
                .max()
                .orElse(0);
        return Math.max(attemptCount, maxAttemptNo) + 1;
    }

    /**
     * 按事件记录重建投递消息；发送失败时把任务退回原状态，保证“重新投递”可以再次触发
     */
    private void publishRetryDelivery(BIamWebhookDeliveryTaskEntity entity,
                                      BIamWebhookDeliveryTaskStatusEnum originalStatus) {
        BIamWebhookEventRecordEntity eventRecord = webhookEventRecordDao.getById(entity.getEventRecordId());
        if (null == eventRecord) {
            log.error("Webhook重新投递失败，事件记录不存在，deliveryTaskId={} eventRecordId={}",
                    entity.getId(), entity.getEventRecordId());
            return;
        }

        EventTypeEnum eventType;
        try {
            eventType = BaseEnum.getInstance(EventTypeEnum.class, eventRecord.getEventCode());
        } catch (IllegalArgumentException e) {
            log.error("Webhook重新投递失败，事件编码无对应枚举，deliveryTaskId={} eventCode={}",
                    entity.getId(), eventRecord.getEventCode());
            return;
        }

        int attemptNo = nextAttemptNo(entity);
        WebhookDeliveryMessage<Object> deliveryMessage = new WebhookDeliveryMessage<>(
                entity.getId(),
                entity.getWebhookEndpointId(),
                eventRecord.getEventKey(),
                eventType,
                eventRecord.getEventTime(),
                attemptNo,
                eventRecord.getPayload());
        deliveryMessage.setAttemptType(BIamWebhookDeliveryAttemptTypeEnum.MANUAL);

        MqTransactionHelper.afterCommit(() -> {
            try {
                customerRocketMqPublisher.sendDelay(MqWebhookTopicConstant.WEBHOOK_DELIVERY_TOPIC, deliveryMessage, 0L);
                log.info("Webhook重新投递已发送投递消息，deliveryTaskId={} attemptNo={}", entity.getId(), attemptNo);
            } catch (Exception e) {
                log.error("Webhook重新投递发送消息失败，任务退回原状态，deliveryTaskId={} attemptNo={}",
                        entity.getId(), attemptNo, e);
                webhookDeliveryTaskDao.updateStatus(entity.getId(),
                        Set.of(BIamWebhookDeliveryTaskStatusEnum.PENDING), originalStatus);
            }
        });
    }

    private long toLong(Object value) {
        return null == value ? 0L : ((Number) value).longValue();
    }

    private Long toLongOrNull(Object value) {
        return null == value ? null : ((Number) value).longValue();
    }

}