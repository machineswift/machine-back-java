package com.machine.service.iam.biam.webhook.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.machine.service.iam.biam.webhook.dao.mapper.entity.BIamWebhookEventCategorySubscriptionEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface BIamWebhookEventCategorySubscriptionMapper
        extends BaseMapper<BIamWebhookEventCategorySubscriptionEntity> {

}
