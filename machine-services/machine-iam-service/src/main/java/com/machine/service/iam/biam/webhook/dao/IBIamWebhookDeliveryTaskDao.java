package com.machine.service.iam.biam.webhook.dao;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookDeliveryTaskPageQueryInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookDeliveryTaskStatisticsInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookDeliveryTaskTrendInputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookDeliveryTaskTrendOutputDto;
import com.machine.sdk.base.envm.biam.webhook.BIamWebhookDeliveryTaskStatusEnum;
import com.machine.service.iam.biam.webhook.dao.mapper.entity.BIamWebhookDeliveryTaskEntity;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

public interface IBIamWebhookDeliveryTaskDao {

    String insert(BIamWebhookDeliveryTaskEntity entity);

    /**
     * 状态机流转：仅当当前状态在 expectedStatusSet 内时更新，返回受影响行数（0 表示状态已变化）
     */
    int updateStatus(String id,
                     Collection<BIamWebhookDeliveryTaskStatusEnum> expectedStatusSet,
                     BIamWebhookDeliveryTaskStatusEnum targetStatus);

    /**
     * 推进投递任务的执行结果
     */
    int updateAttemptResult(String id,
                            BIamWebhookDeliveryTaskStatusEnum targetStatus,
                            int attemptNo,
                            long attemptTime,
                            Long nextRetryTime,
                            Long successTime);

    /**
     * 按任务状态分组统计时间范围内的任务数
     */
    Map<String, Long> countGroupByStatus(BIamWebhookDeliveryTaskStatisticsInputDto inputDto);

    /**
     * 当前待处理任务数，以及最老待处理任务的创建时间
     */
    Map<String, Object> selectPendingSummary();

    BIamWebhookDeliveryTaskEntity getById(String id);

    /**
     * 该事件记录下已存在的投递任务，用于批量创建时去重与补发
     */
    List<BIamWebhookDeliveryTaskEntity> listByEventRecordId(String eventRecordId);

    Page<BIamWebhookDeliveryTaskEntity> selectPage(BIamWebhookDeliveryTaskPageQueryInputDto inputDto);

    /**
     * 按时间桶统计任务创建数与成功数
     */
    List<BIamWebhookDeliveryTaskTrendOutputDto> trend(BIamWebhookDeliveryTaskTrendInputDto inputDto);

    /**
     * 查询卡死的待投递任务：
     * 1）已到重试时间但超时未重试（消息丢失）
     * 2）从未投递过且创建时间早于阈值（首投消息丢失）
     * 3）执行过但没有下一次重试时间（执行记录写入失败导致状态未推进）
     */
    List<BIamWebhookDeliveryTaskEntity> listStuck(long retryBefore,
                                                  long firstAttemptBefore,
                                                  int limit);

    /**
     * 认领卡死任务：条件与 listStuck 一致，只有占位成功（返回 1）的调用方才能补发消息
     */
    int claimForRepair(String id,
                       long retryBefore,
                       long firstAttemptBefore,
                       long nextRetryTime);

    /**
     * 认领首投补发：仅从未投递过且仍无重试时间的待投递任务，抢到后写入占位时间
     */
    int claimFirstAttemptResend(String id,
                                long createBefore,
                                long nextRetryTime);

    /**
     * 按接收端与状态查询任务（用于接收端恢复后续投）
     */
    List<BIamWebhookDeliveryTaskEntity> listByEndpointIdAndStatus(String webhookEndpointId,
                                                                 BIamWebhookDeliveryTaskStatusEnum status,
                                                                 int limit);

}