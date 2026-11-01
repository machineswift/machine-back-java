package com.machine.service.iam.biam.webhook.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookEndpointPageQueryInputDto;
import com.machine.client.iam.biam.webhook.dto.input.BIamWebhookMonitorEndpointPageQueryInputDto;
import com.machine.client.iam.biam.webhook.dto.output.BIamWebhookMonitorEndpointOutputDto;
import com.machine.service.iam.biam.webhook.dao.mapper.entity.BIamWebhookEndpointEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface BIamWebhookEndpointMapper extends BaseMapper<BIamWebhookEndpointEntity> {

    List<Map<String, Object>> countGroupByStatusAndPauseFlag();

    /**
     * 全部可投递接收端ID（启用且未暂停），供投递侧全量扇出使用
     */
    List<String> listDeliveryEndpointId();

    Page<BIamWebhookEndpointEntity> selectPage(@Param("inputDto") BIamWebhookEndpointPageQueryInputDto inputDto,
                                               IPage<BIamWebhookEndpointEntity> page);

    Page<BIamWebhookMonitorEndpointOutputDto> selectMonitorPage(
            @Param("inputDto") BIamWebhookMonitorEndpointPageQueryInputDto inputDto,
            IPage<BIamWebhookMonitorEndpointOutputDto> page);

}