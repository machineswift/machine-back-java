package com.machine.app.mq.consumer;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.machine.client.iam.biam.webhook.IBIamWebhookCircuitBreakerClient;
import com.machine.client.iam.biam.webhook.IBIamWebhookDeliveryAttemptClient;
import com.machine.client.iam.biam.webhook.IBIamWebhookDeliveryTaskClient;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookCircuitBreakerResultInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookDeliveryAttemptRecordInputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookCircuitBreakerStateOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookDeliveryTaskStatusOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookEndpointCacheOutputDto;
import com.machine.sdk.base.context.AppContextHolder;
import com.machine.sdk.base.envm.StatusEnum;
import com.machine.sdk.base.envm.biam.webhook.BIamWebhookDeliveryAttemptResultEnum;
import com.machine.sdk.base.envm.biam.webhook.BIamWebhookDeliveryAttemptTypeEnum;
import com.machine.sdk.base.envm.biam.webhook.BIamWebhookDeliveryTaskStatusEnum;
import com.machine.sdk.base.model.dto.data.WebhookInfoDto;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.self.client.WebhookClient;
import com.machine.sdk.self.constant.WebhookRetryPolicyUtil;
import com.machine.sdk.self.domain.WebhookDeliveryMessage;
import com.machine.sdk.self.domain.WebhookEventRequestBody;
import com.machine.sdk.self.domain.WebhookResponseBody;
import com.machine.sdk.self.exception.SelfSdkException;
import com.machine.starter.mq.constant.MqWebhookConstant;
import com.machine.starter.mq.producer.CustomerRocketMqPublisher;
import com.machine.starter.redis.cache.biam.RedisBIamWebhookEndpointCache;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import okhttp3.OkHttpClient;
import org.apache.rocketmq.client.annotation.RocketMQMessageListener;
import org.apache.rocketmq.client.apis.consumer.ConsumeResult;
import org.apache.rocketmq.client.apis.message.MessageView;
import org.apache.rocketmq.client.core.RocketMQListener;
import org.apache.skywalking.apm.toolkit.trace.ConsumerWrapper;
import org.apache.skywalking.apm.toolkit.trace.TraceContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.InterruptedIOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

import static com.machine.sdk.base.constant.ContextConstant.USER_ID_KEY;

/**
 * Webhook 投递
 */
@Slf4j
@Component
@RocketMQMessageListener(
        topic = MqWebhookConstant.WEBHOOK_DELIVERY_TOPIC,
        consumerGroup = MqWebhookConstant.WEBHOOK_DELIVERY_GROUP)
public class WebhookDeliveryConsumer implements RocketMQListener {

    private static final int RESPONSE_BODY_MAX_LENGTH = 2000;

    /**
     * 接收端成功处理的响应编码，与 AppResult.success 保持一致
     */
    private static final String SUCCESS_CODE = "SUCCESS";

    @Autowired
    private RedisBIamWebhookEndpointCache webhookEndpointCache;

    @Autowired
    private IBIamWebhookDeliveryAttemptClient webhookDeliveryAttemptClient;

    @Autowired
    private IBIamWebhookDeliveryTaskClient webhookDeliveryTaskClient;

    @Autowired
    private IBIamWebhookCircuitBreakerClient webhookCircuitBreakerClient;

    @Autowired
    private CustomerRocketMqPublisher customerRocketMqPublisher;

    @Resource(name = "selfWebhookSdkHttpClient")
    private OkHttpClient okHttpClient;

    @Override
    public ConsumeResult consume(MessageView messageView) {
        ConsumeResult[] consumeResult = {ConsumeResult.SUCCESS};
        ConsumerWrapper.<MessageView>of(view -> consumeResult[0] = deliver(view)).accept(messageView);
        return consumeResult[0];
    }

    private ConsumeResult deliver(MessageView messageView) {
        try {
            handleMessage(messageView);
            return ConsumeResult.SUCCESS;
        } catch (Exception e) {
            log.error("Webhook投递处理异常，等待MQ重投，messageId={}", messageView.getMessageId().toString(), e);
            return ConsumeResult.FAILURE;
        }
    }

