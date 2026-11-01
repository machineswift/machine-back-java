package com.machine.service.iam.biam.webhook.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookDeliveryAttemptTrendInputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookDeliveryAttemptEndpointStatisticsOutputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookDeliveryAttemptTrendOutputDto;
import com.machine.service.iam.biam.webhook.dao.mapper.entity.BIamWebhookDeliveryAttemptEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

@Mapper
public interface BIamWebhookDeliveryAttemptMapper extends BaseMapper<BIamWebhookDeliveryAttemptEntity> {

    long countFinishedByEndpointId(@Param("webhookEndpointId") String webhookEndpointId,
                                   @Param("startTime") long startTime,
                                   @Param("endTime") long endTime);

    long countByEndpointIdAndResult(@Param("webhookEndpointId") String webhookEndpointId,
                                    @Param("startTime") long startTime,
                                    @Param("endTime") long endTime,
                                    @Param("result") String result);

    List<BIamWebhookDeliveryAttemptTrendOutputDto> trend(@Param("inputDto") BIamWebhookDeliveryAttemptTrendInputDto inputDto);

    List<BIamWebhookDeliveryAttemptEndpointStatisticsOutputDto> statisticsByEndpointIdSet(
            @Param("endpointIdSet") Set<String> endpointIdSet,
            @Param("startTime") long startTime,
            @Param("endTime") long endTime);

}