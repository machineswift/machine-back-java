DROP TABLE IF EXISTS t_biam_webhook_event_category;
CREATE TABLE t_biam_webhook_event_category
(
    id          VARCHAR(32) NOT NULL,
    parent_id   VARCHAR(32) NOT NULL,
    code        VARCHAR(32) NOT NULL,
    name        VARCHAR(32) NOT NULL,
    sort        BIGINT NOT NULL DEFAULT 0,
    create_by   VARCHAR(32) NOT NULL,
    create_time BIGINT NOT NULL,
    update_by   VARCHAR(32) NOT NULL,
    update_time BIGINT NOT NULL,
    CONSTRAINT pk_t_biam_webhook_event_category PRIMARY KEY (id),
    CONSTRAINT uk_t_biam_webhook_event_category_01 UNIQUE (code),
    CONSTRAINT uk_t_biam_webhook_event_category_02 UNIQUE (parent_id, name)
);

CREATE INDEX idx_t_biam_webhook_event_category_01 ON t_biam_webhook_event_category (create_time);

COMMENT ON TABLE t_biam_webhook_event_category IS 'webhook 事件分类表';
COMMENT ON COLUMN t_biam_webhook_event_category.id IS 'ID';
COMMENT ON COLUMN t_biam_webhook_event_category.parent_id IS '父ID';
COMMENT ON COLUMN t_biam_webhook_event_category.code IS '编码';
COMMENT ON COLUMN t_biam_webhook_event_category.name IS '名称';
COMMENT ON COLUMN t_biam_webhook_event_category.sort IS '排序，sort值大的排序靠前';
COMMENT ON COLUMN t_biam_webhook_event_category.create_by IS '创建人';
COMMENT ON COLUMN t_biam_webhook_event_category.create_time IS '创建时间';
COMMENT ON COLUMN t_biam_webhook_event_category.update_by IS '修改人';
COMMENT ON COLUMN t_biam_webhook_event_category.update_time IS '更新时间';


DROP TABLE IF EXISTS t_biam_webhook_event;
CREATE TABLE t_biam_webhook_event
(
    -- 基础标识
    id                  VARCHAR(32)  NOT NULL,
    category_id         VARCHAR(32)  NOT NULL,

    -- 事件信息
    code                VARCHAR(128)  NOT NULL,
    name                VARCHAR(64)  NOT NULL,
    status              VARCHAR(8)   NOT NULL DEFAULT 'ENABLE',
    payload_schema      JSONB,

    sort                BIGINT NOT NULL DEFAULT 0,
    description         VARCHAR(512),

    -- 审计字段
    create_by           VARCHAR(32)  NOT NULL,
    create_time         BIGINT       NOT NULL,
    update_by           VARCHAR(32)  NOT NULL,
    update_time         BIGINT       NOT NULL,

    CONSTRAINT pk_t_biam_webhook_event PRIMARY KEY (id),
    CONSTRAINT uk_t_biam_webhook_event_01 UNIQUE (code)
);

ALTER TABLE t_biam_webhook_event
    ADD CONSTRAINT fk_t_biam_webhook_event_01
        FOREIGN KEY (category_id)
            REFERENCES t_biam_webhook_event_category (id)
            ON DELETE RESTRICT
            ON UPDATE RESTRICT;

CREATE INDEX idx_t_biam_webhook_event_01 ON t_biam_webhook_event (category_id);
CREATE INDEX idx_t_biam_webhook_event_02 ON t_biam_webhook_event (create_time);

COMMENT ON TABLE t_biam_webhook_event IS 'Webhook 事件定义表';
COMMENT ON COLUMN t_biam_webhook_event.id IS 'ID';
COMMENT ON COLUMN t_biam_webhook_event.category_id IS 'webhook 事件分类ID（只能挂在叶子分类下）';
COMMENT ON COLUMN t_biam_webhook_event.code IS '事件编码';
COMMENT ON COLUMN t_biam_webhook_event.name IS '事件名称';
COMMENT ON COLUMN t_biam_webhook_event.status IS '状态';
COMMENT ON COLUMN t_biam_webhook_event.payload_schema IS '事件载荷结构定义（JSONB格式）';
COMMENT ON COLUMN t_biam_webhook_event.sort IS '排序，sort值大的排序靠前';
COMMENT ON COLUMN t_biam_webhook_event.description IS '事件描述';
COMMENT ON COLUMN t_biam_webhook_event.create_by IS '创建人';
COMMENT ON COLUMN t_biam_webhook_event.create_time IS '创建时间';
COMMENT ON COLUMN t_biam_webhook_event.update_by IS '修改人';
COMMENT ON COLUMN t_biam_webhook_event.update_time IS '更新时间';


