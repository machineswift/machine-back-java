# OAuth2 客户端接入 OpenAPI

**用途**：第三方服务端以 OAuth2 `client_credentials`（客户端凭证）模式接入平台 OpenAPI，实现系统间免登录调用。

**完整流程**：创建客户端 → 查询 `clientId` → 换取 `access_token` → 携带令牌调用 OpenAPI。

**前置条件**：拥有 `ROOT` 角色，且已存在 **OPENAPI 类型角色** 用于授权接口权限。

---

## 步骤 1：创建客户端

**入口**：IAM 管理端 →「认证中心 → 客户端」。

创建时需要填写：

| 项目 | 说明 |
|---|---|
| 授权方式 | 固定选 `CLIENT_CREDENTIALS` |
| 客户端名称 | 唯一、易识别 |
| 客户端密钥 | 至少 64 个字符（默认生成字母+数字，避免特殊字符带来的复制、转义问题） |
| 作用域 | 选择已有的 **OPENAPI 类型角色**，接口权限由该角色决定 |
| IP 白名单 | 可选；留空表示不限制来源 IP |

也可用 API 创建，需权限 `MANAGE_APP:SYSTEM:IDENTITY_CENTER:AUTH2_REGISTERED_CLIENT:CREATE`。

```http
POST /machine-iam-app/iam/biam/identity_center/auth2_registered_client/create
Content-Type: application/json
Authorization: Bearer <管理员令牌>
```

```json
{
  "authorizationGrantType": "CLIENT_CREDENTIALS",
  "clientName": "inventory-integration",
  "clientSecret": "<符合规则的随机密钥>",
  "scopes": ["<OPENAPI 角色 ID>"],
  "allowedIps": []
}
```

> ⚠️ 注意两点：
> 1. 原始 `clientSecret` 只在创建时显示一次，请立即保存，之后无法再查看。
> 2. 返回的 `id` 是**管理记录 ID**，**不是** OAuth `clientId`，不能用来换取令牌。

## 步骤 2：查询 clientId

用创建时的 `clientName` 查询，从结果中取出 `clientId`：

```http
POST /machine-iam-app/iam/biam/identity_center/auth2_registered_client/page_expand
Authorization: Bearer <管理员令牌>
Content-Type: application/json
```

```json
{
  "current": 1,
  "size": 20,
  "clientName": "inventory-integration"
}
```

只有状态为 `ENABLE` 的客户端才能用于调用。

## 步骤 3：换取访问令牌

用上一步的 `clientId` 与保存的 `clientSecret` 做 HTTP Basic 认证：

```bash
curl --location --request POST \
  'http://localhost:8080/machine-gateway-server/machine-iam-app/iam/biam/oauth2/authServer/token' \
  --user '<clientId>:<clientSecret>' \
  --data-urlencode 'grant_type=client_credentials'
```

从响应 JSON 中取出 `access_token`，用于下一步。

> 请勿把密钥或令牌提交到代码仓库、文档或日志；生产环境必须使用 HTTPS，并通过安全的密钥管理方式提供凭证。

## 步骤 4：调用 OpenAPI

携带令牌即可调用 OpenAPI。示例调用「获取组织根 ID」（`type` 为组织类型）：

```bash
curl --location --request POST \
  'http://localhost:8080/machine-gateway-server/machine-openapi-app/openapi/iam/organization/root_id' \
  --header 'Authorization: Bearer <access_token>' \
  --header 'Content-Type: application/json' \
  --data-raw '{"type":"OPERATIONS"}'
```

客户端所选 OPENAPI 角色必须包含对应接口权限，否则返回未授权：

```text
OPENAPI_APP:IAM:ORGANIZATION:ROOT_ID
```

## 日常管理

管理 API 均为 `POST`，路径前缀 `/machine-iam-app/iam/biam/identity_center/auth2_registered_client/`，权限前缀 `MANAGE_APP:SYSTEM:IDENTITY_CENTER:AUTH2_REGISTERED_CLIENT:`。

| 操作 | 端点 | 权限编码 |
|---|---|---|
| 查看列表 | `page_expand` | `PAGE_EXPAND` |
| 查看详情 | `detail` | `DETAIL` |
| 修改客户端 | `update` | `UPDATE` |
| 启用/禁用 | `update_status` | `UPDATE_STATUS` |
| 删除客户端 | `delete` | `DELETE` |
| 清理缓存 | `clean_cache` | `CLEAN_CACHE` |

- **轮换密钥**：`update` 时传入新的 `clientSecret`，并同步更新调用方保存的密钥；`detail` 不返回密钥。
- **删除**：必须先禁用客户端，才能删除。
- **状态生效**：禁用后 OpenAPI 立即拒绝该客户端；状态缓存最多延迟约 30 秒，可用 `clean_cache` 立即刷新。

## 常见问题

| 现象 | 原因与处理 |
|---|---|
| `iam.auth.identity.oauth2.invalid_client`（客户端认证失败） | `clientId` 或 `clientSecret` 不正确。注意 `clientId` 必须取自 `page_expand` 结果，而非创建接口返回的 `id` |
| 调用 OpenAPI 返回未授权 | 客户端未启用；或所选 OPENAPI 角色缺少该接口权限；或来源 IP 不在白名单内 |
| 令牌接口返回 `接口地址未配置认证机制` | 令牌端点路径错误。本仓库正确路径为 `/machine-iam-app/iam/biam/oauth2/authServer/token` |
