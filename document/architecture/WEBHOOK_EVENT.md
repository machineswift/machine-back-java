# 🔗 Webhook事件推送规范

## 📋 概述

Webhook是一种HTTP回调机制，当系统中发生特定事件时，会自动向配置的URL发送HTTP POST请求，实现系统间的实时数据同步。

## 🚀 快速开始

### 📡 服务端开发

#### 请求方式
```http
POST
```

#### 请求地址
```text
{您的应用服务地址}/machine/web_hook/call_back
```

#### 请求参数

| 字段          | 名称   | 是否必须 | 类型     | 说明              |
|-------------|------|------|--------|-----------------|
| `eventType` | 事件编码 | ✅    | String | 事件类型，参考事件编码表    |
| `eventTime` | 事件时间 | ✅    | Long   | 事件发生时间（Unix时间戳） |
| `messageId` | 消息ID | ✅    | String | 消息唯一标识          |
| `traceId`   | 追踪ID | ✅    | String | 请求链路追踪ID        |
| `data`      | 消息体  | ✅    | Object | 事件相关数据          |

#### 请求示例

```json
{
    "eventType": "IAM_ORGANIZATION_CREATE",
    "eventTime": 1699783200000,
    "messageId": "0043e38nhf734a44b6ii3cee0ccctgfr",
    "traceId": "0043e38f96734a44b6ii3cee0cccf5a5",
    "data": {
        "id": "7ec2daf9dcd44115adfde63c78add018"
    }
}
```

#### 响应参数

| 字段          | 名称   | 是否必须 | 类型      | 说明            |
|-------------|------|------|---------|---------------|
| `status`    | 状态码  | ✅    | Integer | HTTP状态码       |
| `code`      | 编码   | ✅    | String  | 业务状态码         |
| `message`   | 信息   | ❌    | String  | 响应消息          |
| `timestamp` | 时间戳  | ✅    | Long    | 响应时间（Unix时间戳） |
| `traceId`   | 追踪ID | ✅    | String  | 请求追踪ID        |

#### 响应示例

```json
{
    "status": 200,
    "code": "SUCCESS",
    "message": "操作成功",
    "timestamp": 1733216514506,
    "traceId": "0043e38f96734a44b6ii3cee0cccf5a5"
}
```

## 🔧 技术实现

### 📦 Java实现示例

#### 控制器实现

```java
@Slf4j
@RestController
@RequestMapping("machine/web_hook")
public class WebhookController {

    @Value("${webhook.aes-key}")
    private String secret;

    @PostMapping("call_back")
    public WebhookResponseBody callBack(@RequestBody String encryptBody) {
        Long timestamp = System.currentTimeMillis();
        log.info("接收到Webhook回调数据, encryptBody={}", JSONUtil.toJsonStr(encryptBody));

        try {
            // 解密请求体
            String decrypt = AESUtil.decrypt(encryptBody, AESUtil.reconstructSecretKey(secret));
            WebhookEventRequestBody requestBody = JSONUtil.toBean(decrypt, WebhookEventRequestBody.class);

            // 处理业务逻辑
            processWebhookEvent(requestBody);

            // 构建响应
        WebhookResponseBody responseBody = new WebhookResponseBody();
        responseBody.setStatus(HttpStatus.OK.value());
        responseBody.setCode("SUCCESS");
        responseBody.setTimestamp(timestamp);
        responseBody.setTraceId(requestBody.getTraceId());

            log.info("成功处理Webhook回调数据, body={}", JSONUtil.toJsonStr(requestBody));
        return responseBody;

        } catch (Exception e) {
            log.error("处理Webhook回调失败", e);
            throw new BusinessException("WEBHOOK_PROCESS_ERROR", "处理Webhook回调失败", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private void processWebhookEvent(WebhookEventRequestBody requestBody) {
        // 根据事件类型处理不同的业务逻辑
        switch (requestBody.getEventType()) {
            case IAM_ORGANIZATION_CREATE:
                handleOrganizationCreate(requestBody);
                break;
            case IAM_USER_CREATE:
                handleUserCreate(requestBody);
                break;
            // 其他事件处理...
            default:
                log.warn("未知的事件类型: {}", requestBody.getEventType());
        }
    }
}
```