DROP TABLE IF EXISTS t_biam_webhook_endpoint;
CREATE TABLE t_biam_webhook_endpoint
(
    -- 基础标识
    id                          VARCHAR(32)   NOT NULL,

    -- 基本信息
    code                        VARCHAR(32)   NOT NULL,
    name                        VARCHAR(64)   NOT NULL,
    status                      VARCHAR(8)    NOT NULL DEFAULT 'ENABLE',
    pause_flag                  BOOLEAN       NOT NULL DEFAULT FALSE,

    -- 关联主体
    client_id                   VARCHAR(32)   NOT NULL,

    -- 接收端配置
    endpoint_url                VARCHAR(512)  NOT NULL,
    endpoint_secret             VARCHAR(512),

    -- 重试策略
    retry_policy                JSONB,

    -- 备注
    description                 VARCHAR(512),

    -- 审计字段
    create_by                   VARCHAR(32)   NOT NULL,
    create_time                 BIGINT        NOT NULL,
    update_by                   VARCHAR(32)   NOT NULL,
    update_time                 BIGINT        NOT NULL,

    CONSTRAINT pk_t_biam_webhook_endpoint PRIMARY KEY (id),
    CONSTRAINT uk_t_biam_webhook_endpoint_01 UNIQUE (code),
    CONSTRAINT uk_t_biam_webhook_endpoint_02 UNIQUE (name)
);


CREATE INDEX idx_t_biam_webhook_endpoint_01 ON t_biam_webhook_endpoint (create_time);
CREATE INDEX idx_t_biam_webhook_endpoint_02 ON t_biam_webhook_endpoint (client_id);

COMMENT ON TABLE t_biam_webhook_endpoint IS 'Webhook 接收端配置表';
COMMENT ON COLUMN t_biam_webhook_endpoint.id IS 'ID';
COMMENT ON COLUMN t_biam_webhook_endpoint.code IS '接收端编码';
COMMENT ON COLUMN t_biam_webhook_endpoint.name IS '接收端名称';
COMMENT ON COLUMN t_biam_webhook_endpoint.status IS '配置状态，ENABLE:启用 DISABLE:禁用';
COMMENT ON COLUMN t_biam_webhook_endpoint.pause_flag IS '是否人工暂停投递，TRUE:暂停 FALSE:正常';
COMMENT ON COLUMN t_biam_webhook_endpoint.client_id IS '关联 OAuth2 客户端ID';
COMMENT ON COLUMN t_biam_webhook_endpoint.endpoint_url IS 'Webhook 接收地址';
COMMENT ON COLUMN t_biam_webhook_endpoint.endpoint_secret IS '签名密钥（加密存储）';
COMMENT ON COLUMN t_biam_webhook_endpoint.retry_policy IS '重试策略（JSONB）';
COMMENT ON COLUMN t_biam_webhook_endpoint.description IS '描述';
COMMENT ON COLUMN t_biam_webhook_endpoint.create_by IS '创建人';
COMMENT ON COLUMN t_biam_webhook_endpoint.create_time IS '创建时间';
COMMENT ON COLUMN t_biam_webhook_endpoint.update_by IS '修改人';
COMMENT ON COLUMN t_biam_webhook_endpoint.update_time IS '更新时间';


DROP TABLE IF EXISTS t_biam_webhook_event_category_subscription;