    private void handleMessage(MessageView messageView) {
        AppContextHolder.getContext().setUserId(messageView.getProperties().get(USER_ID_KEY));

        WebhookDeliveryMessage<?> deliveryMessage =
                JSONUtil.toBean(getBody(messageView), WebhookDeliveryMessage.class);
        log.info("WebhookDeliveryConsumer-接到投递消息={}", JSONUtil.toJsonStr(deliveryMessage));
        if (null == deliveryMessage.getAttemptNo()) {
            deliveryMessage.setAttemptNo(1);
        }
        if (null == deliveryMessage.getAttemptType()) {
            deliveryMessage.setAttemptType(deliveryMessage.getAttemptNo() > 1
                    ? BIamWebhookDeliveryAttemptTypeEnum.RETRY
                    : BIamWebhookDeliveryAttemptTypeEnum.NORMAL);
        }

        // 任务已被人工取消、成功、已暂停或过期时不再投递
        BIamWebhookDeliveryTaskStatusOutputDto taskStatus =
                taskStatus(deliveryMessage.getDeliveryTaskId());
        if (null != taskStatus) {
            if (BIamWebhookDeliveryTaskStatusEnum.PENDING != taskStatus.getStatus()) {
                log.info("WebhookDeliveryConsumer-任务非待投递状态跳过，deliveryTaskId={} status={}",
                        deliveryMessage.getDeliveryTaskId(), taskStatus.getStatus());
                return;
            }
            // 立即重试/补偿修复会用更大的序号重发，序号不大于已执行次数的消息属于过期或重复消息
            int executedAttemptNo = null == taskStatus.getAttemptCount() ? 0 : taskStatus.getAttemptCount();
            if (deliveryMessage.getAttemptNo() <= executedAttemptNo) {
                log.info("WebhookDeliveryConsumer-过期投递消息跳过，deliveryTaskId={} attemptNo={} attemptCount={}",
                        deliveryMessage.getDeliveryTaskId(), deliveryMessage.getAttemptNo(), executedAttemptNo);
                return;
            }
        }

        BIamWebhookEndpointCacheOutputDto endpoint =
                webhookEndpointCache.getByEndpointId(deliveryMessage.getWebhookEndpointId());
        long requestTime = System.currentTimeMillis();
        if (!isDeliverable(endpoint)) {
            log.info("WebhookDeliveryConsumer-接收端不可投递跳过，deliveryTaskId={} webhookEndpointId={}",
                    deliveryMessage.getDeliveryTaskId(), deliveryMessage.getWebhookEndpointId());
            record(messageView, deliveryMessage, requestTime,
                    BIamWebhookDeliveryAttemptResultEnum.SKIPPED, false, null, null, null, "接收端不可投递");
            return;
        }
        if (StrUtil.isBlank(endpoint.getEndpointSecret())) {
            log.warn("WebhookDeliveryConsumer-接收端未配置签名密钥跳过，deliveryTaskId={} webhookEndpointId={}",
                    deliveryMessage.getDeliveryTaskId(), deliveryMessage.getWebhookEndpointId());
            record(messageView, deliveryMessage, requestTime,
                    BIamWebhookDeliveryAttemptResultEnum.SKIPPED, false, null, null, null, "接收端未配置签名密钥");
            return;
        }

        BIamWebhookCircuitBreakerStateOutputDto circuitState =
                circuitState(deliveryMessage.getWebhookEndpointId());
        if (null != circuitState && Boolean.FALSE.equals(circuitState.getAllowDelivery())) {
            log.warn("WebhookDeliveryConsumer-接收端已熔断，延后重试，deliveryTaskId={} webhookEndpointId={}",
                    deliveryMessage.getDeliveryTaskId(), deliveryMessage.getWebhookEndpointId());
            deferByCircuitOpen(messageView, deliveryMessage, endpoint, requestTime,
                    circuitState.getRetryAfterMillis());
            return;
        }

        WebhookInfoDto webhookInfo = new WebhookInfoDto();
        webhookInfo.setCallBackUrl(endpoint.getEndpointUrl());
        webhookInfo.setSecret(endpoint.getEndpointSecret());

        WebhookEventRequestBody<Object> requestBody = new WebhookEventRequestBody<>(
                deliveryMessage.getEventType(),
                deliveryMessage.getEventKey(),
                deliveryMessage.getData());
        requestBody.setClientId(endpoint.getClientId());
        requestBody.setEventTime(deliveryMessage.getEventTime());

        try {
            WebhookResponseBody responseBody = WebhookClient.callBack(okHttpClient, webhookInfo, requestBody);
            long responseTime = System.currentTimeMillis();
            String responseContent = toResponseContent(responseBody);
            if (isSuccessResponse(responseBody)) {
                int responseStatus = null == responseBody.getStatus() ? 200 : responseBody.getStatus();
                record(messageView, deliveryMessage, requestTime,
                        BIamWebhookDeliveryAttemptResultEnum.SUCCESS, false, responseTime, null,
                        responseStatus, responseContent);
                recordCircuitResult(deliveryMessage.getWebhookEndpointId(), true, null);
            } else {
                // 接收端返回失败码：属于投递失败，需要重试
                log.error("Webhook投递接收端返回失败，deliveryTaskId={} webhookEndpointId={} response={}",
                        deliveryMessage.getDeliveryTaskId(), deliveryMessage.getWebhookEndpointId(), responseContent);
                recordCircuitResult(deliveryMessage.getWebhookEndpointId(), false, responseContent);
                retryOrFail(messageView, deliveryMessage, endpoint, requestTime, responseTime,
                        BIamWebhookDeliveryAttemptResultEnum.FAILED, responseBody.getStatus(), responseContent);
            }
        } catch (Exception e) {
            Integer httpStatus = extractHttpStatus(e);
            boolean retryable = isRetryableHttpStatus(httpStatus);
            log.error("Webhook投递失败，deliveryTaskId={} webhookEndpointId={} attemptNo={} httpStatus={} retryable={}",
                    deliveryMessage.getDeliveryTaskId(), deliveryMessage.getWebhookEndpointId(),
                    deliveryMessage.getAttemptNo(), httpStatus, retryable, e);
            if (isEndpointFault(httpStatus)) {
                recordCircuitResult(deliveryMessage.getWebhookEndpointId(), false, e.getMessage());
            }
            if (!retryable) {
                // 4xx 属于请求或配置问题，重试无意义，直接终态失败并保留状态码
                record(messageView, deliveryMessage, requestTime,
                        BIamWebhookDeliveryAttemptResultEnum.FAILED, false, System.currentTimeMillis(),
                        null, httpStatus, e.getMessage());
                return;
            }
            retryOrFail(messageView, deliveryMessage, endpoint, requestTime, System.currentTimeMillis(),
                    isTimeout(e) ? BIamWebhookDeliveryAttemptResultEnum.TIMEOUT : BIamWebhookDeliveryAttemptResultEnum.FAILED,
                    httpStatus, e.getMessage());
        }
    }