#### 请求参数类

```java
@Data
@Schema
@NoArgsConstructor
public class WebhookEventRequestBody<T> {

    private String clientId;

    @NotNull(message = "事件类型不能为空")
    @Schema(description = "事件类型")
    private EventTypeEnum eventType;

    @NotNull(message = "事件发生的时间不能为空")
    @Schema(description = "事件发生的时间")
    private Long eventTime;

    @NotBlank(message = "消息Id不能为空")
    @Schema(description = "消息Id")
    private String messageId;

    @NotBlank(message = "traceId不能为空")
    @Schema(description = "traceId")
    private String traceId;

    @NotNull(message = "数据不能为空")
    @Schema(description = "数据")
    private T data;
}
```

#### 响应参数类

```java
@Data
@NoArgsConstructor
public class WebhookResponseBody {

    @Schema(description = "状态码")
    private Integer status;

    @Schema(description = "编码")
    private String code;

    @Schema(description = "消息内容")
    private String message;

    @Schema(description = "接收到消息的时间")
    private Long timestamp;

    @Schema(description = "traceId")
    private String traceId;
}
```

### 🔐 加解密工具类

```java
public class AESUtil {

    private static final String AES = "AES";
    private static final String CHARSET = "UTF-8";

    /**
     * 生成密钥
     */
    @SneakyThrows
    public static String generateSecretKey(String secret) {
        SecureRandom secureRandom = new SecureRandom(secret.getBytes(CHARSET));
        KeyGenerator kg = KeyGenerator.getInstance(AES);
        kg.init(256, secureRandom);
        return Base64.encode(kg.generateKey().getEncoded());
    }

    /**
     * 反向生成SecretKey
     */
    @SneakyThrows
    public static SecretKey reconstructSecretKey(String encodedBase64Key) {
        byte[] decodedKey = Base64.decode(encodedBase64Key);
        return new SecretKeySpec(decodedKey, 0, decodedKey.length, AES);
    }

    /**
     * 加密
     */
    @SneakyThrows
    public static String encrypt(String data, SecretKey key) {
        Cipher cipher = Cipher.getInstance(AES);
        cipher.init(Cipher.ENCRYPT_MODE, key);
        byte[] encryptedData = cipher.doFinal(data.getBytes(CHARSET));
        return Base64.encode(encryptedData);
    }

    /**
     * 解密
     */
    @SneakyThrows
    public static String decrypt(String encryptedData, SecretKey key) {
        Cipher cipher = Cipher.getInstance(AES);
        cipher.init(Cipher.DECRYPT_MODE, key);
        byte[] decodedData = Base64.decode(encryptedData);
        byte[] decryptedData = cipher.doFinal(decodedData);
        return new String(decryptedData, CHARSET);
    }
}
```

## 📋 事件类型定义

> 以下事件编码以 `machine-self-sdk` 中的 `EventTypeEnum` 为准；新增或调整事件时需同步该枚举。

### 🔐 IAM模块事件

#### 组织管理事件

| 事件名称    | 事件编码                                | 消息体             | 说明       |
|---------|-------------------------------------|-----------------|----------|
| 创建组织    | `BIAM_ORGANIZATION_CREATE`           | `{"id":"组织ID"}` | 组织创建完成   |
| 删除组织    | `BIAM_ORGANIZATION_DELETE`           | `{"id":"组织ID"}` | 组织删除完成   |
| 修改组织    | `BIAM_ORGANIZATION_UPDATE`           | `{"id":"组织ID"}` | 组织信息修改   |
| 修改组织父ID | `BIAM_ORGANIZATION_UPDATE_PARENT_ID` | `{"id":"组织ID"}` | 组织层级关系变更 |

#### 权限管理事件

| 事件名称   | 事件编码                           | 消息体                               | 说明     |
|--------|--------------------------------|-----------------------------------|--------|
| 创建权限   | `BIAM_PERMISSION_CREATE`        | `{"id":"权限ID"}`                   | 权限创建完成 |
| 删除权限   | `BIAM_PERMISSION_DELETE`        | `{"id":"权限ID"}`                   | 权限删除完成 |
| 修改权限   | `BIAM_PERMISSION_UPDATE`        | `{"id":"权限ID"}`                   | 权限信息修改 |

