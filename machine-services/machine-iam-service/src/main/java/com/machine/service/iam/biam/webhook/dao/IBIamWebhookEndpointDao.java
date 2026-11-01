package com.machine.service.iam.biam.webhook.dao;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEndpointPageQueryInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookMonitorEndpointPageQueryInputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookMonitorEndpointOutputDto;
import com.machine.service.iam.biam.webhook.dao.mapper.entity.BIamWebhookEndpointEntity;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface IBIamWebhookEndpointDao {

    String insert(BIamWebhookEndpointEntity entity);

    int delete(String id);

    int update(BIamWebhookEndpointEntity entity);

    /**
     * 清除接收端缓存（订阅关系等非接收端主表变更时调用）
     */
    void clearCache(String id);

    long countByName(String name);

    /**
     * 按启用状态与暂停标志分组统计接收端数量
     */
    List<Map<String, Object>> countGroupByStatusAndPauseFlag();

    BIamWebhookEndpointEntity getById(String id);

    List<BIamWebhookEndpointEntity> listSimpleByIdSet(Set<String> idSet);

    /**
     * 全部可投递接收端ID（启用且未暂停），供投递侧全量扇出使用
     */
    List<String> listDeliveryEndpointId();

    Page<BIamWebhookEndpointEntity> selectPage(BIamWebhookEndpointPageQueryInputDto inputDto);

    Page<BIamWebhookMonitorEndpointOutputDto> selectMonitorPage(BIamWebhookMonitorEndpointPageQueryInputDto inputDto);

}