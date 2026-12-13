# 集群部署（Kubernetes）

测试 / 生产环境使用 Kubernetes 部署。本目录存放**平台侧**清单（中间件、平台资源）与集群约定；
**应用侧**清单由各模块自持，见下方索引。

[← 返回部署总览](../README.md) · [端口表](../port-matrix.md)

## 与 `docker/` 的不对称（刻意为之）

| 形态 | 载体 | 原因 |
| --- | --- | --- |
| `docker/` | `.md`（可复制的 `docker run` 命令） | 本地起环境需要「复制即用」，命令比 YAML 直观 |
| `k8s/` | `.yaml`（声明式清单）+ README 说明 | 集群需要可 diff、可回滚的声明式清单，命令无法审计 |

## 集群前置条件

| 项 | 值 | 来源 |
| --- | --- | --- |
| 命名空间 | `cj-app-sjzx-prod` | 各模块 `deploy.yml` |
| 镜像拉取凭据 | `xjzc.super.app`（`imagePullSecrets`） | 各模块 `deploy.yml` |
| 容器端口 | 统一 `8080` | 各模块 `deploy.yml` |
| APM | SkyWalking Agent 挂载 `/opt/skywalking-agent`，OAP 地址待按环境填写 | 各模块 `deploy.yml` |
| StorageClass | 待确认（依赖集群供给） | 见 [platform/README.md](platform/README.md) |
| 外部入口 | 待确认（Ingress / NodePort） | 见 [platform/README.md](platform/README.md) |

## 应用清单索引

共 18 个模块，清单随模块代码提交（`<module>/deploy.yml`），占位符由 CI 渲染：

| 类型 | 模块 | 清单 | 端口 |
| --- | --- | --- | --- |
| App | machine-admin-app | `machine-apps/machine-admin-app/deploy.yml` | 8080 |
| App | machine-iam-app | `machine-apps/machine-iam-app/deploy.yml` | 8080 |
| App | machine-mq-app | `machine-apps/machine-mq-app/deploy.yml` | 8080 |
| App | machine-openapi-app | `machine-apps/machine-openapi-app/deploy.yml` | 8080 |
| App | machine-partner-app | `machine-apps/machine-partner-app/deploy.yml` | 8080 |
| App | machine-xxljob-app | `machine-apps/machine-xxljob-app/deploy.yml` | 8080 |
| Server | machine-camunda-server | `machine-servers/machine-camunda-server/deploy.yml` | 8080 |
| Server | machine-gateway-server | `machine-servers/machine-gateway-server/deploy.yml` | 8080 |
| Service | machine-ai-service | `machine-services/machine-ai-service/deploy.yml` | 8080 |
| Service | machine-crm-service | `machine-services/machine-crm-service/deploy.yml` | 8080 |
| Service | machine-data-service | `machine-services/machine-data-service/deploy.yml` | 8080 |
| Service | machine-doc-service | `machine-services/machine-doc-service/deploy.yml` | 8080 |
| Service | machine-hrm-service | `machine-services/machine-hrm-service/deploy.yml` | 8080 |
| Service | machine-iam-service | `machine-services/machine-iam-service/deploy.yml` | 8080 |
| Service | machine-plugin-service | `machine-services/machine-plugin-service/deploy.yml` | 8080 |
| Service | machine-scm-service | `machine-services/machine-scm-service/deploy.yml` | 8080 |
| Service | machine-search-service | `machine-services/machine-search-service/deploy.yml` | 8080 |
| Service | machine-tpp-service | `machine-services/machine-tpp-service/deploy.yml` | 8080 |

**参考实现**：新增模块时以 `machine-servers/machine-gateway-server/deploy.yml` 为模板（结构最简、无特殊依赖），不单独维护 `_template/` 副本。

### 占位符

| 占位符 | 含义 | 由谁替换 |
| --- | --- | --- |
| `{{imageVersion}}` | 镜像 tag（构建号 / Commit） | CI，见 [ci/README.md](../cicd/README.md) |
| `{{replicat}}` | 副本数 | CI，按环境取值 |

## 中间件清单

平台中间件清单位于 [middleware/](middleware/)，当前进度与待办见 [middleware/README.md](middleware/README.md)。

## 环境差异策略

**当前只有 1 个集群**，环境差异由 CI 渲染占位符承载，不引入 Kustomize。

引入 `overlays/` + `base/` 的触发条件：出现**第 2 个真实集群**（不同网络、需分别 apply）。届时的迁移路径：

1. `middleware/` → `base/middleware/`，`platform/` → `base/platform/`
2. 新增 `overlays/<namespace>/`，把 `{{replicat}}` 等占位符改为 patch
3. 应用清单同步迁移，CI 由「渲染占位符」改为 `kubectl apply -k`

在此之前**不要**预建 `overlays/` 或 `base/` 空目录。

## 资产归属

- **集中**（本目录）：中间件、平台资源 —— 与业务发布节奏解耦。
- **贴身**（各模块目录）：应用 `deploy.yml` —— 改配置与改代码同一个提交。
- 两侧共同遵循：端口见 [port-matrix.md](../port-matrix.md)，镜像版本见 [部署总览的 BOM](../README.md#组件清单bom)。