    /**
     * 接收端熔断中：本次不发起 HTTP 请求。
     * 退避时间取「重试档位」与「熔断冷却剩余时间」的较大值，避免档位在冷却期内被白白消耗；
     * 档位用尽时置为「已暂停」，接收端熔断恢复后由续投逻辑拉起。
     */
    private void deferByCircuitOpen(MessageView messageView,
                                    WebhookDeliveryMessage<?> deliveryMessage,
                                    BIamWebhookEndpointCacheOutputDto endpoint,
                                    long requestTime,
                                    Long circuitRetryAfterMillis) {
        Long retryIntervalSeconds = WebhookRetryPolicyUtil.retryIntervalSeconds(
                endpoint.getRetryPolicy(), deliveryMessage.getAttemptNo());
        if (null == retryIntervalSeconds) {
            log.warn("WebhookDeliveryConsumer-接收端熔断中且重试档位已用尽，任务转已暂停，deliveryTaskId={}",
                    deliveryMessage.getDeliveryTaskId());
            record(messageView, deliveryMessage, requestTime,
                    BIamWebhookDeliveryAttemptResultEnum.SKIPPED, false, null, null, null,
                    "接收端熔断中且重试档位已用尽");
            return;
        }

        long delaySeconds = Math.max(retryIntervalSeconds, toCeilSeconds(circuitRetryAfterMillis));
        long nextRetryTime = System.currentTimeMillis() + delaySeconds * 1000;
        scheduleRetry(deliveryMessage, delaySeconds);

        record(messageView, deliveryMessage, requestTime,
                BIamWebhookDeliveryAttemptResultEnum.SKIPPED, true, null, nextRetryTime, null,
                "接收端熔断中，本次未发起请求");
    }