CREATE TABLE t_biam_webhook_event_category_subscription
(
    -- 基础标识
    id                  VARCHAR(32) NOT NULL,

    -- 关联主体
    webhook_endpoint_id VARCHAR(32) NOT NULL,
    category_id         VARCHAR(32) NOT NULL,

    -- 审计字段
    create_by           VARCHAR(32) NOT NULL,
    create_time         BIGINT      NOT NULL,
    update_by           VARCHAR(32) NOT NULL,
    update_time         BIGINT      NOT NULL,

    CONSTRAINT pk_t_biam_webhook_event_category_subscription PRIMARY KEY (id),
    CONSTRAINT uk_t_biam_webhook_event_category_subscription_01 UNIQUE (webhook_endpoint_id, category_id)
);

ALTER TABLE t_biam_webhook_event_category_subscription
    ADD CONSTRAINT fk_t_biam_webhook_event_category_subscription_01
        FOREIGN KEY (webhook_endpoint_id)
            REFERENCES t_biam_webhook_endpoint (id)
            ON DELETE RESTRICT
            ON UPDATE RESTRICT;

ALTER TABLE t_biam_webhook_event_category_subscription
    ADD CONSTRAINT fk_t_biam_webhook_event_category_subscription_02
        FOREIGN KEY (category_id)
            REFERENCES t_biam_webhook_event_category (id)
            ON DELETE RESTRICT
            ON UPDATE RESTRICT;

CREATE INDEX idx_t_biam_webhook_event_category_subscription_01
    ON t_biam_webhook_event_category_subscription (category_id);

CREATE INDEX idx_t_biam_webhook_event_category_subscription_02
    ON t_biam_webhook_event_category_subscription (webhook_endpoint_id);

COMMENT ON TABLE t_biam_webhook_event_category_subscription IS 'Webhook 事件分类订阅关系表';
COMMENT ON COLUMN t_biam_webhook_event_category_subscription.id IS 'ID';
COMMENT ON COLUMN t_biam_webhook_event_category_subscription.webhook_endpoint_id IS 'Webhook 接收端ID';
COMMENT ON COLUMN t_biam_webhook_event_category_subscription.category_id IS '事件分类ID';
COMMENT ON COLUMN t_biam_webhook_event_category_subscription.create_by IS '创建人';
COMMENT ON COLUMN t_biam_webhook_event_category_subscription.create_time IS '创建时间';
COMMENT ON COLUMN t_biam_webhook_event_category_subscription.update_by IS '修改人';
COMMENT ON COLUMN t_biam_webhook_event_category_subscription.update_time IS '更新时间';

DROP TABLE IF EXISTS t_biam_webhook_event_subscription;
CREATE TABLE t_biam_webhook_event_subscription
(
    -- 基础标识
    id                      VARCHAR(32)  NOT NULL,

    -- 关联主体
    webhook_endpoint_id     VARCHAR(32)  NOT NULL,
    event_id                VARCHAR(32)  NOT NULL,

    -- 订阅动作
    action                  VARCHAR(16)  NOT NULL DEFAULT 'SUBSCRIBE',

    -- 审计字段
    create_by               VARCHAR(32)  NOT NULL,
    create_time             BIGINT       NOT NULL,
    update_by               VARCHAR(32)  NOT NULL,
    update_time             BIGINT       NOT NULL,

    CONSTRAINT pk_t_biam_webhook_event_subscription PRIMARY KEY (id),
    CONSTRAINT uk_t_biam_webhook_event_subscription_01 UNIQUE (webhook_endpoint_id, event_id)
);

ALTER TABLE t_biam_webhook_event_subscription
    ADD CONSTRAINT fk_t_biam_webhook_event_subscription_01
        FOREIGN KEY (webhook_endpoint_id)
            REFERENCES t_biam_webhook_endpoint (id)
            ON DELETE RESTRICT
            ON UPDATE RESTRICT;

ALTER TABLE t_biam_webhook_event_subscription
    ADD CONSTRAINT fk_t_biam_webhook_event_subscription_02
        FOREIGN KEY (event_id)
            REFERENCES t_biam_webhook_event (id)
            ON DELETE RESTRICT
            ON UPDATE RESTRICT;

CREATE INDEX idx_t_biam_webhook_event_subscription_01 ON t_biam_webhook_event_subscription (webhook_endpoint_id);
CREATE INDEX idx_t_biam_webhook_event_subscription_02 ON t_biam_webhook_event_subscription (event_id);

