package com.machine.service.iam.biam.webhook.service.impl;

import cn.hutool.core.util.StrUtil;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookCircuitBreakerOperateInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookCircuitBreakerPolicyUpdateInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookCircuitBreakerResultInputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookCircuitBreakerDetailOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookCircuitBreakerStateCountOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookCircuitBreakerStateOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookCircuitBreakerWindowOutputDto;
import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.sdk.base.envm.biam.webhook.BIamWebhookCircuitBreakerStateEnum;
import com.machine.sdk.base.envm.biam.webhook.BIamWebhookDeliveryAttemptResultEnum;
import com.machine.sdk.base.exception.biam.BIamBusinessException;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.service.iam.biam.webhook.dao.IBIamWebhookCircuitBreakerDao;
import com.machine.service.iam.biam.webhook.dao.IBIamWebhookDeliveryAttemptDao;
import com.machine.service.iam.biam.webhook.dao.IBIamWebhookEndpointDao;
import com.machine.service.iam.biam.webhook.dao.mapper.entity.BIamWebhookCircuitBreakerEntity;
import com.machine.service.iam.biam.webhook.dao.mapper.entity.BIamWebhookEndpointEntity;
import com.machine.service.iam.biam.webhook.service.IBIamWebhookCircuitBreakerService;
import com.machine.service.iam.biam.webhook.service.IBIamWebhookDeliveryTaskService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Webhook 熔断器：状态流转与状态数据。
 * 状态流转必须带「当前状态 + 版本号」前置条件做原子更新，更新行数为 0 视为并发冲突。
 */
@Slf4j
@Service
public class BIamWebhookCircuitBreakerServiceImpl implements IBIamWebhookCircuitBreakerService {

    /**
     * 无熔断记录时的默认策略，与建表默认值保持一致
     */
    private static final int DEFAULT_FAILURE_THRESHOLD = 5;
    private static final BigDecimal DEFAULT_FAILURE_RATE_THRESHOLD = new BigDecimal("50.00");
    private static final int DEFAULT_MINIMUM_REQUEST_COUNT = 10;
    private static final int DEFAULT_FAILURE_WINDOW_SECONDS = 60;
    private static final int DEFAULT_OPEN_DURATION_SECONDS = 60;
    private static final int DEFAULT_HALF_OPEN_MAX_CALLS = 2;
    private static final int DEFAULT_HALF_OPEN_SUCCESS_THRESHOLD = 2;
    private static final int DEFAULT_HALF_OPEN_FAILURE_THRESHOLD = 1;

    private static final BigDecimal HUNDRED = new BigDecimal("100");

    /**
     * 状态更新并发冲突时的最大重试次数
     */
    private static final int MAX_UPDATE_ATTEMPTS = 3;

    /**
     * 半开配额被占满时，后续投递的最小退避间隔
     */
    private static final long HALF_OPEN_PROBE_SPACING_MILLIS = 2000L;

    /**
     * 熔断关闭后单次续投「已暂停」任务的上限，避免一次拉回过多任务
     */
    private static final int PAUSED_REQUEUE_LIMIT = 50;

    @Autowired
    private IBIamWebhookCircuitBreakerDao webhookCircuitBreakerDao;

    @Autowired
    private IBIamWebhookEndpointDao webhookEndpointDao;

    @Autowired
    private IBIamWebhookDeliveryAttemptDao webhookDeliveryAttemptDao;