#### 角色管理事件

| 事件名称   | 事件编码                     | 消息体                               | 说明     |
|--------|--------------------------|-----------------------------------|--------|
| 创建角色   | `BIAM_ROLE_CREATE`        | `{"id":"角色ID"}`                   | 角色创建完成 |
| 删除角色   | `BIAM_ROLE_DELETE`        | `{"id":"角色ID"}`                   | 角色删除完成 |
| 修改角色   | `BIAM_ROLE_UPDATE`        | `{"id":"角色ID"}`                   | 角色信息修改 |
| 修改角色状态 | `BIAM_ROLE_UPDATE_STATUS` | `{"id":"角色ID","status":"ENABLE"}` | 角色状态变更 |

#### 用户管理事件

| 事件名称     | 事件编码                       | 消息体                               | 说明       |
|----------|----------------------------|-----------------------------------|----------|
| 创建用户     | `BIAM_USER_CREATE`          | `{"id":"用户ID"}`                   | 用户创建完成   |
| 删除用户     | `BIAM_USER_DELETE`          | `{"id":"用户ID"}`                   | 用户删除完成   |
| 修改用户手机号  | `BIAM_USER_UPDATE_PHONE`    | `{"id":"用户ID","phone":"手机号"}`     | 用户手机号变更  |
| 修改用户密码   | `BIAM_USER_UPDATE_PASSWORD` | `{"id":"用户ID"}`                   | 用户密码修改   |
| 修改用户基础信息 | `BIAM_USER_UPDATE_BASE`     | `{"id":"用户ID"}`                   | 用户基础信息修改 |
| 修改用户角色信息 | `BIAM_USER_UPDATE_ROLE`     | `{"id":"用户ID"}`                   | 用户角色关系变更 |
| 修改用户关联组织 | `BIAM_USER_UPDATE_ORGANIZATION` | `{"id":"用户ID"}`               | 用户组织关系变更 |
| 用户状态变更   | `BIAM_USER_UPDATE_STATUS`   | `{"id":"用户ID","status":"ENABLE"}` | 用户状态变更   |

### 📊 DATA模块事件

#### 公司员工事件

| 事件名称       | 事件编码                                  | 消息体                                          | 说明       |
|------------|---------------------------------------|----------------------------------------------|----------|
| 公司员工创建     | `DATA_COMPANY_EMPLOYEE_CREATE`        | `{"id":"员工ID"}`                              | 公司员工创建完成 |
| 公司员工删除     | `DATA_COMPANY_EMPLOYEE_DELETE`        | `{"id":"员工ID"}`                              | 公司员工删除完成 |
| 公司员工修改基本信息 | `DATA_COMPANY_EMPLOYEE_UPDATE_BASE`   | `{"id":"员工ID"}`                              | 员工基本信息修改 |
| 公司员工修改状态   | `DATA_COMPANY_EMPLOYEE_UPDATE_STATUS` | `{"id":"员工ID","employeeStatus":"FULL_TIME"}` | 员工状态变更   |

#### 门店员工事件

| 事件名称       | 事件编码                                           | 消息体                                          | 说明        |
|------------|------------------------------------------------|----------------------------------------------|-----------|
| 门店员工创建     | `DATA_SHOP_EMPLOYEE_CREATE`                    | `{"id":"员工ID"}`                              | 门店员工创建完成  |
| 门店员工删除     | `DATA_SHOP_EMPLOYEE_DELETE`                    | `{"id":"员工ID"}`                              | 门店员工删除完成  |
| 修改门店员工身份证  | `DATA_SHOP_EMPLOYEE_UPDATE_IDENTITY_CARD`      | `{"id":"员工ID"}`                              | 员工身份证信息修改 |
| 修改门店员工健康证  | `DATA_SHOP_EMPLOYEE_UPDATE_HEALTH_CERTIFICATE` | `{"id":"员工ID"}`                              | 员工健康证信息修改 |
| 门店员工修改基础信息 | `DATA_SHOP_EMPLOYEE_UPDATE_BASE`               | `{"id":"员工ID"}`                              | 员工基础信息修改  |
| 门店员工修改状态   | `DATA_SHOP_EMPLOYEE_UPDATE_STATUS`             | `{"id":"员工ID","employeeStatus":"FULL_TIME"}` | 员工状态变更    |