COMMENT ON TABLE t_biam_webhook_event_subscription IS 'Webhook 事件订阅关系表';
COMMENT ON COLUMN t_biam_webhook_event_subscription.id IS 'ID';
COMMENT ON COLUMN t_biam_webhook_event_subscription.webhook_endpoint_id IS 'Webhook 接收端ID';
COMMENT ON COLUMN t_biam_webhook_event_subscription.event_id IS '事件定义ID';
COMMENT ON COLUMN t_biam_webhook_event_subscription.action IS '订阅动作';
COMMENT ON COLUMN t_biam_webhook_event_subscription.create_by IS '创建人';
COMMENT ON COLUMN t_biam_webhook_event_subscription.create_time IS '创建时间';
COMMENT ON COLUMN t_biam_webhook_event_subscription.update_by IS '修改人';
COMMENT ON COLUMN t_biam_webhook_event_subscription.update_time IS '更新时间';


DROP TABLE IF EXISTS t_biam_webhook_event_record;
CREATE TABLE t_biam_webhook_event_record
(
    -- 基础标识
    id                      VARCHAR(32)   NOT NULL,

    -- 事件快照
    event_code              VARCHAR(128)  NOT NULL,
    event_key               VARCHAR(32)   NOT NULL,

    message_id              VARCHAR(64)   NOT NULL,
    trace_id                VARCHAR(64),
    event_time              BIGINT        NOT NULL,
    payload                 JSONB         NOT NULL,

    -- 审计字段
    create_by               VARCHAR(32)   NOT NULL,
    create_time             BIGINT        NOT NULL,
    update_by               VARCHAR(32)   NOT NULL,
    update_time             BIGINT        NOT NULL,

    CONSTRAINT pk_t_biam_webhook_event_record PRIMARY KEY (id),
    CONSTRAINT uk_t_biam_webhook_event_record_01 UNIQUE (event_key)
);

CREATE INDEX idx_t_biam_webhook_event_record_01 ON t_biam_webhook_event_record (event_code, create_time);
CREATE INDEX idx_t_biam_webhook_event_record_02 ON t_biam_webhook_event_record (create_time);

COMMENT ON TABLE t_biam_webhook_event_record IS 'Webhook 事件记录表（事件事实快照，幂等键为 event_key）';
COMMENT ON COLUMN t_biam_webhook_event_record.id IS 'ID';
COMMENT ON COLUMN t_biam_webhook_event_record.event_code IS '事件编码（EventTypeEnum），事件触发时快照';
COMMENT ON COLUMN t_biam_webhook_event_record.event_key IS '业务事件唯一标识，投递幂等键';
COMMENT ON COLUMN t_biam_webhook_event_record.message_id IS '原始 MQ 消息ID（Broker 生成，用于与控制台对账）';
COMMENT ON COLUMN t_biam_webhook_event_record.trace_id IS '链路追踪ID';
COMMENT ON COLUMN t_biam_webhook_event_record.event_time IS '事件发生时间（毫秒时间戳）';
COMMENT ON COLUMN t_biam_webhook_event_record.payload IS '事件载荷快照（JSONB）';
COMMENT ON COLUMN t_biam_webhook_event_record.create_by IS '创建人';
COMMENT ON COLUMN t_biam_webhook_event_record.create_time IS '创建时间';
COMMENT ON COLUMN t_biam_webhook_event_record.update_by IS '修改人';
COMMENT ON COLUMN t_biam_webhook_event_record.update_time IS '更新时间';