    @Autowired
    private IBIamWebhookDeliveryTaskService webhookDeliveryTaskService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int probe(BIamWebhookCircuitBreakerOperateInputDto inputDto) {
        BIamWebhookCircuitBreakerEntity entity = getCircuitBreaker(inputDto.getWebhookEndpointId());
        if (BIamWebhookCircuitBreakerStateEnum.OPEN != entity.getCircuitState()) {
            throw new BIamBusinessException("biam.webhookCircuitBreaker.service.probe.stateNotAllowed",
                    "仅 OPEN 状态允许提前探测，当前状态：" + entity.getCircuitState().getMessage());
        }
        if (!Objects.equals(entity.getVersion(), inputDto.getExpectedVersion())) {
            throw new BIamBusinessException("biam.webhookCircuitBreaker.service.probe.versionConflict",
                    "熔断状态已发生变化，请刷新页面后重试");
        }

        BIamWebhookEndpointEntity endpoint = getEndpoint(inputDto.getWebhookEndpointId());
        if (StatusEnum.ENABLE != endpoint.getStatus()) {
            throw new BIamBusinessException("biam.webhookCircuitBreaker.service.probe.endpointDisabled",
                    "接收端已禁用，不能发起探测");
        }
        if (Boolean.TRUE.equals(endpoint.getPauseFlag())) {
            throw new BIamBusinessException("biam.webhookCircuitBreaker.service.probe.endpointPaused",
                    "接收端已暂停投递，请先恢复投递再发起探测");
        }

        BIamWebhookCircuitBreakerEntity updateEntity = new BIamWebhookCircuitBreakerEntity();
        updateEntity.setId(entity.getId());
        updateEntity.setVersion(entity.getVersion());
        updateEntity.setCircuitState(BIamWebhookCircuitBreakerStateEnum.HALF_OPEN);
        updateEntity.setConsecutiveSuccesses(0);
        updateEntity.setConsecutiveFailures(0);
        updateEntity.setHalfOpenCalls(0);
        // 半开窗口以 openedAt 为基准，人工探测同样要刷新
        updateEntity.setOpenedAt(System.currentTimeMillis());
        return checkUpdated(webhookCircuitBreakerDao.update(updateEntity),
                "biam.webhookCircuitBreaker.service.probe.versionConflict");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int open(BIamWebhookCircuitBreakerOperateInputDto inputDto) {
        BIamWebhookCircuitBreakerEntity entity = getCircuitBreaker(inputDto.getWebhookEndpointId());
        if (BIamWebhookCircuitBreakerStateEnum.HALF_OPEN != entity.getCircuitState()) {
            throw new BIamBusinessException("biam.webhookCircuitBreaker.service.open.stateNotAllowed",
                    "仅 HALF_OPEN 状态允许人工重新熔断，当前状态：" + entity.getCircuitState().getMessage());
        }
        if (!Objects.equals(entity.getVersion(), inputDto.getExpectedVersion())) {
            throw new BIamBusinessException("biam.webhookCircuitBreaker.service.open.versionConflict",
                    "熔断状态已发生变化，请刷新页面后重试");
        }

        BIamWebhookCircuitBreakerEntity updateEntity = new BIamWebhookCircuitBreakerEntity();
        updateEntity.setId(entity.getId());
        updateEntity.setVersion(entity.getVersion());
        updateEntity.setCircuitState(BIamWebhookCircuitBreakerStateEnum.OPEN);
        updateEntity.setOpenedAt(System.currentTimeMillis());
        updateEntity.setConsecutiveSuccesses(0);
        updateEntity.setHalfOpenCalls(0);
        updateEntity.setOpenCount(entity.getOpenCount() + 1);
        return checkUpdated(webhookCircuitBreakerDao.update(updateEntity),
                "biam.webhookCircuitBreaker.service.open.versionConflict");
    }

    @Override
    public BIamWebhookCircuitBreakerDetailOutputDto detail(IdRequest request) {
        BIamWebhookCircuitBreakerEntity entity = webhookCircuitBreakerDao.getByEndpointId(request.getId());
        if (null == entity) {
            // 未生成熔断记录的接收端按 CLOSED + 默认策略返回，避免详情页不可用
            BIamWebhookCircuitBreakerDetailOutputDto outputDto = new BIamWebhookCircuitBreakerDetailOutputDto();
            outputDto.setWebhookEndpointId(request.getId());
            outputDto.setCircuitState(BIamWebhookCircuitBreakerStateEnum.CLOSED);
            outputDto.setVersion(0L);
            outputDto.setOpenCount(0);
            outputDto.setConsecutiveFailures(0);
            outputDto.setPolicy(defaultPolicy());
            return outputDto;
        }

        BIamWebhookCircuitBreakerDetailOutputDto outputDto = new BIamWebhookCircuitBreakerDetailOutputDto();
        outputDto.setId(entity.getId());
        outputDto.setWebhookEndpointId(entity.getWebhookEndpointId());
        outputDto.setCircuitState(entity.getCircuitState());
        outputDto.setVersion(entity.getVersion());
        outputDto.setOpenedAt(entity.getOpenedAt());
        outputDto.setOpenCount(entity.getOpenCount());
        outputDto.setConsecutiveFailures(entity.getConsecutiveFailures());
        outputDto.setLastFailureTime(entity.getLastFailureTime());
        outputDto.setLastFailureReason(entity.getLastFailureReason());

        BIamWebhookCircuitBreakerDetailOutputDto.Policy policy = new BIamWebhookCircuitBreakerDetailOutputDto.Policy();
        policy.setFailureThreshold(entity.getFailureThreshold());
        policy.setFailureRateThreshold(entity.getFailureRateThreshold());
        policy.setMinimumRequestCount(entity.getMinimumRequestCount());
        policy.setFailureWindowSeconds(entity.getFailureWindowSeconds());
        policy.setOpenDurationSeconds(entity.getOpenDurationSeconds());
        policy.setHalfOpenMaxCalls(entity.getHalfOpenMaxCalls());
        policy.setHalfOpenSuccessThreshold(entity.getHalfOpenSuccessThreshold());
        policy.setHalfOpenFailureThreshold(entity.getHalfOpenFailureThreshold());
        outputDto.setPolicy(policy);
        return outputDto;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updatePolicy(BIamWebhookCircuitBreakerPolicyUpdateInputDto inputDto) {
        validatePolicy(inputDto);

        BIamWebhookCircuitBreakerEntity entity =
                webhookCircuitBreakerDao.getByEndpointId(inputDto.getWebhookEndpointId());
        if (null == entity) {
            // 熔断器记录懒创建：运营可先配置策略，首次投递失败时按该策略判定
            if (!Objects.equals(0L, inputDto.getExpectedVersion())) {
                throw new BIamBusinessException("biam.webhookCircuitBreaker.service.updatePolicy.versionConflict",
                        "熔断状态已发生变化，请刷新页面后重试");
            }
            BIamWebhookCircuitBreakerEntity newEntity = newCircuitBreaker(inputDto.getWebhookEndpointId());
            applyPolicy(newEntity, inputDto);
            try {
                webhookCircuitBreakerDao.insert(newEntity);
            } catch (DuplicateKeyException e) {
                throw new BIamBusinessException("biam.webhookCircuitBreaker.service.updatePolicy.versionConflict",
                        "熔断状态已发生变化，请刷新页面后重试");
            }
            return 1;
        }

        if (!Objects.equals(entity.getVersion(), inputDto.getExpectedVersion())) {
            throw new BIamBusinessException("biam.webhookCircuitBreaker.service.updatePolicy.versionConflict",
                    "熔断状态已发生变化，请刷新页面后重试");
        }

        BIamWebhookCircuitBreakerEntity updateEntity = new BIamWebhookCircuitBreakerEntity();
        updateEntity.setId(entity.getId());
        updateEntity.setVersion(entity.getVersion());
        applyPolicy(updateEntity, inputDto);
        return checkUpdated(webhookCircuitBreakerDao.update(updateEntity),
                "biam.webhookCircuitBreaker.service.updatePolicy.versionConflict");
    }

    private void validatePolicy(BIamWebhookCircuitBreakerPolicyUpdateInputDto inputDto) {
        if (inputDto.getHalfOpenSuccessThreshold() > inputDto.getHalfOpenMaxCalls()) {
            throw new BIamBusinessException("biam.webhookCircuitBreaker.service.updatePolicy.successThresholdTooLarge",
                    "半开成功阈值不能大于半开最大探测数");
        }
        if (inputDto.getHalfOpenFailureThreshold() > inputDto.getHalfOpenMaxCalls()) {
            throw new BIamBusinessException("biam.webhookCircuitBreaker.service.updatePolicy.failureThresholdTooLarge",
                    "半开失败阈值不能大于半开最大探测数");
        }
    }

    private void applyPolicy(BIamWebhookCircuitBreakerEntity entity,
                             BIamWebhookCircuitBreakerPolicyUpdateInputDto inputDto) {
        entity.setFailureThreshold(inputDto.getFailureThreshold());
        entity.setFailureRateThreshold(inputDto.getFailureRateThreshold());
        entity.setMinimumRequestCount(inputDto.getMinimumRequestCount());
        entity.setFailureWindowSeconds(inputDto.getFailureWindowSeconds());
        entity.setOpenDurationSeconds(inputDto.getOpenDurationSeconds());
        entity.setHalfOpenMaxCalls(inputDto.getHalfOpenMaxCalls());
        entity.setHalfOpenSuccessThreshold(inputDto.getHalfOpenSuccessThreshold());
        entity.setHalfOpenFailureThreshold(inputDto.getHalfOpenFailureThreshold());
    }

    @Override
    public BIamWebhookCircuitBreakerWindowOutputDto window(IdRequest request) {
        BIamWebhookCircuitBreakerEntity entity = webhookCircuitBreakerDao.getByEndpointId(request.getId());
        int windowSeconds = null == entity || null == entity.getFailureWindowSeconds()
                ? DEFAULT_FAILURE_WINDOW_SECONDS
                : entity.getFailureWindowSeconds();
        return buildWindow(request.getId(), windowSeconds);
    }

    @Override
    public BIamWebhookCircuitBreakerStateCountOutputDto stateCount() {
        List<Map<String, Object>> rows = webhookCircuitBreakerDao.countGroupByState();

        long openCount = 0L;
        long halfOpenCount = 0L;
        for (Map<String, Object> row : rows) {
            String state = String.valueOf(row.get("circuit_state"));
            long count = null == row.get("cnt") ? 0L : ((Number) row.get("cnt")).longValue();
            if (BIamWebhookCircuitBreakerStateEnum.OPEN.getCode().equals(state)) {
                openCount = count;
            } else if (BIamWebhookCircuitBreakerStateEnum.HALF_OPEN.getCode().equals(state)) {
                halfOpenCount = count;
            }
        }

        BIamWebhookCircuitBreakerStateCountOutputDto outputDto = new BIamWebhookCircuitBreakerStateCountOutputDto();
        outputDto.setOpenCount(openCount);
        outputDto.setHalfOpenCount(halfOpenCount);
        return outputDto;
    }

    @Override
    public BIamWebhookCircuitBreakerStateOutputDto state(IdRequest request) {
        long now = System.currentTimeMillis();
        BIamWebhookCircuitBreakerEntity entity = webhookCircuitBreakerDao.getByEndpointId(request.getId());

        BIamWebhookCircuitBreakerStateOutputDto outputDto = new BIamWebhookCircuitBreakerStateOutputDto();
        outputDto.setRetryAfterMillis(0L);
        if (null == entity) {
            outputDto.setCircuitState(BIamWebhookCircuitBreakerStateEnum.CLOSED);
            outputDto.setAllowDelivery(true);
            return outputDto;
        }

        BIamWebhookCircuitBreakerStateEnum state = null == entity.getCircuitState()
                ? BIamWebhookCircuitBreakerStateEnum.CLOSED
                : entity.getCircuitState();
        boolean allowDelivery = true;
        long retryAfterMillis = 0L;
        long openDurationMillis = openDurationSeconds(entity) * 1000L;
        if (BIamWebhookCircuitBreakerStateEnum.OPEN == state) {
            long cooledDownMillis = null == entity.getOpenedAt() ? openDurationMillis : now - entity.getOpenedAt();
            // 冷却结束：懒转半开，并发下只有抢占到版本号的请求可以进入半开
            if (cooledDownMillis >= openDurationMillis) {
                BIamWebhookCircuitBreakerEntity updateEntity = new BIamWebhookCircuitBreakerEntity();
                updateEntity.setId(entity.getId());
                updateEntity.setVersion(entity.getVersion());
                updateEntity.setCircuitState(BIamWebhookCircuitBreakerStateEnum.HALF_OPEN);
                updateEntity.setConsecutiveFailures(0);
                updateEntity.setConsecutiveSuccesses(0);
                updateEntity.setHalfOpenCalls(0);
                // 半开窗口以 openedAt 为基准，进入半开时刷新
                updateEntity.setOpenedAt(now);
                if (webhookCircuitBreakerDao.update(updateEntity) > 0) {
                    entity = webhookCircuitBreakerDao.getByEndpointId(request.getId());
                    state = BIamWebhookCircuitBreakerStateEnum.HALF_OPEN;
                } else {
                    allowDelivery = false;
                    retryAfterMillis = HALF_OPEN_PROBE_SPACING_MILLIS;
                }
            } else {
                allowDelivery = false;
                retryAfterMillis = openDurationMillis - cooledDownMillis;
            }
        }

        if (BIamWebhookCircuitBreakerStateEnum.HALF_OPEN == state && allowDelivery) {
            // 半开只放行 half_open_max_calls 个未回执探测，避免全部积压任务同时打回接收端
            allowDelivery = claimHalfOpenProbe(entity);
            if (!allowDelivery && halfOpenWindowExpired(entity, openDurationMillis, now)) {
                // 半开窗口已超时仍未收敛，说明探测回执丢失（上报失败），重置配额后再抢一次
                resetHalfOpenCalls(entity);
                allowDelivery = claimHalfOpenProbe(webhookCircuitBreakerDao.getByEndpointId(request.getId()));
            }
            if (!allowDelivery) {
                retryAfterMillis = HALF_OPEN_PROBE_SPACING_MILLIS;
            }
        }

        outputDto.setCircuitState(state);
        outputDto.setAllowDelivery(allowDelivery);
        outputDto.setRetryAfterMillis(retryAfterMillis);
        return outputDto;
    }

    /**
     * 半开窗口是否已超时：进入半开时刷新 openedAt，超过一个 openDuration 仍未收敛视为探测回执丢失
     */
    private boolean halfOpenWindowExpired(BIamWebhookCircuitBreakerEntity entity,
                                          long openDurationMillis,
                                          long now) {
        long halfOpenStartTime = null == entity.getOpenedAt() ? 0L : entity.getOpenedAt();
        return now - halfOpenStartTime >= openDurationMillis;
    }

    /**
     * 重置半开探测配额，用于探测回执丢失导致的半开卡死
     */
    private void resetHalfOpenCalls(BIamWebhookCircuitBreakerEntity entity) {
        BIamWebhookCircuitBreakerEntity updateEntity = new BIamWebhookCircuitBreakerEntity();
        updateEntity.setId(entity.getId());
        updateEntity.setVersion(entity.getVersion());
        updateEntity.setHalfOpenCalls(0);
        if (webhookCircuitBreakerDao.update(updateEntity) > 0) {
            log.warn("Webhook半开探测超时未回执，重置探测配额，webhookEndpointId={}", entity.getWebhookEndpointId());
        }
    }

    /**
     * 抢占半开探测配额；版本冲突时重读一次，若已恢复 CLOSED 则同样放行
     */
    private boolean claimHalfOpenProbe(BIamWebhookCircuitBreakerEntity entity) {
        if (null == entity) {
            return true;
        }
        int maxCalls = halfOpenMaxCalls(entity);
        if (webhookCircuitBreakerDao.claimHalfOpenProbe(entity.getId(), entity.getVersion(), maxCalls) > 0) {
            return true;
        }
        BIamWebhookCircuitBreakerEntity latest = webhookCircuitBreakerDao.getByEndpointId(entity.getWebhookEndpointId());
        if (null == latest) {
            return true;
        }
        return BIamWebhookCircuitBreakerStateEnum.CLOSED == latest.getCircuitState();
    }

    @Override
    public int recordResult(BIamWebhookCircuitBreakerResultInputDto inputDto) {
        String webhookEndpointId = inputDto.getWebhookEndpointId();
        if (null == webhookEndpointDao.getById(webhookEndpointId)) {
            // 接收端已删除，熔断器无需求（外键也不允许写入）
            return 0;
        }

        long now = System.currentTimeMillis();
        // 并发投递同一接收端时版本号会冲突，重读后重算，避免失败计数被整批丢弃导致熔断不触发
        for (int attempt = 0; attempt < MAX_UPDATE_ATTEMPTS; attempt++) {
            BIamWebhookCircuitBreakerEntity entity = webhookCircuitBreakerDao.getByEndpointId(webhookEndpointId);
            if (null == entity) {
                try {
                    webhookCircuitBreakerDao.insert(newCircuitBreaker(webhookEndpointId));
                } catch (DuplicateKeyException e) {
                    log.debug("Webhook熔断器记录已被并发创建，重试计算，webhookEndpointId={}", webhookEndpointId);
                }
                continue;
            }

            BIamWebhookCircuitBreakerEntity updateEntity = buildResultUpdate(entity, inputDto, now);
            if (webhookCircuitBreakerDao.update(updateEntity) <= 0) {
                continue;
            }
            if (BIamWebhookCircuitBreakerStateEnum.CLOSED == updateEntity.getCircuitState()) {
                // 熔断恢复：把因熔断中断的任务续投
                requeuePausedTasks(webhookEndpointId);
            }
            return 1;
        }

        log.warn("Webhook熔断状态并发冲突过多，本次结果未计入，webhookEndpointId={} success={}",
                webhookEndpointId, inputDto.getSuccess());
        return 0;
    }

    /**
     * 根据当前记录计算一次投递结果对应的状态变更
     */
    private BIamWebhookCircuitBreakerEntity buildResultUpdate(BIamWebhookCircuitBreakerEntity entity,
                                                              BIamWebhookCircuitBreakerResultInputDto inputDto,
                                                              long now) {
        BIamWebhookCircuitBreakerStateEnum currentState = null == entity.getCircuitState()
                ? BIamWebhookCircuitBreakerStateEnum.CLOSED
                : entity.getCircuitState();
        int consecutiveFailures = null == entity.getConsecutiveFailures() ? 0 : entity.getConsecutiveFailures();
        int consecutiveSuccesses = null == entity.getConsecutiveSuccesses() ? 0 : entity.getConsecutiveSuccesses();

        BIamWebhookCircuitBreakerEntity updateEntity = new BIamWebhookCircuitBreakerEntity();
        updateEntity.setId(entity.getId());
        updateEntity.setVersion(entity.getVersion());
        // 半开探测已回执，归还一个放行配额
        updateEntity.setHalfOpenCalls(releaseHalfOpenCalls(entity));

        if (Boolean.TRUE.equals(inputDto.getSuccess())) {
            updateEntity.setConsecutiveFailures(0);
            updateEntity.setConsecutiveSuccesses(consecutiveSuccesses + 1);
            updateEntity.setLastSuccessTime(now);
            if (BIamWebhookCircuitBreakerStateEnum.HALF_OPEN == currentState
                    && updateEntity.getConsecutiveSuccesses() >= halfOpenSuccessThreshold(entity)) {
                updateEntity.setCircuitState(BIamWebhookCircuitBreakerStateEnum.CLOSED);
                updateEntity.setHalfOpenCalls(0);
            }
            return updateEntity;
        }

        int failures = consecutiveFailures + 1;
        updateEntity.setConsecutiveFailures(failures);
        updateEntity.setConsecutiveSuccesses(0);
        updateEntity.setLastFailureTime(now);
        updateEntity.setLastFailureReason(StrUtil.maxLength(inputDto.getReason(), 500));

        boolean shouldOpen;
        if (BIamWebhookCircuitBreakerStateEnum.HALF_OPEN == currentState) {
            // 半开探测失败达到阈值才重新熔断，避免单次抖动
            shouldOpen = failures >= halfOpenFailureThreshold(entity);
        } else if (BIamWebhookCircuitBreakerStateEnum.OPEN == currentState) {
            shouldOpen = false;
        } else {
            shouldOpen = failures >= failureThreshold(entity) || isFailureRateBreached(entity, true);
        }
        if (shouldOpen) {
            updateEntity.setCircuitState(BIamWebhookCircuitBreakerStateEnum.OPEN);
            updateEntity.setOpenedAt(now);
            updateEntity.setOpenCount((null == entity.getOpenCount() ? 0 : entity.getOpenCount()) + 1);
            updateEntity.setHalfOpenCalls(0);
        }
        return updateEntity;
    }

    /**
     * 半开放行数减一，用于探测回执后归还配额
     */
    private int releaseHalfOpenCalls(BIamWebhookCircuitBreakerEntity entity) {
        int halfOpenCalls = null == entity.getHalfOpenCalls() ? 0 : entity.getHalfOpenCalls();
        return Math.max(0, halfOpenCalls - 1);
    }

    /**
     * 熔断恢复后把该接收端「已暂停」的任务续投（尽力而为，失败不影响熔断状态推进）
     */
    private void requeuePausedTasks(String webhookEndpointId) {
        try {
            int requeued = webhookDeliveryTaskService.requeuePaused(webhookEndpointId, PAUSED_REQUEUE_LIMIT);
            if (requeued > 0) {
                log.info("Webhook熔断恢复，续投已暂停任务，webhookEndpointId={} 数量={}", webhookEndpointId, requeued);
            }
        } catch (Exception e) {
            log.error("Webhook熔断恢复续投任务失败，webhookEndpointId={}", webhookEndpointId, e);
        }
    }

    /**
     * 失败率熔断：窗口内请求数达到最小样本量且失败率超过阈值
     * <p>
     * 本次失败在调用方上报后才落执行记录表，因此统计时把当前这次失败计入窗口，避免永远少算一次。
     */
    private boolean isFailureRateBreached(BIamWebhookCircuitBreakerEntity entity,
                                          boolean includeCurrentFailure) {
        int windowSeconds = null == entity.getFailureWindowSeconds()
                ? DEFAULT_FAILURE_WINDOW_SECONDS
                : entity.getFailureWindowSeconds();
        int minimumRequestCount = null == entity.getMinimumRequestCount()
                ? DEFAULT_MINIMUM_REQUEST_COUNT
                : entity.getMinimumRequestCount();
        BigDecimal failureRateThreshold = null == entity.getFailureRateThreshold()
                ? DEFAULT_FAILURE_RATE_THRESHOLD
                : entity.getFailureRateThreshold();

        BIamWebhookCircuitBreakerWindowOutputDto window =
                buildWindow(entity.getWebhookEndpointId(), windowSeconds);
        long requestCount = window.getRequestCount() + (includeCurrentFailure ? 1 : 0);
        long failureCount = window.getFailureCount() + (includeCurrentFailure ? 1 : 0);
        return requestCount >= minimumRequestCount
                && calculateFailureRate(failureCount, requestCount).compareTo(failureRateThreshold) >= 0;
    }

    private BIamWebhookCircuitBreakerEntity newCircuitBreaker(String webhookEndpointId) {
        BIamWebhookCircuitBreakerEntity entity = new BIamWebhookCircuitBreakerEntity();
        entity.setWebhookEndpointId(webhookEndpointId);
        entity.setCircuitState(BIamWebhookCircuitBreakerStateEnum.CLOSED);
        entity.setOpenCount(0);
        entity.setConsecutiveFailures(0);
        entity.setConsecutiveSuccesses(0);
        entity.setHalfOpenCalls(0);
        entity.setFailureThreshold(DEFAULT_FAILURE_THRESHOLD);
        entity.setFailureRateThreshold(DEFAULT_FAILURE_RATE_THRESHOLD);
        entity.setMinimumRequestCount(DEFAULT_MINIMUM_REQUEST_COUNT);
        entity.setFailureWindowSeconds(DEFAULT_FAILURE_WINDOW_SECONDS);
        entity.setOpenDurationSeconds(DEFAULT_OPEN_DURATION_SECONDS);
        entity.setHalfOpenMaxCalls(DEFAULT_HALF_OPEN_MAX_CALLS);
        entity.setHalfOpenSuccessThreshold(DEFAULT_HALF_OPEN_SUCCESS_THRESHOLD);
        entity.setHalfOpenFailureThreshold(DEFAULT_HALF_OPEN_FAILURE_THRESHOLD);
        entity.setVersion(0L);
        return entity;
    }

    private int failureThreshold(BIamWebhookCircuitBreakerEntity entity) {
        return null == entity.getFailureThreshold() ? DEFAULT_FAILURE_THRESHOLD : entity.getFailureThreshold();
    }

    private long openDurationSeconds(BIamWebhookCircuitBreakerEntity entity) {
        return null == entity.getOpenDurationSeconds() ? DEFAULT_OPEN_DURATION_SECONDS : entity.getOpenDurationSeconds();
    }

    private int halfOpenSuccessThreshold(BIamWebhookCircuitBreakerEntity entity) {
        return null == entity.getHalfOpenSuccessThreshold()
                ? DEFAULT_HALF_OPEN_SUCCESS_THRESHOLD
                : entity.getHalfOpenSuccessThreshold();
    }

    private int halfOpenFailureThreshold(BIamWebhookCircuitBreakerEntity entity) {
        return null == entity.getHalfOpenFailureThreshold()
                ? DEFAULT_HALF_OPEN_FAILURE_THRESHOLD
                : entity.getHalfOpenFailureThreshold();
    }

    private int halfOpenMaxCalls(BIamWebhookCircuitBreakerEntity entity) {
        return null == entity.getHalfOpenMaxCalls()
                ? DEFAULT_HALF_OPEN_MAX_CALLS
                : entity.getHalfOpenMaxCalls();
    }

    private BIamWebhookCircuitBreakerWindowOutputDto buildWindow(String webhookEndpointId, int windowSeconds) {
        long windowEndTime = System.currentTimeMillis();
        long windowStartTime = windowEndTime - windowSeconds * 1000L;

        long requestCount = webhookDeliveryAttemptDao.countFinishedByEndpointId(
                webhookEndpointId, windowStartTime, windowEndTime);
        long successCount = webhookDeliveryAttemptDao.countByEndpointIdAndResult(
                webhookEndpointId, windowStartTime, windowEndTime, BIamWebhookDeliveryAttemptResultEnum.SUCCESS);
        long timeoutCount = webhookDeliveryAttemptDao.countByEndpointIdAndResult(
                webhookEndpointId, windowStartTime, windowEndTime, BIamWebhookDeliveryAttemptResultEnum.TIMEOUT);
        // 已结束的请求只包含 SUCCESS、FAILED、TIMEOUT，因此失败数可由总量减去成功数得到
        long failureCount = requestCount - successCount;

        BIamWebhookCircuitBreakerWindowOutputDto window = new BIamWebhookCircuitBreakerWindowOutputDto();
        window.setWindowSeconds(windowSeconds);
        window.setWindowStartTime(windowStartTime);
        window.setWindowEndTime(windowEndTime);
        window.setRequestCount(requestCount);
        window.setSuccessCount(successCount);
        window.setFailureCount(failureCount);
        window.setTimeoutCount(timeoutCount);
        window.setFailureRate(calculateFailureRate(failureCount, requestCount));
        return window;
    }

    private BigDecimal calculateFailureRate(long failureCount, long requestCount) {
        if (requestCount <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return BigDecimal.valueOf(failureCount)
                .multiply(HUNDRED)
                .divide(BigDecimal.valueOf(requestCount), 2, RoundingMode.HALF_UP);
    }

    private BIamWebhookCircuitBreakerDetailOutputDto.Policy defaultPolicy() {
        BIamWebhookCircuitBreakerDetailOutputDto.Policy policy = new BIamWebhookCircuitBreakerDetailOutputDto.Policy();
        policy.setFailureThreshold(DEFAULT_FAILURE_THRESHOLD);
        policy.setFailureRateThreshold(DEFAULT_FAILURE_RATE_THRESHOLD);
        policy.setMinimumRequestCount(DEFAULT_MINIMUM_REQUEST_COUNT);
        policy.setFailureWindowSeconds(DEFAULT_FAILURE_WINDOW_SECONDS);
        policy.setOpenDurationSeconds(DEFAULT_OPEN_DURATION_SECONDS);
        policy.setHalfOpenMaxCalls(DEFAULT_HALF_OPEN_MAX_CALLS);
        policy.setHalfOpenSuccessThreshold(DEFAULT_HALF_OPEN_SUCCESS_THRESHOLD);
        policy.setHalfOpenFailureThreshold(DEFAULT_HALF_OPEN_FAILURE_THRESHOLD);
        return policy;
    }

    private int checkUpdated(int updated, String code) {
        if (updated != 1) {
            throw new BIamBusinessException(code, "熔断状态已发生变化，请刷新页面后重试");
        }
        return updated;
    }

    private BIamWebhookCircuitBreakerEntity getCircuitBreaker(String webhookEndpointId) {
        BIamWebhookCircuitBreakerEntity entity = webhookCircuitBreakerDao.getByEndpointId(webhookEndpointId);
        if (null == entity) {
            throw new BIamBusinessException("biam.webhookCircuitBreaker.service.circuitBreakerNotExists",
                    "熔断器记录不存在");
        }
        return entity;
    }

    private BIamWebhookEndpointEntity getEndpoint(String webhookEndpointId) {
        BIamWebhookEndpointEntity endpoint = webhookEndpointDao.getById(webhookEndpointId);
        if (null == endpoint) {
            throw new BIamBusinessException("biam.webhookCircuitBreaker.service.endpointNotExists",
                    "接收端不存在");
        }
        return endpoint;
    }

}