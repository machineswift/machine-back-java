package com.machine.service.iam.biam.webhook.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookDeliveryTaskPageQueryInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookDeliveryTaskStatisticsInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookDeliveryTaskTrendInputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookDeliveryTaskTrendOutputDto;
import com.machine.service.iam.biam.webhook.dao.mapper.entity.BIamWebhookDeliveryTaskEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface BIamWebhookDeliveryTaskMapper extends BaseMapper<BIamWebhookDeliveryTaskEntity> {

    Page<BIamWebhookDeliveryTaskEntity> selectPage(@Param("inputDto") BIamWebhookDeliveryTaskPageQueryInputDto inputDto,
                                                   IPage<BIamWebhookDeliveryTaskEntity> page);

    List<Map<String, Object>> countGroupByStatus(@Param("inputDto") BIamWebhookDeliveryTaskStatisticsInputDto inputDto);

    Map<String, Object> selectPendingSummary();

    List<BIamWebhookDeliveryTaskTrendOutputDto> trend(@Param("inputDto") BIamWebhookDeliveryTaskTrendInputDto inputDto);

}