DROP TABLE IF EXISTS t_biam_webhook_delivery_task;
CREATE TABLE t_biam_webhook_delivery_task
(
    -- 基础标识
    id                      VARCHAR(32)   NOT NULL,

    -- 关联主体
    event_record_id         VARCHAR(32)   NOT NULL,
    webhook_endpoint_id     VARCHAR(32)   NOT NULL,

    -- 事件筛选维度
    event_code              VARCHAR(128)  NOT NULL,

    -- 投递状态
    status                  VARCHAR(16)   NOT NULL DEFAULT 'PENDING',
    attempt_count           INT           NOT NULL DEFAULT 0,
    last_attempt_time       BIGINT,
    next_retry_time         BIGINT,
    success_time            BIGINT,

    -- 审计字段
    create_by               VARCHAR(32)   NOT NULL,
    create_time             BIGINT        NOT NULL,
    update_by               VARCHAR(32)   NOT NULL,
    update_time             BIGINT        NOT NULL,

    CONSTRAINT pk_t_biam_webhook_delivery_task PRIMARY KEY (id),
    CONSTRAINT uk_t_biam_webhook_delivery_task_01 UNIQUE (webhook_endpoint_id, event_record_id)
);

CREATE INDEX idx_t_biam_webhook_delivery_task_01 ON t_biam_webhook_delivery_task (event_record_id);
CREATE INDEX idx_t_biam_webhook_delivery_task_02 ON t_biam_webhook_delivery_task (create_time,status);
CREATE INDEX idx_t_biam_webhook_delivery_task_03 ON t_biam_webhook_delivery_task (status,create_time);
CREATE INDEX idx_t_biam_webhook_delivery_task_04 ON t_biam_webhook_delivery_task (event_code,create_time);
CREATE INDEX idx_t_biam_webhook_delivery_task_05 ON t_biam_webhook_delivery_task (status,next_retry_time);

COMMENT ON TABLE t_biam_webhook_delivery_task IS 'Webhook 投递任务表（载荷不落本表，按 event_record_id 关联事件记录）';
COMMENT ON COLUMN t_biam_webhook_delivery_task.id IS 'ID';
COMMENT ON COLUMN t_biam_webhook_delivery_task.event_record_id IS '事件记录ID（t_biam_webhook_event_record.id）';
COMMENT ON COLUMN t_biam_webhook_delivery_task.webhook_endpoint_id IS 'Webhook 接收端ID';
COMMENT ON COLUMN t_biam_webhook_delivery_task.event_code IS '事件编码快照，列表与统计的筛选维度（事件载荷/事件标识见 t_biam_webhook_event_record）';
COMMENT ON COLUMN t_biam_webhook_delivery_task.status IS '投递任务状态，PENDING:待投递 SUCCESS:成功 FAILED:失败 EXPIRED:已过期 CANCELED:已取消 PAUSED:已暂停（接收端不可投递，恢复后可续投）';
COMMENT ON COLUMN t_biam_webhook_delivery_task.attempt_count IS '已执行的 HTTP 请求次数';
COMMENT ON COLUMN t_biam_webhook_delivery_task.last_attempt_time IS '最近一次投递时间';
COMMENT ON COLUMN t_biam_webhook_delivery_task.next_retry_time IS '下一次重试时间（用于识别消息丢失的卡死任务）';
COMMENT ON COLUMN t_biam_webhook_delivery_task.success_time IS '投递成功时间';
COMMENT ON COLUMN t_biam_webhook_delivery_task.create_by IS '创建人';
COMMENT ON COLUMN t_biam_webhook_delivery_task.create_time IS '创建时间';
COMMENT ON COLUMN t_biam_webhook_delivery_task.update_by IS '修改人';
COMMENT ON COLUMN t_biam_webhook_delivery_task.update_time IS '更新时间';


