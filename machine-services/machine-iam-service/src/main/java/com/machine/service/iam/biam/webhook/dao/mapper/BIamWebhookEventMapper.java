package com.machine.service.iam.biam.webhook.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEventPageQueryInputDto;
import com.machine.service.iam.biam.webhook.dao.mapper.entity.BIamWebhookEventEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface BIamWebhookEventMapper extends BaseMapper<BIamWebhookEventEntity> {

    long countDeliveryTaskByEventCode(@Param("eventCode") String eventCode);

    Page<BIamWebhookEventEntity> selectPage(@Param("inputDto") BIamWebhookEventPageQueryInputDto inputDto,
                                            IPage<BIamWebhookEventEntity> page);

}
