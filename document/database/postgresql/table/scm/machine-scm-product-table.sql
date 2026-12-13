DROP TABLE IF EXISTS t_scm_freight_template;
CREATE TABLE t_scm_freight_template
(
    id                      VARCHAR(32)    NOT NULL,
    merchant_id             VARCHAR(32)    NOT NULL,
    name                    VARCHAR(64)    NOT NULL,
    charge_type             VARCHAR(16)    NOT NULL DEFAULT 'QUANTITY',
    fit_type                VARCHAR(16)    NOT NULL DEFAULT 'SINGLE',
    combine_type            VARCHAR(16)    NOT NULL DEFAULT 'SUM',
    free_over_amount        DECIMAL(10, 2),
    default_first_unit      DECIMAL(10, 2) NOT NULL DEFAULT 1,
    default_first_fee       DECIMAL(10, 2) NOT NULL DEFAULT 0,
    default_additional_unit DECIMAL(10, 2) NOT NULL DEFAULT 1,
    default_additional_fee  DECIMAL(10, 2) NOT NULL DEFAULT 0,
    status                  VARCHAR(8)     NOT NULL DEFAULT 'ENABLE',
    default_flag            BOOLEAN        NOT NULL DEFAULT false,
    sort                    BIGINT         NOT NULL DEFAULT 0,
    features                TEXT,
    create_by               VARCHAR(32)    NOT NULL,
    create_time             BIGINT         NOT NULL,
    update_by               VARCHAR(32)    NOT NULL,
    update_time             BIGINT         NOT NULL,
    CONSTRAINT pk_t_scm_freight_template PRIMARY KEY (id),
    CONSTRAINT uk_t_scm_freight_template_01 UNIQUE (merchant_id, name)
);

CREATE INDEX idx_t_scm_freight_template_01 ON t_scm_freight_template (create_time);

COMMENT ON TABLE t_scm_freight_template IS '运费模板表';
COMMENT ON COLUMN t_scm_freight_template.id IS 'ID';
COMMENT ON COLUMN t_scm_freight_template.merchant_id IS '商家ID';
COMMENT ON COLUMN t_scm_freight_template.name IS '模板名称，同一商家下唯一';
COMMENT ON COLUMN t_scm_freight_template.charge_type IS '计费方式：QUANTITY按件数，WEIGHT按重量(kg)，VOLUME按体积(m³)';
COMMENT ON COLUMN t_scm_freight_template.fit_type IS '适用范围：SINGLE单品运费，SHOP店铺运费，MIX单品+店铺混合';
COMMENT ON COLUMN t_scm_freight_template.combine_type IS '一单多品计算方式：SUM叠加计算，MAX按最高值计算';
COMMENT ON COLUMN t_scm_freight_template.free_over_amount IS '满额包邮金额阈值，NULL 表示不包邮';
COMMENT ON COLUMN t_scm_freight_template.default_first_unit IS '默认首件/首重/首体积，取值为件数、kg 或 m³';
COMMENT ON COLUMN t_scm_freight_template.default_first_fee IS '默认首件/首重/首体积运费，0.00~999.99';
COMMENT ON COLUMN t_scm_freight_template.default_additional_unit IS '默认续件/续重/续体积步长，必须大于 0';
COMMENT ON COLUMN t_scm_freight_template.default_additional_fee IS '默认续件/续重/续体积运费，0.00~999.99 且不大于首费';
COMMENT ON COLUMN t_scm_freight_template.status IS '状态：ENABLE启用，DISABLE禁用';
COMMENT ON COLUMN t_scm_freight_template.default_flag IS '是否商家默认模板，商家同一时刻只应有一个默认模板';
COMMENT ON COLUMN t_scm_freight_template.sort IS '排序，sort值大的排序靠前';
COMMENT ON COLUMN t_scm_freight_template.features IS '扩展特性JSON，如是否区分货到付款';
COMMENT ON COLUMN t_scm_freight_template.create_by IS '创建人';
COMMENT ON COLUMN t_scm_freight_template.create_time IS '创建时间';
COMMENT ON COLUMN t_scm_freight_template.update_by IS '修改人';
COMMENT ON COLUMN t_scm_freight_template.update_time IS '更新时间';