DROP TABLE IF EXISTS t_biam_webhook_delivery_attempt;
CREATE TABLE t_biam_webhook_delivery_attempt
(
    -- 基础标识
    id                      VARCHAR(32)   NOT NULL,

    -- 关联主体
    delivery_task_id        VARCHAR(32)   NOT NULL,
    webhook_endpoint_id     VARCHAR(32)   NOT NULL,

    -- 执行信息
    attempt_no              INT           NOT NULL,
    attempt_type            VARCHAR(16)   NOT NULL DEFAULT 'NORMAL',

    -- 请求信息
    request_time            BIGINT        NOT NULL,
    request_id              VARCHAR(64),
    trace_id                VARCHAR(64),

    -- 响应信息
    response_time           BIGINT,
    duration_ms             BIGINT,
    response_status         INT,
    response_body           TEXT,

    -- 执行结果
    result                  VARCHAR(16)   NOT NULL DEFAULT 'RUNNING',
    error_message           TEXT,

    -- 审计字段
    create_by               VARCHAR(32)   NOT NULL DEFAULT 'SYSTEM',
    create_time             BIGINT        NOT NULL,
    update_by               VARCHAR(32)   NOT NULL DEFAULT 'SYSTEM',
    update_time             BIGINT        NOT NULL,

    CONSTRAINT pk_t_biam_webhook_delivery_attempt PRIMARY KEY (id),
    CONSTRAINT uk_t_biam_webhook_delivery_attempt_01 UNIQUE (delivery_task_id, attempt_no),
    CONSTRAINT ck_t_biam_webhook_delivery_attempt_01 CHECK (attempt_no > 0),
    CONSTRAINT ck_t_biam_webhook_delivery_attempt_02
        CHECK (attempt_type IN ('NORMAL', 'RETRY', 'PROBE', 'MANUAL')),
    CONSTRAINT ck_t_biam_webhook_delivery_attempt_03
        CHECK (result IN ('RUNNING', 'SUCCESS', 'FAILED', 'TIMEOUT', 'SKIPPED')),
    CONSTRAINT ck_t_biam_webhook_delivery_attempt_04
        CHECK (duration_ms IS NULL OR duration_ms >= 0)
);

ALTER TABLE t_biam_webhook_delivery_attempt
    ADD CONSTRAINT fk_t_biam_webhook_delivery_attempt_01
        FOREIGN KEY (delivery_task_id)
            REFERENCES t_biam_webhook_delivery_task (id)
            ON DELETE RESTRICT
            ON UPDATE RESTRICT;

ALTER TABLE t_biam_webhook_delivery_attempt
    ADD CONSTRAINT fk_t_biam_webhook_delivery_attempt_02
        FOREIGN KEY (webhook_endpoint_id)
            REFERENCES t_biam_webhook_endpoint (id)
            ON DELETE RESTRICT
            ON UPDATE RESTRICT;

CREATE INDEX idx_t_biam_webhook_delivery_attempt_01
    ON t_biam_webhook_delivery_attempt (request_time);
CREATE INDEX idx_t_biam_webhook_delivery_attempt_02
    ON t_biam_webhook_delivery_attempt (delivery_task_id);
CREATE INDEX idx_t_biam_webhook_delivery_attempt_03
    ON t_biam_webhook_delivery_attempt (webhook_endpoint_id);
CREATE INDEX idx_t_biam_webhook_delivery_attempt_04
    ON t_biam_webhook_delivery_attempt (create_time);

COMMENT ON TABLE t_biam_webhook_delivery_attempt IS 'Webhook 投递执行记录表';
COMMENT ON COLUMN t_biam_webhook_delivery_attempt.id IS 'ID';
COMMENT ON COLUMN t_biam_webhook_delivery_attempt.delivery_task_id IS '投递任务ID';
COMMENT ON COLUMN t_biam_webhook_delivery_attempt.webhook_endpoint_id IS 'Webhook 接收端ID';
COMMENT ON COLUMN t_biam_webhook_delivery_attempt.attempt_no IS '执行序号，从1开始递增';
COMMENT ON COLUMN t_biam_webhook_delivery_attempt.attempt_type IS '执行类型，NORMAL:首次投递 RETRY:重试 PROBE:探测 MANUAL:人工触发';
COMMENT ON COLUMN t_biam_webhook_delivery_attempt.request_time IS '请求发起时间（毫秒时间戳）';
COMMENT ON COLUMN t_biam_webhook_delivery_attempt.request_id IS '请求唯一标识，用于与接收端对账';
COMMENT ON COLUMN t_biam_webhook_delivery_attempt.trace_id IS '链路追踪ID，用于在链路系统定位本次投递';
COMMENT ON COLUMN t_biam_webhook_delivery_attempt.response_time IS '响应接收时间（毫秒时间戳）';
COMMENT ON COLUMN t_biam_webhook_delivery_attempt.duration_ms IS '单次 HTTP 请求耗时（毫秒）';
COMMENT ON COLUMN t_biam_webhook_delivery_attempt.response_status IS 'HTTP 响应状态码';
COMMENT ON COLUMN t_biam_webhook_delivery_attempt.response_body IS '响应体（敏感字段需脱敏）';
COMMENT ON COLUMN t_biam_webhook_delivery_attempt.result IS '执行结果，RUNNING:执行中 SUCCESS:成功 FAILED:失败 TIMEOUT:超时 SKIPPED:跳过';
COMMENT ON COLUMN t_biam_webhook_delivery_attempt.error_message IS '错误信息';
COMMENT ON COLUMN t_biam_webhook_delivery_attempt.create_by IS '创建人';
COMMENT ON COLUMN t_biam_webhook_delivery_attempt.create_time IS '创建时间';
COMMENT ON COLUMN t_biam_webhook_delivery_attempt.update_by IS '修改人';
COMMENT ON COLUMN t_biam_webhook_delivery_attempt.update_time IS '更新时间';