#### 加盟商事件

| 事件名称      | 事件编码                                   | 消息体                                | 说明         |
|-----------|----------------------------------------|------------------------------------|------------|
| 创建加盟商     | `DATA_FRANCHISEE_CREATE`               | `{"id":"加盟商ID"}`                   | 加盟商创建完成    |
| 加盟商删除     | `DATA_FRANCHISEE_DELETE`               | `{"id":"加盟商ID"}`                   | 加盟商删除完成    |
| 修改加盟商身份证  | `DATA_FRANCHISEE_UPDATE_IDENTITY_CARD` | `{"id":"加盟商ID"}`                   | 加盟商身份证信息修改 |
| 修改加盟商健康证  | `DATA_FRANCHISEE_UPDATE_HEALTH_CERTIFICATE` | `{"id":"加盟商ID"}`              | 加盟商健康证信息修改 |
| 修改加盟商基础信息 | `DATA_FRANCHISEE_UPDATE_BASE`          | `{"id":"加盟商ID"}`                   | 加盟商基础信息修改  |
| 加盟商绑定门店   | `DATA_FRANCHISEE_BIND_SHOP`            | `{"id":"加盟商ID","shopCode":"门店编码"}` | 加盟商与门店绑定   |
| 加盟商解绑门店   | `DATA_FRANCHISEE_UNBIND_SHOP`          | `{"id":"加盟商ID","shopCode":"门店编码"}` | 加盟商与门店解绑   |
| 加盟商修改状态   | `DATA_FRANCHISEE_UPDATE_STATUS`        | `{"id":"加盟商ID","status":"ENABLE"}` | 加盟商状态变更    |

#### 供应商事件

| 事件名称      | 事件编码                                    | 消息体                                | 说明        |
|-----------|-----------------------------------------|------------------------------------|-----------|
| 创建供应商     | `DATA_SUPPLIER_CREATE`                  | `{"id":"供应商ID"}`                   | 供应商创建完成   |
| 删除供应商     | `DATA_SUPPLIER_DELETE`                  | `{"id":"供应商ID"}`                   | 供应商删除完成   |
| 修改供应商基础信息 | `DATA_SUPPLIER_UPDATE_BASE`             | `{"id":"供应商ID"}`                   | 供应商基础信息修改 |
| 修改供应商关联公司 | `DATA_SUPPLIER_UPDATE_SUPPLIER_COMPANY` | `{"id":"供应商ID"}`                   | 供应商关联公司修改 |
| 修改供应商状态   | `DATA_SUPPLIER_UPDATE_STATUS`           | `{"id":"供应商ID","status":"ENABLE"}` | 供应商状态变更   |

#### 供应商公司事件

| 事件名称       | 事件编码                                     | 消息体                  | 说明         |
|------------|------------------------------------------|----------------------|------------|
| 创建供应商公司    | `DATA_SUPPLIER_COMPANY_CREATE`           | `{"id":"供应商公司ID"}`  | 供应商公司创建完成  |
| 删除供应商公司    | `DATA_SUPPLIER_COMPANY_DELETE`           | `{"id":"供应商公司ID"}`  | 供应商公司删除完成  |
| 修改供应商公司基础信息 | `DATA_SUPPLIER_COMPANY_UPDATE_BASE`      | `{"id":"供应商公司ID"}`  | 供应商公司基础信息修改 |
| 修改供应商公司状态  | `DATA_SUPPLIER_COMPANY_UPDATE_STATUS`    | `{"id":"供应商公司ID","status":"ENABLE"}` | 供应商公司状态变更 |

#### 门店标签事件