DROP TABLE IF EXISTS t_scm_freight_template_rule;
CREATE TABLE t_scm_freight_template_rule
(
    id               VARCHAR(32)    NOT NULL,
    template_id      VARCHAR(32)    NOT NULL,
    name             VARCHAR(64)    NOT NULL DEFAULT '',
    first_unit       DECIMAL(10, 2) NOT NULL DEFAULT 1,
    first_fee        DECIMAL(10, 2) NOT NULL DEFAULT 0,
    additional_unit  DECIMAL(10, 2) NOT NULL DEFAULT 1,
    additional_fee   DECIMAL(10, 2) NOT NULL DEFAULT 0,
    sort             BIGINT         NOT NULL DEFAULT 0,
    features         TEXT,
    create_by        VARCHAR(32)    NOT NULL,
    create_time      BIGINT         NOT NULL,
    update_by        VARCHAR(32)    NOT NULL,
    update_time      BIGINT         NOT NULL,
    CONSTRAINT pk_t_scm_freight_template_rule PRIMARY KEY (id),
    CONSTRAINT uk_t_scm_freight_template_rule_01 UNIQUE (template_id, name)
);

ALTER TABLE t_scm_freight_template_rule
    ADD CONSTRAINT fk_t_scm_freight_template_rule_01
        FOREIGN KEY (template_id) REFERENCES t_scm_freight_template (id) ON DELETE RESTRICT;

COMMENT ON TABLE t_scm_freight_template_rule IS '运费模板指定地区规则表';
COMMENT ON COLUMN t_scm_freight_template_rule.id IS 'ID';
COMMENT ON COLUMN t_scm_freight_template_rule.template_id IS '运费模板ID';
COMMENT ON COLUMN t_scm_freight_template_rule.name IS '规则名称，如“华东区”';
COMMENT ON COLUMN t_scm_freight_template_rule.first_unit IS '首件/首重/首体积，口径随模板 charge_type';
COMMENT ON COLUMN t_scm_freight_template_rule.first_fee IS '首费，0.00~999.99';
COMMENT ON COLUMN t_scm_freight_template_rule.additional_unit IS '续件/续重/续体积步长，必须大于 0';
COMMENT ON COLUMN t_scm_freight_template_rule.additional_fee IS '续费，0.00~999.99 且不大于首费';
COMMENT ON COLUMN t_scm_freight_template_rule.sort IS '排序，sort值大的排序靠前';
COMMENT ON COLUMN t_scm_freight_template_rule.features IS '扩展特性JSON';
COMMENT ON COLUMN t_scm_freight_template_rule.create_by IS '创建人';
COMMENT ON COLUMN t_scm_freight_template_rule.create_time IS '创建时间';
COMMENT ON COLUMN t_scm_freight_template_rule.update_by IS '修改人';
COMMENT ON COLUMN t_scm_freight_template_rule.update_time IS '更新时间';


DROP TABLE IF EXISTS t_scm_freight_template_rule_area;
CREATE TABLE t_scm_freight_template_rule_area
(
    id          VARCHAR(32) NOT NULL,
    rule_id     VARCHAR(32) NOT NULL,
    area_id     VARCHAR(32) NOT NULL,
    create_by   VARCHAR(32) NOT NULL,
    create_time BIGINT      NOT NULL,
    update_by   VARCHAR(32) NOT NULL,
    update_time BIGINT      NOT NULL,
    CONSTRAINT pk_t_scm_freight_template_rule_area PRIMARY KEY (id),
    CONSTRAINT uk_t_scm_freight_template_rule_area_01 UNIQUE (rule_id, area_id)
);

ALTER TABLE t_scm_freight_template_rule_area
    ADD CONSTRAINT fk_t_scm_freight_template_rule_area_01
        FOREIGN KEY (rule_id) REFERENCES t_scm_freight_template_rule (id) ON DELETE RESTRICT;

CREATE INDEX idx_t_scm_freight_template_rule_area_01 ON t_scm_freight_template_rule_area (area_id);

COMMENT ON TABLE t_scm_freight_template_rule_area IS '运费模板地区规则与地区关系表';
COMMENT ON COLUMN t_scm_freight_template_rule_area.id IS 'ID';
COMMENT ON COLUMN t_scm_freight_template_rule_area.rule_id IS '地区规则ID';
COMMENT ON COLUMN t_scm_freight_template_rule_area.area_id IS '地区ID，可挂省/市/区任意层级';
COMMENT ON COLUMN t_scm_freight_template_rule_area.create_by IS '创建人';
COMMENT ON COLUMN t_scm_freight_template_rule_area.create_time IS '创建时间';
COMMENT ON COLUMN t_scm_freight_template_rule_area.update_by IS '修改人';
COMMENT ON COLUMN t_scm_freight_template_rule_area.update_time IS '更新时间';

