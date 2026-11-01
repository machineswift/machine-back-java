package com.machine.service.iam.biam.webhook.dao.mapper.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.machine.starter.mybatis.BaseEntity;
import com.machine.starter.mybatis.type.JsonbTypeHandler;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("t_biam_webhook_event_record")
public class BIamWebhookEventRecordEntity extends BaseEntity {

    /**
     * 事件编码（EventTypeEnum），事件触发时快照
     */
    @TableField("event_code")
    private String eventCode;

    /**
     * 业务事件唯一标识，投递幂等键
     */
    @TableField("event_key")
    private String eventKey;

    /**
     * 原始 MQ 消息ID
     */
    @TableField("message_id")
    private String messageId;

    /**
     * 链路追踪ID
     */
    @TableField("trace_id")
    private String traceId;

    /**
     * 事件发生时间
     */
    @TableField("event_time")
    private Long eventTime;

    /**
     * 事件载荷快照（JSONB）
     */
    @TableField(value = "payload", typeHandler = JsonbTypeHandler.class)
    private Object payload;
}