| 事件名称    | 事件编码                              | 消息体                                | 说明         |
|---------|-----------------------------------|------------------------------------|------------|
| 创建门店标签  | `DATA_SHOP_LABEL_CREATE`          | `{"id":"门店标签ID"}`                 | 门店标签创建完成   |
| 删除门店标签  | `DATA_SHOP_LABEL_DELETE`          | `{"id":"门店标签ID"}`                 | 门店标签删除完成   |
| 修改门店标签基本信息 | `DATA_SHOP_LABEL_UPDATE_BASE`     | `{"id":"门店标签ID"}`                 | 门店标签基础信息修改 |
| 修改门店标签状态 | `DATA_SHOP_LABEL_UPDATE_STATUS`   | `{"id":"门店标签ID","status":"ENABLE"}` | 门店标签状态变更   |

#### 门店事件

| 事件名称     | 事件编码                                | 消息体                                      | 说明       |
|----------|-------------------------------------|------------------------------------------|----------|
| 创建门店     | `DATA_SHOP_CREATE`                  | `{"id":"门店ID"}`                          | 门店创建完成   |
| 删除门店     | `DATA_SHOP_DELETE`                  | `{"id":"门店ID"}`                          | 门店删除完成   |
| 修改门店     | `DATA_SHOP_UPDATE`                  | `{"id":"门店ID"}`                          | 门店信息修改   |
| 修改门店经营状态 | `DATA_SHOP_UPDATE_BUSINESS_STATUS`  | `{"id":"门店ID","businessStatus":"营业状态"}`  | 门店经营状态变更 |
| 修改门店运营状态 | `DATA_SHOP_UPDATE_OPERATION_STATUS` | `{"id":"门店ID","operationStatus":"运营状态"}` | 门店运营状态变更 |
| 修改门店物理状态 | `DATA_SHOP_UPDATE_PHYSICAL_STATUS`  | `{"id":"门店ID","physicalStatus":"物理状态"}`  | 门店物理状态变更 |
| 修改门店营业执照 | `DATA_SHOP_UPDATE_SHOP_BUSINESS_LICENSE` | `{"id":"门店ID"}`                       | 门店营业执照变更 |
| 修改经营许可证 | `DATA_SHOP_UPDATE_FOOD_BUSINESS_LICENSE` | `{"id":"门店ID"}`                       | 经营许可证变更  |
| 修改消杀合同 | `DATA_SHOP_UPDATE_DISINFECTING_CONTRACT` | `{"id":"门店ID"}`                       | 消杀合同变更   |
| 修改门头照 | `DATA_SHOP_UPDATE_SHOP_FRONT_PHOTO` | `{"id":"门店ID"}`                          | 门头照变更    |
| 修改门店关联标签 | `DATA_SHOP_UPDATE_UPDATE_SHOP_LABEL` | `{"id":"门店ID"}`                        | 门店关联标签变更 |
| 修改门店关联组织 | `DATA_SHOP_UPDATE_UPDATE_SHOP_ORGANIZATION` | `{"id":"门店ID"}`                 | 门店关联组织变更 |
| 门店解绑组织 | `DATA_SHOP_UPDATE_UNBIND_SHOP_ORGANIZATION` | `{"id":"门店ID"}`                 | 门店与组织解绑  |

## ⚙️ 重试机制

### 🔄 重试策略

当Webhook回调失败时，系统按「首次投递 + 8 个退避档位」进行重试，最多 9 次尝试：

| 尝试序号 | 距上次失败的间隔 | 说明     |
|------|----------|--------|
| 第1次  | -        | 事件产生后立即投递 |
| 第2次  | 5秒       | 立即重试   |
| 第3次  | 5分钟      | 短期重试   |
| 第4次  | 30分钟     | 短期重试   |
| 第5次  | 2小时      | 中期重试   |
| 第6次  | 4小时      | 中期重试   |
| 第7次  | 8小时      | 长期重试   |
| 第8次  | 12小时     | 长期重试   |
| 第9次  | 24小时     | 最终重试   |

接收端可通过 `retryPolicy` 覆盖默认档位，支持三种写法：

```json
{"intervals": [5, 300, 1800]}
```

```json
{"intervals": ["5s", "5m", "2h"]}
```

```json
[5, 300, 1800]
```

未配置或解析失败时回退到上表的默认档位；档位用尽后任务置为 `FAILED`，可在管理端手工重新投递。

### 🔌 熔断保护