DROP TABLE IF EXISTS t_scm_spu;
CREATE TABLE t_scm_spu
(
    id          VARCHAR(32) NOT NULL,
    category_id VARCHAR(32) NOT NULL,
    brand_id    VARCHAR(32) NOT NULL,
    series_id   VARCHAR(32) NOT NULL DEFAULT '';
    code        VARCHAR(32) NOT NULL,
    name        VARCHAR(32) NOT NULL,
    status      VARCHAR(8) NOT NULL DEFAULT 'DISABLE',
    audit_status VARCHAR(16) NOT NULL DEFAULT 'NOT_SUBMITTED',
    sort        BIGINT NOT NULL DEFAULT 0,
    features    TEXT,
    create_by   VARCHAR(32) NOT NULL,
    create_time BIGINT NOT NULL,
    update_by   VARCHAR(32) NOT NULL,
    update_time BIGINT NOT NULL,
    CONSTRAINT pk_t_scm_spu PRIMARY KEY (id),
    CONSTRAINT uk_t_scm_spu_01 UNIQUE (code),
    CONSTRAINT uk_t_scm_spu_02 UNIQUE (brand_id,name)
);

ALTER TABLE t_scm_spu
    ADD CONSTRAINT fk_t_scm_spu_01
        FOREIGN KEY (category_id) REFERENCES t_scm_back_category (id) ON DELETE RESTRICT;
ALTER TABLE t_scm_spu
    ADD CONSTRAINT fk_t_scm_spu_02
        FOREIGN KEY (brand_id) REFERENCES t_scm_brand_config (brand_id) ON DELETE RESTRICT;

CREATE INDEX idx_t_scm_spu_01 ON t_scm_spu (category_id, brand_id);
CREATE INDEX idx_t_scm_spu_02 ON t_scm_spu (series_id);
CREATE INDEX idx_t_scm_spu_03 ON t_scm_spu (create_time);
CREATE INDEX idx_t_scm_spu_04 ON t_scm_spu (audit_status);

COMMENT ON TABLE t_scm_spu IS 'SPU标准化产品单元表';
COMMENT ON COLUMN t_scm_spu.id IS 'ID';
COMMENT ON COLUMN t_scm_spu.category_id IS '后台叶子类目ID，决定属性模板与审核规则';
COMMENT ON COLUMN t_scm_spu.brand_id IS '品牌ID';
COMMENT ON COLUMN t_scm_spu.series_id IS '系列ID';
COMMENT ON COLUMN t_scm_spu.code IS 'SPU编码，平台内唯一';
COMMENT ON COLUMN t_scm_spu.name IS '名称';
COMMENT ON COLUMN t_scm_spu.status IS '状态';
COMMENT ON COLUMN t_scm_spu.audit_status IS '审核状态';
COMMENT ON COLUMN t_scm_spu.sort IS '排序，sort值大的排序靠前';
COMMENT ON COLUMN t_scm_spu.features IS '扩展特性JSON';
COMMENT ON COLUMN t_scm_spu.create_by IS '创建人';
COMMENT ON COLUMN t_scm_spu.create_time IS '创建时间';
COMMENT ON COLUMN t_scm_spu.update_by IS '修改人';
COMMENT ON COLUMN t_scm_spu.update_time IS '更新时间';

DROP TABLE IF EXISTS t_scm_spu_attribute_value;
CREATE TABLE t_scm_spu_attribute_value
(
    id                VARCHAR(32) NOT NULL,
    spu_id            VARCHAR(32) NOT NULL,
    attribute_id       VARCHAR(32) NOT NULL,
    attribute_value_id VARCHAR(32) NOT NULL,
    sort              BIGINT NOT NULL DEFAULT 0,
    create_by         VARCHAR(32) NOT NULL,
    create_time       BIGINT NOT NULL,
    update_by         VARCHAR(32) NOT NULL,
    update_time       BIGINT NOT NULL,
    CONSTRAINT pk_t_scm_spu_attribute_value PRIMARY KEY (id),
    CONSTRAINT uk_t_scm_spu_attribute_value_01 UNIQUE (spu_id, attribute_id)
);

ALTER TABLE t_scm_spu_attribute_value
    ADD CONSTRAINT fk_t_scm_spu_attribute_value_01
        FOREIGN KEY (spu_id) REFERENCES t_scm_spu(id) ON DELETE RESTRICT;
ALTER TABLE t_scm_spu_attribute_value
    ADD CONSTRAINT fk_t_scm_spu_attribute_value_02
        FOREIGN KEY (attribute_id) REFERENCES t_scm_attribute(id) ON DELETE RESTRICT;