    /**
     * 失败后按接收端重试策略退避：先投递延迟消息再落执行记录，保证重试链路不中断
     */
    private void retryOrFail(MessageView messageView,
                             WebhookDeliveryMessage<?> deliveryMessage,
                             BIamWebhookEndpointCacheOutputDto endpoint,
                             long requestTime,
                             long responseTime,
                             BIamWebhookDeliveryAttemptResultEnum result,
                             Integer responseStatus,
                             String responseContent) {
        Long retryIntervalSeconds = WebhookRetryPolicyUtil.retryIntervalSeconds(
                endpoint.getRetryPolicy(), deliveryMessage.getAttemptNo());

        Long nextRetryTime = null;
        if (null != retryIntervalSeconds) {
            nextRetryTime = System.currentTimeMillis() + retryIntervalSeconds * 1000;
            scheduleRetry(deliveryMessage, retryIntervalSeconds);
        }

        record(messageView, deliveryMessage, requestTime, result,
                null != retryIntervalSeconds, responseTime, nextRetryTime, responseStatus, responseContent);
    }

    /**
     * 发送下一次投递的延迟消息，当前消息保持不变（本次执行仍按原类型记录）
     */
    private <T> void scheduleRetry(WebhookDeliveryMessage<T> deliveryMessage,
                                   long delaySeconds) {
        WebhookDeliveryMessage<T> retryMessage = new WebhookDeliveryMessage<>(
                deliveryMessage.getDeliveryTaskId(),
                deliveryMessage.getWebhookEndpointId(),
                deliveryMessage.getEventKey(),
                deliveryMessage.getEventType(),
                deliveryMessage.getEventTime(),
                deliveryMessage.getAttemptNo() + 1,
                deliveryMessage.getData());
        retryMessage.setAttemptType(BIamWebhookDeliveryAttemptTypeEnum.RETRY);
        customerRocketMqPublisher.sendDelay(MqWebhookConstant.WEBHOOK_DELIVERY_TOPIC, retryMessage, delaySeconds);
    }

    private void record(MessageView messageView,
                        WebhookDeliveryMessage<?> deliveryMessage,
                        long requestTime,
                        BIamWebhookDeliveryAttemptResultEnum result,
                        boolean hasNextRetry,
                        Long responseTime,
                        Long nextRetryTime,
                        Integer responseStatus,
                        String responseContent) {
        BIamWebhookDeliveryAttemptRecordInputDto inputDto = new BIamWebhookDeliveryAttemptRecordInputDto();
        inputDto.setDeliveryTaskId(deliveryMessage.getDeliveryTaskId());
        inputDto.setWebhookEndpointId(deliveryMessage.getWebhookEndpointId());
        inputDto.setAttemptNo(deliveryMessage.getAttemptNo());
        inputDto.setAttemptType(deliveryMessage.getAttemptType());
        inputDto.setResult(result);
        inputDto.setHasNextRetry(hasNextRetry);
        inputDto.setNextRetryTime(nextRetryTime);
        inputDto.setRequestTime(requestTime);
        inputDto.setRequestId(messageView.getMessageId().toString());
        inputDto.setTraceId(TraceContext.traceId());
        inputDto.setResponseTime(responseTime);
        inputDto.setDurationMs(null == responseTime ? null : responseTime - requestTime);
        inputDto.setResponseStatus(responseStatus);
        inputDto.setResponseBody(truncate(responseContent));
        inputDto.setErrorMessage(BIamWebhookDeliveryAttemptResultEnum.SUCCESS == result ? null : responseContent);
        try {
            webhookDeliveryAttemptClient.record(inputDto);
        } catch (Exception e) {
            // 记录失败不影响重试链路，下一档重试会继续推进任务状态
            log.error("Webhook投递执行记录写入失败，deliveryTaskId={} attemptNo={} result={}",
                    inputDto.getDeliveryTaskId(), inputDto.getAttemptNo(), inputDto.getResult(), e);
        }
    }