DROP TABLE IF EXISTS t_biam_webhook_circuit_breaker;
CREATE TABLE t_biam_webhook_circuit_breaker
(
    -- 基础标识
    id                          VARCHAR(32)   NOT NULL,

    -- 关联主体
    webhook_endpoint_id         VARCHAR(32)   NOT NULL,

    -- 熔断状态
    circuit_state               VARCHAR(16)   NOT NULL DEFAULT 'CLOSED',
    open_count                  INT           NOT NULL DEFAULT 0,
    opened_at                   BIGINT,
    consecutive_failures        INT           NOT NULL DEFAULT 0,
    consecutive_successes       INT           NOT NULL DEFAULT 0,
    half_open_calls             INT           NOT NULL DEFAULT 0,

    -- 熔断阈值配置
    failure_threshold           INT           NOT NULL DEFAULT 5,
    failure_rate_threshold      NUMERIC(5,2)  NOT NULL DEFAULT 50.00,
    minimum_request_count       INT           NOT NULL DEFAULT 10,
    failure_window_seconds      INT           NOT NULL DEFAULT 60,
    open_duration_seconds       INT           NOT NULL DEFAULT 60,

    -- 半开探测配置
    half_open_max_calls         INT           NOT NULL DEFAULT 2,
    half_open_success_threshold INT           NOT NULL DEFAULT 2,
    half_open_failure_threshold INT           NOT NULL DEFAULT 1,

    -- 最近一次结果
    last_failure_time           BIGINT,
    last_success_time           BIGINT,
    last_failure_reason         VARCHAR(512),

    -- 乐观锁
    version                     BIGINT        NOT NULL DEFAULT 0,

    -- 审计字段
    create_by                   VARCHAR(32)   NOT NULL DEFAULT 'SYSTEM',
    create_time                 BIGINT        NOT NULL,
    update_by                   VARCHAR(32)   NOT NULL DEFAULT 'SYSTEM',
    update_time                 BIGINT        NOT NULL,

    CONSTRAINT pk_t_biam_webhook_circuit_breaker PRIMARY KEY (id),
    CONSTRAINT uk_t_biam_webhook_circuit_breaker_01 UNIQUE (webhook_endpoint_id),
    CONSTRAINT ck_t_biam_webhook_circuit_breaker_01 CHECK (failure_threshold > 0),
    CONSTRAINT ck_t_biam_webhook_circuit_breaker_02 CHECK (half_open_max_calls > 0),
    CONSTRAINT ck_t_biam_webhook_circuit_breaker_03
        CHECK (failure_rate_threshold >= 0 AND failure_rate_threshold <= 100),
    CONSTRAINT ck_t_biam_webhook_circuit_breaker_04
        CHECK (circuit_state IN ('CLOSED', 'OPEN', 'HALF_OPEN')),
    CONSTRAINT ck_t_biam_webhook_circuit_breaker_05 CHECK (open_duration_seconds > 0),
    CONSTRAINT ck_t_biam_webhook_circuit_breaker_06 CHECK (failure_window_seconds > 0),
    CONSTRAINT ck_t_biam_webhook_circuit_breaker_07 CHECK (minimum_request_count > 0)
);