ALTER TABLE t_scm_spu_attribute_value
    ADD CONSTRAINT fk_t_scm_spu_attribute_value_03
        FOREIGN KEY (attribute_value_id) REFERENCES t_scm_attribute_value(id) ON DELETE RESTRICT;

CREATE INDEX idx_t_scm_spu_attribute_value_01 ON t_scm_spu_attribute_value (attribute_id);
CREATE INDEX idx_t_scm_spu_attribute_value_02 ON t_scm_spu_attribute_value (attribute_value_id);

COMMENT ON TABLE t_scm_spu_attribute_value IS 'spu属性值表';
COMMENT ON COLUMN t_scm_spu_attribute_value.id IS 'ID';
COMMENT ON COLUMN t_scm_spu_attribute_value.spu_id IS 'SPU ID';
COMMENT ON COLUMN t_scm_spu_attribute_value.attribute_id IS '属性ID';
COMMENT ON COLUMN t_scm_spu_attribute_value.attribute_value_id IS '属性值ID';
COMMENT ON COLUMN t_scm_spu_attribute_value.sort IS '排序，sort值大的排序靠前';
COMMENT ON COLUMN t_scm_spu_attribute_value.create_by IS '创建人';
COMMENT ON COLUMN t_scm_spu_attribute_value.create_time IS '创建时间';
COMMENT ON COLUMN t_scm_spu_attribute_value.update_by IS '修改人';
COMMENT ON COLUMN t_scm_spu_attribute_value.update_time IS '更新时间';

DROP TABLE IF EXISTS t_scm_spu_media;
CREATE TABLE t_scm_spu_media
(
    id               VARCHAR(32) NOT NULL,
    spu_id           VARCHAR(32) NOT NULL,
    attachment_id    VARCHAR(32) NOT NULL,
    attachment_group VARCHAR(32) NOT NULL,
    create_by        VARCHAR(32) NOT NULL,
    create_time      BIGINT      NOT NULL,
    update_by        VARCHAR(32) NOT NULL,
    update_time      BIGINT      NOT NULL,
    CONSTRAINT pk_t_scm_spu_media PRIMARY KEY (id),
    CONSTRAINT uk_t_scm_spu_media_01 UNIQUE (spu_id, attachment_group)
);

ALTER TABLE t_scm_spu_media
    ADD CONSTRAINT fk_t_scm_spu_media_01
        FOREIGN KEY (spu_id) REFERENCES t_scm_spu(id) ON DELETE RESTRICT;

CREATE INDEX idx_t_scm_spu_media_01 ON t_scm_spu_media (attachment_id);

COMMENT ON TABLE t_scm_spu_media IS 'spu图片表';
COMMENT ON COLUMN t_scm_spu_media.id IS 'ID';
COMMENT ON COLUMN t_scm_spu_media.spu_id IS 'SPU ID';
COMMENT ON COLUMN t_scm_spu_media.attachment_id IS '附件ID';
COMMENT ON COLUMN t_scm_spu_media.attachment_group IS '附件分组（如主图、滚动图、详情图），同一 SPU 内唯一；与 t_data_attachment.uk_attachment_group 口径一致';
COMMENT ON COLUMN t_scm_spu_media.create_by IS '创建人';
COMMENT ON COLUMN t_scm_spu_media.create_time IS '创建时间';
COMMENT ON COLUMN t_scm_spu_media.update_by IS '修改人';
COMMENT ON COLUMN t_scm_spu_media.update_time IS '更新时间';


DROP TABLE IF EXISTS t_scm_product;
CREATE TABLE t_scm_product
(
    id                 VARCHAR(32)  NOT NULL,
    spu_id             VARCHAR(32)  NOT NULL,
    merchant_id        VARCHAR(32)  NOT NULL,
    freight_template_id VARCHAR(32),
    code               VARCHAR(64)  NOT NULL,
    name               VARCHAR(64)  NOT NULL,
    slogan             VARCHAR(128) NOT NULL DEFAULT '',
    audit_status       VARCHAR(16)  NOT NULL DEFAULT 'NOT_SUBMITTED',
    business_status    VARCHAR(16)  NOT NULL DEFAULT 'DRAFT',
    sale_status        VARCHAR(16)  NOT NULL DEFAULT 'OFF_SHELF',
    risk_status        VARCHAR(16)  NOT NULL DEFAULT 'NORMAL',
    on_sale_time       BIGINT,
    off_sale_time      BIGINT,
    off_sale_reason    VARCHAR(256) NOT NULL DEFAULT '',
    sort               BIGINT       NOT NULL DEFAULT 0,
    features           TEXT,
    create_by          VARCHAR(32)  NOT NULL,
    create_time        BIGINT       NOT NULL,
    update_by          VARCHAR(32)  NOT NULL,
    update_time        BIGINT       NOT NULL,
    CONSTRAINT pk_t_scm_product PRIMARY KEY (id),
    CONSTRAINT uk_t_scm_product_01 UNIQUE (spu_id, merchant_id),
    CONSTRAINT uk_t_scm_product_02 UNIQUE (merchant_id, code)
);