    private void recordCircuitResult(String webhookEndpointId,
                                     boolean success,
                                     String reason) {
        BIamWebhookCircuitBreakerResultInputDto inputDto = new BIamWebhookCircuitBreakerResultInputDto();
        inputDto.setWebhookEndpointId(webhookEndpointId);
        inputDto.setSuccess(success);
        inputDto.setReason(truncate(reason));
        try {
            webhookCircuitBreakerClient.recordResult(inputDto);
        } catch (Exception e) {
            // 熔断状态推进失败不影响投递
            log.error("Webhook熔断结果上报失败，webhookEndpointId={} success={}", webhookEndpointId, success, e);
        }
    }

    /**
     * 投递任务状态查询：查询失败时返回 null 并按可投递处理，避免因依赖异常阻塞投递
     */
    private BIamWebhookDeliveryTaskStatusOutputDto taskStatus(String deliveryTaskId) {
        try {
            return webhookDeliveryTaskClient.status(new IdRequest(deliveryTaskId));
        } catch (Exception e) {
            log.warn("Webhook投递任务状态查询失败，按可投递处理，deliveryTaskId={}", deliveryTaskId, e);
            return null;
        }
    }

    /**
     * 熔断状态查询：查询失败按可投递处理，避免依赖异常阻塞投递
     */
    private BIamWebhookCircuitBreakerStateOutputDto circuitState(String webhookEndpointId) {
        try {
            return webhookCircuitBreakerClient.state(new IdRequest(webhookEndpointId));
        } catch (Exception e) {
            log.warn("Webhook熔断状态查询失败，按可投递处理，webhookEndpointId={}", webhookEndpointId, e);
            return null;
        }
    }

    private long toCeilSeconds(Long millis) {
        if (null == millis || millis <= 0) {
            return 0L;
        }
        return (millis + 999L) / 1000L;
    }

    private Integer extractHttpStatus(Throwable throwable) {
        Throwable current = throwable;
        while (null != current) {
            if (current instanceof SelfSdkException sdkException && null != sdkException.getHttpStatus()) {
                return sdkException.getHttpStatus();
            }
            current = current.getCause();
        }
        return null;
    }

    /**
     * 可重试判定：超时/IO/5xx/408/429 可重试，其余 4xx 属于请求或配置问题，重试无意义
     */
    private boolean isRetryableHttpStatus(Integer httpStatus) {
        if (null == httpStatus) {
            return true;
        }
        if (408 == httpStatus || 429 == httpStatus) {
            return true;
        }
        return httpStatus >= 500;
    }

    /**
     * 是否计为接收端故障（参与熔断判定）：IO/超时/5xx，以及鉴权或路径类 4xx；
     * 400/409/422 这类与单条载荷相关的错误不应拖垮整个接收端
     */
    private boolean isEndpointFault(Integer httpStatus) {
        if (null == httpStatus || httpStatus >= 500) {
            return true;
        }
        return 401 == httpStatus || 403 == httpStatus || 404 == httpStatus;
    }

    private boolean isDeliverable(BIamWebhookEndpointCacheOutputDto endpoint) {
        return null != endpoint
                && StatusEnum.ENABLE == endpoint.getStatus()
                && !Boolean.TRUE.equals(endpoint.getPauseFlag());
    }

    private boolean isTimeout(Exception e) {
        Throwable current = e;
        while (null != current) {
            if (current instanceof InterruptedIOException) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }

    /**
     * 接收端返回成功：响应包裹 code=SUCCESS 或 status=200
     */
    private boolean isSuccessResponse(WebhookResponseBody responseBody) {
        if (null == responseBody) {
            return false;
        }
        if (SUCCESS_CODE.equalsIgnoreCase(responseBody.getCode())) {
            return true;
        }
        return null != responseBody.getStatus() && 200 == responseBody.getStatus();
    }

    private String toResponseContent(WebhookResponseBody responseBody) {
        return null == responseBody ? null : JSONUtil.toJsonStr(responseBody);
    }

    private String truncate(String content) {
        if (null == content || content.length() <= RESPONSE_BODY_MAX_LENGTH) {
            return content;
        }
        return content.substring(0, RESPONSE_BODY_MAX_LENGTH);
    }

    private String getBody(MessageView messageView) {
        ByteBuffer body = messageView.getBody();
        byte[] bytes = new byte[body.remaining()];
        body.get(bytes);
        return new String(bytes, StandardCharsets.UTF_8);
    }

}
