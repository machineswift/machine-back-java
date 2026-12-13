package com.machine.service.scm.product.dao.mapper.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.machine.starter.mybatis.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@TableName("t_scm_spu_media")
@EqualsAndHashCode(callSuper = true)
public class ScmSpuMediaEntity extends BaseEntity {

    @TableField("spu_id")
    private String spuId;

    @TableField("attachment_id")
    private String attachmentId;

    @TableField("attachment_group")
    private String attachmentGroup;
}