ALTER TABLE t_scm_product
    ADD CONSTRAINT fk_t_scm_product_01
        FOREIGN KEY (spu_id) REFERENCES t_scm_spu (id) ON DELETE RESTRICT;
ALTER TABLE t_scm_product
    ADD CONSTRAINT fk_t_scm_product_02
        FOREIGN KEY (freight_template_id) REFERENCES t_scm_freight_template (id) ON DELETE RESTRICT;

CREATE INDEX idx_t_scm_product_01 ON t_scm_product (spu_id);
CREATE INDEX idx_t_scm_product_02 ON t_scm_product (audit_status);
CREATE INDEX idx_t_scm_product_03 ON t_scm_product (update_time);

COMMENT ON TABLE t_scm_product IS '商品表';
COMMENT ON COLUMN t_scm_product.id IS 'ID';
COMMENT ON COLUMN t_scm_product.spu_id IS 'SPU ID';
COMMENT ON COLUMN t_scm_product.merchant_id IS '商家ID';
COMMENT ON COLUMN t_scm_product.freight_template_id IS '运费模板ID，为空时使用商家默认模板';
COMMENT ON COLUMN t_scm_product.code IS '商品编码，由系统生成，同一商家下唯一';
COMMENT ON COLUMN t_scm_product.name IS '商品名称，可与 SPU 名称不同';
COMMENT ON COLUMN t_scm_product.slogan IS '广告语/卖点';
COMMENT ON COLUMN t_scm_product.audit_status IS '审核状态';
COMMENT ON COLUMN t_scm_product.business_status IS '业务状态';
COMMENT ON COLUMN t_scm_product.sale_status IS '销售状态';
COMMENT ON COLUMN t_scm_product.risk_status IS '风控状态';
COMMENT ON COLUMN t_scm_product.on_sale_time IS '最近一次上架时间';
COMMENT ON COLUMN t_scm_product.off_sale_time IS '最近一次下架时间';
COMMENT ON COLUMN t_scm_product.off_sale_reason IS '最近一次下架原因';
COMMENT ON COLUMN t_scm_product.sort IS '排序，sort值大的排序靠前';
COMMENT ON COLUMN t_scm_product.features IS '扩展特性JSON';
COMMENT ON COLUMN t_scm_product.create_by IS '创建人';
COMMENT ON COLUMN t_scm_product.create_time IS '创建时间';
COMMENT ON COLUMN t_scm_product.update_by IS '修改人';
COMMENT ON COLUMN t_scm_product.update_time IS '更新时间';

DROP TABLE IF EXISTS t_scm_product_attribute_value;
CREATE TABLE t_scm_product_attribute_value
(
    id                VARCHAR(32) NOT NULL,
    product_id        VARCHAR(32) NOT NULL,
    attribute_id       VARCHAR(32) NOT NULL,
    attribute_value_id VARCHAR(32) NOT NULL,
    sort              BIGINT NOT NULL DEFAULT 0,
    create_by         VARCHAR(32) NOT NULL,
    create_time       BIGINT NOT NULL,
    update_by         VARCHAR(32) NOT NULL,
    update_time       BIGINT NOT NULL,
    CONSTRAINT pk_t_scm_product_attribute_value PRIMARY KEY (id),
    CONSTRAINT uk_t_scm_product_attribute_value_01 UNIQUE (product_id, attribute_id)
);

ALTER TABLE t_scm_product_attribute_value
    ADD CONSTRAINT fk_t_scm_product_attribute_value_01
        FOREIGN KEY (product_id) REFERENCES t_scm_product(id) ON DELETE RESTRICT;
ALTER TABLE t_scm_product_attribute_value
    ADD CONSTRAINT fk_t_scm_product_attribute_value_02
        FOREIGN KEY (attribute_id) REFERENCES t_scm_attribute(id) ON DELETE RESTRICT;
ALTER TABLE t_scm_product_attribute_value
    ADD CONSTRAINT fk_t_scm_product_attribute_value_03
        FOREIGN KEY (attribute_value_id) REFERENCES t_scm_attribute_value(id) ON DELETE RESTRICT;

