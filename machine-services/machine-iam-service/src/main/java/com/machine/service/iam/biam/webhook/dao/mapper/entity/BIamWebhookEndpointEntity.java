package com.machine.service.iam.biam.webhook.dao.mapper.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.starter.mybatis.BaseEntity;
import com.machine.starter.mybatis.type.EncryptTypeHandler;
import com.machine.starter.mybatis.type.JsonbTypeHandler;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("t_biam_webhook_endpoint")
public class BIamWebhookEndpointEntity extends BaseEntity {

    /**
     * 接收端编码
     */
    @TableField("code")
    private String code;

    /**
     * 接收端名称
     */
    @TableField("name")
    private String name;

    /**
     * 配置状态
     */
    @TableField("status")
    private StatusEnum status;

    /**
     * 是否人工暂停投
     */
    @TableField("pause_flag")
    private Boolean pauseFlag;

    /**
     * 关联 OAuth2 客户端ID
     */
    @TableField("client_id")
    private String clientId;

    /**
     * Webhook 接收地址
     */
    @TableField("endpoint_url")
    private String endpointUrl;

    /**
     * 签名密钥（加密存储）
     */
    @TableField(value = "endpoint_secret", typeHandler = EncryptTypeHandler.class)
    private String endpointSecret;

    /**
     * 重试策略（JSONB）
     */
    @TableField(value = "retry_policy", typeHandler = JsonbTypeHandler.class)
    private Object retryPolicy;

    /**
     * 描述
     */
    @TableField("description")
    private String description;
}