- 连续失败或窗口内失败率超过阈值时，该接收端进入 `OPEN` 状态，期间不再发起 HTTP 请求；
- 冷却结束后转为 `HALF_OPEN`，按 `half_open_max_calls` 放行有限个并发探测（其余请求继续退避），
  成功数达到 `half_open_success_threshold` 则 `CLOSED`，失败数达到 `half_open_failure_threshold` 则重新 `OPEN`；
- 熔断统计口径：只有 IO / 超时 / 5xx / 401 / 403 / 404 计为接收端故障；400、409、422 这类与单条载荷相关的 4xx 只把当前任务置为 `FAILED`，不计入连续失败与失败率；
- 熔断期间的退避时间取「重试档位」与「冷却剩余时间」的较大值，避免档位在冷却期内被白白消耗；
- 熔断期间退避档位用尽时任务置为 `PAUSED`（而非 `FAILED`），熔断恢复后自动续投。

### ✅ 成功判断标准

只有同时满足以下条件才认为回调成功：
1. HTTP状态码为200
2. 响应体中的 `code` 字段为 `"SUCCESS"`，或 `status` 字段为 200

### ❌ 失败处理

- 单次失败（超时 / IO / 5xx / 408 / 429）：按重试策略继续投递，任务保持 `PENDING`，并记录本次执行（执行序号、耗时、状态码、响应体、错误信息）；
- 4xx（除 408 / 429）：属于请求或配置问题，**不再重试**，任务直接置为 `FAILED` 并保留响应状态码；
- 档位用尽：任务置为 `FAILED`，停止自动重试；
- 接收端被禁用 / 暂停 / 未配置密钥：任务置为 `PAUSED`，接收端恢复（取消暂停、重新启用、熔断恢复）后自动续投；
- 消息丢失或长时间无进展：定时补偿任务会重建投递消息重发，超过有效期（默认 7 天）的任务置为 `EXPIRED`。

### 🛠️ 手动干预

| 操作 | 适用状态 | 说明 |
|------|---------|------|
| 重新投递（单条/批量） | `FAILED` / `EXPIRED` / `PAUSED` | 重置为 `PENDING` 并立即发出一次投递，不必等下一档位 |
| 立即投递（单条/批量） | `PENDING` | 不改状态，清空重试时间后立即发出一次投递（会顶掉原来排队的那次） |
| 取消投递 | `PENDING` | 置为 `CANCELED`，终态，不可重投 |
| 恢复暂停 / 重新启用 | 端点 | 该端点 `PAUSED` 任务自动续投 |
| 熔断提前探测 | 熔断器 `OPEN` | 转 `HALF_OPEN`，让下一条投递立即作为探测发出（无需等冷却） |

批量重新投递单次最多 200 条，逐条独立处理，状态不允许的会被跳过并返回成功条数。

### 🗂️ 投递任务状态

| 状态 | 含义 | 是否可续投 |
|------|------|------|
| `PENDING` | 待投递（含等待下次重试） | 自动 |
| `SUCCESS` | 投递成功 | - |
| `FAILED` | 重试档位用尽或不可重试错误 | 人工重新投递 |
| `EXPIRED` | 超过有效期未投递成功 | 人工重新投递 |
| `PAUSED` | 接收端不可投递（暂停/禁用/无密钥/熔断档位用尽） | 接收端恢复后自动续投，也可人工重新投递 |
| `CANCELED` | 人工取消 | 终态 |

## 🚀 最佳实践

### ✅ 推荐做法

1. **幂等性处理**: 确保重复接收相同事件不会产生副作用
2. **快速响应**: 在5秒内返回响应，避免超时
3. **异常处理**: 妥善处理各种异常情况
4. **日志记录**: 记录关键操作和异常信息
5. **数据验证**: 验证接收到的数据完整性

### ❌ 避免做法

1. **长时间处理**: 避免在回调中执行耗时操作
2. **阻塞操作**: 避免同步等待外部服务响应
3. **忽略异常**: 不要忽略处理过程中的异常
4. **敏感信息**: 不要在日志中记录敏感信息
5. **硬编码**: 避免硬编码配置信息

[返回项目首页](../../README.md) · [架构规范](ARCHITECTURE.md)