CREATE INDEX idx_t_scm_product_attribute_value_01 ON t_scm_product_attribute_value (attribute_id);
CREATE INDEX idx_t_scm_product_attribute_value_02 ON t_scm_product_attribute_value (attribute_value_id);

COMMENT ON TABLE t_scm_product_attribute_value IS '商品一般属性值表';
COMMENT ON COLUMN t_scm_product_attribute_value.id IS 'ID';
COMMENT ON COLUMN t_scm_product_attribute_value.product_id IS '商品ID';
COMMENT ON COLUMN t_scm_product_attribute_value.attribute_id IS '属性ID，应为该商品类目下的一般属性';
COMMENT ON COLUMN t_scm_product_attribute_value.attribute_value_id IS '属性值ID';
COMMENT ON COLUMN t_scm_product_attribute_value.sort IS '排序，sort值大的排序靠前';
COMMENT ON COLUMN t_scm_product_attribute_value.create_by IS '创建人';
COMMENT ON COLUMN t_scm_product_attribute_value.create_time IS '创建时间';
COMMENT ON COLUMN t_scm_product_attribute_value.update_by IS '修改人';
COMMENT ON COLUMN t_scm_product_attribute_value.update_time IS '更新时间';

DROP TABLE IF EXISTS t_scm_product_media;
CREATE TABLE t_scm_product_media
(
    id               VARCHAR(32) NOT NULL,
    product_id       VARCHAR(32) NOT NULL,
    attachment_id    VARCHAR(32) NOT NULL,
    attachment_group VARCHAR(32) NOT NULL,
    create_by        VARCHAR(32) NOT NULL,
    create_time      BIGINT      NOT NULL,
    update_by        VARCHAR(32) NOT NULL,
    update_time      BIGINT      NOT NULL,
    CONSTRAINT pk_t_scm_product_media PRIMARY KEY (id),
    CONSTRAINT uk_t_scm_product_media_01 UNIQUE (product_id, attachment_group)
);

ALTER TABLE t_scm_product_media
    ADD CONSTRAINT fk_t_scm_product_media_01
        FOREIGN KEY (product_id) REFERENCES t_scm_product(id) ON DELETE RESTRICT;

CREATE INDEX idx_t_scm_product_media_01 ON t_scm_product_media (attachment_id);

COMMENT ON TABLE t_scm_product_media IS '商品图片表';
COMMENT ON COLUMN t_scm_product_media.id IS 'ID';
COMMENT ON COLUMN t_scm_product_media.product_id IS '商品ID';
COMMENT ON COLUMN t_scm_product_media.attachment_id IS '附件ID';
COMMENT ON COLUMN t_scm_product_media.attachment_group IS '附件分组（如主图、滚动图、详情图），同一商品内唯一；与 t_data_attachment.uk_attachment_group 口径一致';
COMMENT ON COLUMN t_scm_product_media.create_by IS '创建人';
COMMENT ON COLUMN t_scm_product_media.create_time IS '创建时间';
COMMENT ON COLUMN t_scm_product_media.update_by IS '修改人';
COMMENT ON COLUMN t_scm_product_media.update_time IS '更新时间';

DROP TABLE IF EXISTS t_scm_sku;
CREATE TABLE t_scm_sku
(
    id           VARCHAR(32)    NOT NULL,
    product_id   VARCHAR(32)    NOT NULL,
    code         VARCHAR(64)    NOT NULL,
    name         VARCHAR(128)   NOT NULL,
    barcode      VARCHAR(64)    NOT NULL DEFAULT '',
    spec_sign    VARCHAR(64)    NOT NULL,
    sale_price   DECIMAL(12, 3) NOT NULL DEFAULT 0,
    market_price DECIMAL(12, 3) NOT NULL DEFAULT 0,
    cost_price   DECIMAL(12, 3) NOT NULL DEFAULT 0,
    weight       DECIMAL(12, 3) NOT NULL DEFAULT 0,
    volume       DECIMAL(12, 6) NOT NULL DEFAULT 0,
    status       VARCHAR(8)     NOT NULL DEFAULT 'ENABLE',
    sort         BIGINT         NOT NULL DEFAULT 0,
    features     TEXT,
    create_by    VARCHAR(32)    NOT NULL,
    create_time  BIGINT         NOT NULL,
    update_by    VARCHAR(32)    NOT NULL,
    update_time  BIGINT         NOT NULL,
    CONSTRAINT pk_t_scm_sku PRIMARY KEY (id),
    CONSTRAINT uk_t_scm_sku_01 UNIQUE (product_id, spec_sign),
    CONSTRAINT uk_t_scm_sku_02 UNIQUE (product_id, code)
);