ALTER TABLE t_biam_webhook_circuit_breaker
    ADD CONSTRAINT fk_t_biam_webhook_circuit_breaker_01
        FOREIGN KEY (webhook_endpoint_id)
            REFERENCES t_biam_webhook_endpoint (id)
            ON DELETE RESTRICT
            ON UPDATE RESTRICT;

CREATE INDEX idx_t_biam_webhook_circuit_breaker_01
    ON t_biam_webhook_circuit_breaker (circuit_state, opened_at);

COMMENT ON TABLE t_biam_webhook_circuit_breaker IS 'Webhook 熔断器状态表（RocketMQ 场景）';
COMMENT ON COLUMN t_biam_webhook_circuit_breaker.id IS 'ID';
COMMENT ON COLUMN t_biam_webhook_circuit_breaker.webhook_endpoint_id IS 'Webhook 接收端ID';
COMMENT ON COLUMN t_biam_webhook_circuit_breaker.circuit_state IS '熔断状态';
COMMENT ON COLUMN t_biam_webhook_circuit_breaker.open_count IS '熔断次数，每次从 HALF_OPEN 回到 OPEN 时递增';
COMMENT ON COLUMN t_biam_webhook_circuit_breaker.opened_at IS '最近一次进入 OPEN/HALF_OPEN 的时间（毫秒时间戳）';
COMMENT ON COLUMN t_biam_webhook_circuit_breaker.consecutive_failures IS '连续失败次数，成功时清零';
COMMENT ON COLUMN t_biam_webhook_circuit_breaker.consecutive_successes IS '连续成功次数，失败时清零';
COMMENT ON COLUMN t_biam_webhook_circuit_breaker.half_open_calls IS '半开状态下已放行且未回执的探测请求数';
COMMENT ON COLUMN t_biam_webhook_circuit_breaker.failure_threshold IS '连续失败阈值，达到后进入 OPEN';
COMMENT ON COLUMN t_biam_webhook_circuit_breaker.failure_rate_threshold IS '失败率阈值（%），窗口内失败率超过后进入 OPEN';
COMMENT ON COLUMN t_biam_webhook_circuit_breaker.minimum_request_count IS '触发失败率判断的最小请求数，避免小样本误判';
COMMENT ON COLUMN t_biam_webhook_circuit_breaker.failure_window_seconds IS '失败率统计窗口（秒）';
COMMENT ON COLUMN t_biam_webhook_circuit_breaker.open_duration_seconds IS 'OPEN 状态持续时间（秒），到期后进入 HALF_OPEN';
COMMENT ON COLUMN t_biam_webhook_circuit_breaker.half_open_max_calls IS 'HALF_OPEN 状态下允许的最大探测请求数';
COMMENT ON COLUMN t_biam_webhook_circuit_breaker.half_open_success_threshold IS 'HALF_OPEN 探测成功数达到后恢复为 CLOSED';
COMMENT ON COLUMN t_biam_webhook_circuit_breaker.half_open_failure_threshold IS 'HALF_OPEN 探测失败数达到后回到 OPEN';
COMMENT ON COLUMN t_biam_webhook_circuit_breaker.last_failure_time IS '最近一次失败时间（毫秒时间戳）';
COMMENT ON COLUMN t_biam_webhook_circuit_breaker.last_success_time IS '最近一次成功时间（毫秒时间戳）';
COMMENT ON COLUMN t_biam_webhook_circuit_breaker.last_failure_reason IS '最近一次失败原因';
COMMENT ON COLUMN t_biam_webhook_circuit_breaker.version IS '乐观锁版本号，每次更新递增';
COMMENT ON COLUMN t_biam_webhook_circuit_breaker.create_by IS '创建人，系统自动创建时填 SYSTEM';
COMMENT ON COLUMN t_biam_webhook_circuit_breaker.create_time IS '创建时间（毫秒时间戳）';
COMMENT ON COLUMN t_biam_webhook_circuit_breaker.update_by IS '修改人，系统自动更新时填 SYSTEM';
COMMENT ON COLUMN t_biam_webhook_circuit_breaker.update_time IS '更新时间（毫秒时间戳）';