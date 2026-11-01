package com.machine.service.iam.biam.webhook.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEventRecordPageQueryInputDto;
import com.machine.service.iam.biam.webhook.dao.mapper.entity.BIamWebhookEventRecordEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface BIamWebhookEventRecordMapper extends BaseMapper<BIamWebhookEventRecordEntity> {

    Page<BIamWebhookEventRecordEntity> selectPage(@Param("inputDto") BIamWebhookEventRecordPageQueryInputDto inputDto,
                                                  IPage<BIamWebhookEventRecordEntity> page);

}