ALTER TABLE t_scm_sku
    ADD CONSTRAINT fk_t_scm_sku_01
        FOREIGN KEY (product_id) REFERENCES t_scm_product (id) ON DELETE RESTRICT;

CREATE INDEX idx_t_scm_sku_01 ON t_scm_sku (product_id, status);
CREATE INDEX idx_t_scm_sku_02 ON t_scm_sku (barcode);

COMMENT ON TABLE t_scm_sku IS 'SKU表';
COMMENT ON COLUMN t_scm_sku.id IS 'ID';
COMMENT ON COLUMN t_scm_sku.product_id IS '商品ID';
COMMENT ON COLUMN t_scm_sku.code IS '商家SKU编码，同一商品下唯一';
COMMENT ON COLUMN t_scm_sku.name IS 'SKU名称';
COMMENT ON COLUMN t_scm_sku.barcode IS '条码';
COMMENT ON COLUMN t_scm_sku.spec_sign IS '销售属性值ID升序拼接后的SHA-256，用于保证同一商品下销售属性组合唯一';
COMMENT ON COLUMN t_scm_sku.sale_price IS '销售价';
COMMENT ON COLUMN t_scm_sku.market_price IS '市场价/划线价';
COMMENT ON COLUMN t_scm_sku.cost_price IS '成本价，仅商家可见';
COMMENT ON COLUMN t_scm_sku.weight IS '重量(kg)，按重量计费时使用';
COMMENT ON COLUMN t_scm_sku.volume IS '体积(m³)，按体积计费时使用';
COMMENT ON COLUMN t_scm_sku.status IS '状态：ENABLE启用，DISABLE禁用';
COMMENT ON COLUMN t_scm_sku.sort IS '排序，sort值大的排序靠前';
COMMENT ON COLUMN t_scm_sku.features IS '扩展特性JSON';
COMMENT ON COLUMN t_scm_sku.create_by IS '创建人';
COMMENT ON COLUMN t_scm_sku.create_time IS '创建时间';
COMMENT ON COLUMN t_scm_sku.update_by IS '修改人';
COMMENT ON COLUMN t_scm_sku.update_time IS '更新时间';

DROP TABLE IF EXISTS t_scm_sku_attribute_value;
CREATE TABLE t_scm_sku_attribute_value
(
    id                VARCHAR(32) NOT NULL,
    sku_id            VARCHAR(32) NOT NULL,
    attribute_id       VARCHAR(32) NOT NULL,
    attribute_value_id VARCHAR(32) NOT NULL,
    sort              BIGINT NOT NULL DEFAULT 0,
    create_by         VARCHAR(32) NOT NULL,
    create_time       BIGINT NOT NULL,
    update_by         VARCHAR(32) NOT NULL,
    update_time       BIGINT NOT NULL,
    CONSTRAINT pk_t_scm_sku_attribute_value PRIMARY KEY (id),
    CONSTRAINT uk_t_scm_sku_attribute_value_01 UNIQUE (sku_id, attribute_id)
);

ALTER TABLE t_scm_sku_attribute_value
    ADD CONSTRAINT fk_t_scm_sku_attribute_value_01
        FOREIGN KEY (sku_id) REFERENCES t_scm_sku(id) ON DELETE RESTRICT;
ALTER TABLE t_scm_sku_attribute_value
    ADD CONSTRAINT fk_t_scm_sku_attribute_value_02
        FOREIGN KEY (attribute_id) REFERENCES t_scm_attribute(id) ON DELETE RESTRICT;
ALTER TABLE t_scm_sku_attribute_value
    ADD CONSTRAINT fk_t_scm_sku_attribute_value_03
        FOREIGN KEY (attribute_value_id) REFERENCES t_scm_attribute_value(id) ON DELETE RESTRICT;

CREATE INDEX idx_t_scm_sku_attribute_value_01 ON t_scm_sku_attribute_value (attribute_id);
CREATE INDEX idx_t_scm_sku_attribute_value_02 ON t_scm_sku_attribute_value (attribute_value_id);

