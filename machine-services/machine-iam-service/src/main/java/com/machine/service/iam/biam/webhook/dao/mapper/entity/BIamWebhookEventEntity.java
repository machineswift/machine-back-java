package com.machine.service.iam.biam.webhook.dao.mapper.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.starter.mybatis.BaseEntity;
import com.machine.starter.mybatis.type.JsonbTypeHandler;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("t_biam_webhook_event")
public class BIamWebhookEventEntity extends BaseEntity {

    /**
     * 事件分类ID
     */
    @TableField("category_id")
    private String categoryId;

    /**
     * 事件编码
     */
    @TableField("code")
    private String code;

    /**
     * 事件名称
     */
    @TableField("name")
    private String name;

    /**
     * 状态
     */
    @TableField("status")
    private StatusEnum status;

    /**
     * 事件载荷结构定义（JSONB）
     */
    @TableField(value = "payload_schema", typeHandler = JsonbTypeHandler.class)
    private Object payloadSchema;

    /**
     * 排序
     */
    @TableField("sort")
    private Long sort;

    /**
     * 事件描述
     */
    @TableField("description")
    private String description;
}
