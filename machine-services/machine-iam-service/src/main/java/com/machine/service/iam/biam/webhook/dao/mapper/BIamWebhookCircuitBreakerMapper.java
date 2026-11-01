package com.machine.service.iam.biam.webhook.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.machine.service.iam.biam.webhook.dao.mapper.entity.BIamWebhookCircuitBreakerEntity;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface BIamWebhookCircuitBreakerMapper extends BaseMapper<BIamWebhookCircuitBreakerEntity> {

    List<Map<String, Object>> countGroupByState();

}