COMMENT ON TABLE t_scm_sku_attribute_value IS 'SKU销售属性值表';
COMMENT ON COLUMN t_scm_sku_attribute_value.id IS 'ID';
COMMENT ON COLUMN t_scm_sku_attribute_value.sku_id IS 'SKU ID';
COMMENT ON COLUMN t_scm_sku_attribute_value.attribute_id IS '销售属性ID';
COMMENT ON COLUMN t_scm_sku_attribute_value.attribute_value_id IS '销售属性值ID';
COMMENT ON COLUMN t_scm_sku_attribute_value.sort IS '排序，sort值大的排序靠前';
COMMENT ON COLUMN t_scm_sku_attribute_value.create_by IS '创建人';
COMMENT ON COLUMN t_scm_sku_attribute_value.create_time IS '创建时间';
COMMENT ON COLUMN t_scm_sku_attribute_value.update_by IS '修改人';
COMMENT ON COLUMN t_scm_sku_attribute_value.update_time IS '更新时间';

DROP TABLE IF EXISTS t_scm_sku_media;
CREATE TABLE t_scm_sku_media
(
    id               VARCHAR(32) NOT NULL,
    sku_id           VARCHAR(32) NOT NULL,
    attachment_id    VARCHAR(32) NOT NULL,
    attachment_group VARCHAR(32) NOT NULL,
    create_by        VARCHAR(32) NOT NULL,
    create_time      BIGINT      NOT NULL,
    update_by        VARCHAR(32) NOT NULL,
    update_time      BIGINT      NOT NULL,
    CONSTRAINT pk_t_scm_sku_media PRIMARY KEY (id),
    CONSTRAINT uk_t_scm_sku_media_01 UNIQUE (sku_id, attachment_group)
);

ALTER TABLE t_scm_sku_media
    ADD CONSTRAINT fk_t_scm_sku_media_01
        FOREIGN KEY (sku_id) REFERENCES t_scm_sku(id) ON DELETE RESTRICT;

CREATE INDEX idx_t_scm_sku_media_01 ON t_scm_sku_media (attachment_id);

COMMENT ON TABLE t_scm_sku_media IS 'sku图片表';
COMMENT ON COLUMN t_scm_sku_media.id IS 'ID';
COMMENT ON COLUMN t_scm_sku_media.sku_id IS 'SKU ID';
COMMENT ON COLUMN t_scm_sku_media.attachment_id IS '附件ID';
COMMENT ON COLUMN t_scm_sku_media.attachment_group IS '附件分组';
COMMENT ON COLUMN t_scm_sku_media.create_by IS '创建人';
COMMENT ON COLUMN t_scm_sku_media.create_time IS '创建时间';
COMMENT ON COLUMN t_scm_sku_media.update_by IS '修改人';
COMMENT ON COLUMN t_scm_sku_media.update_time IS '更新时间';


DROP TABLE IF EXISTS t_scm_sku_sn;
CREATE TABLE t_scm_sku_sn
(
    id          VARCHAR(32) NOT NULL,
    sku_id      VARCHAR(32) NOT NULL,
    code        VARCHAR(64) NOT NULL,
    status      VARCHAR(16) NOT NULL DEFAULT 'IN_STOCK',
    features    TEXT,
    create_by   VARCHAR(32) NOT NULL,
    create_time BIGINT      NOT NULL,
    update_by   VARCHAR(32) NOT NULL,
    update_time BIGINT      NOT NULL,
    CONSTRAINT pk_t_scm_sku_sn PRIMARY KEY (id),
    CONSTRAINT uk_t_scm_sku_sn_01 UNIQUE (code)
);

ALTER TABLE t_scm_sku_sn
    ADD CONSTRAINT fk_t_scm_sku_sn_01
        FOREIGN KEY (sku_id) REFERENCES t_scm_sku (id) ON DELETE RESTRICT;

CREATE INDEX idx_t_scm_sku_sn_01 ON t_scm_sku_sn (sku_id, status);

COMMENT ON TABLE t_scm_sku_sn IS 'SKU序列号表';
COMMENT ON COLUMN t_scm_sku_sn.id IS 'ID';
COMMENT ON COLUMN t_scm_sku_sn.sku_id IS 'SKU ID';
COMMENT ON COLUMN t_scm_sku_sn.code IS '序列号，全局唯一';
COMMENT ON COLUMN t_scm_sku_sn.status IS '状态：IN_STOCK在库，SOLD已售，RETURNED已退';
COMMENT ON COLUMN t_scm_sku_sn.features IS '扩展特性JSON';
COMMENT ON COLUMN t_scm_sku_sn.create_by IS '创建人';
COMMENT ON COLUMN t_scm_sku_sn.create_time IS '创建时间';
COMMENT ON COLUMN t_scm_sku_sn.update_by IS '修改人';
COMMENT ON COLUMN t_scm_sku_sn.update_time IS '更新时间';