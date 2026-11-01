# 部署与配置

本文档索引仓库实际提供的部署示例，涵盖 Docker 中间件启动、Nacos 配置模板、应用镜像构建与 JVM 启动参数。镜像版本、端口、账号和连接地址均为示例值，部署前需按目标环境调整。

[返回项目首页](../../README.md) · [数据库设计](../database/README.md)

## 目录结构

```text
document/deploy/
├── docker/
│   ├── base/          # 基础中间件（MySQL、PostgreSQL、Redis、Nacos、MinIO 等）
│   ├── alm/           # ALM 工具链（Harbor、Nexus、Jenkins、Confluence）
│   └── machine/       # 应用基础镜像构建脚本
└── nacos/
    └── yml/           # Nacos 配置模板
document/vm_options/   # JVM 启动参数（local / test）
```

## 基础中间件（Docker）

仓库提供按组件拆分的 `docker run` 示例，均默认加入 `machine` 网络（`docker network create machine`），并包含离线导出 / 导入命令。

| 组件 | 文件 | 说明 |
| --- | --- | --- |
| MySQL | [docker_mysql.md](docker/base/docker_mysql.md) | 基础设施库（Nacos、XXL-Job） |
| PostgreSQL | [docker_postgresql.md](docker/base/docker_postgresql.md) | 业务与工作流库 |
| Redis | [docker_redis.md](docker/base/docker_redis.md) | 缓存 / 分布式锁 |
| Nacos | [docker_nacos.md](docker/base/docker_nacos.md) | 注册中心 + 配置中心 |
| XXL-Job | [docker_xxljob.md](docker/base/docker_xxljob.md) | 分布式任务调度中心 |
| MinIO | [docker_minio.md](docker/base/docker_minio.md) | 对象存储 |
| SkyWalking | [docker_skywalking.md](docker/base/docker_skywalking.md) | APM（OAP + UI） |
| RabbitMQ | [docker_rabbitmq.md](docker/base/docker_rabbitmq.md) | 消息中间件 |
| RocketMQ | [docker_rocketmq.md](docker/base/docker_rocketmq.md) | 消息中间件 |
| Elasticsearch | [docker_elasticsearch.md](docker/base/docker_elasticsearch.md) | 搜索 / 日志 |
| Doris | [docker_doris.md](docker/base/docker_doris.md) | OLAP |
| Milvus | [docker_milvus.md](docker/base/docker_milvus.md) | 向量数据库 |
| ScyllaDB | [docker_scylladb.md](docker/base/docker_scylladb.md) | 宽列数据库 |
| GitLab | [docker_gitlab.md](docker/base/docker_gitlab.md) | 代码托管 |
| 其他（ActiveMQ、MongoDB 等） | [docker_zzz_other.md](docker/base/docker_zzz_other.md) | 按需启用的其他组件 |

> 具体中间件版本和启动拓扑以实际部署方案为准，仓库示例不表示所有服务都依赖相应组件。

## ALM 工具链（Docker）

| 组件 | 文件 |
| --- | --- |
| Harbor | [docker_harbor.md](docker/alm/docker_harbor.md) |
| Nexus | [docker_nexus.md](docker/alm/docker_nexus.md) |
| Jenkins | [docker_jekins.md](docker/alm/docker_jekins.md) |
| Confluence | [docker_confluence.md](docker/alm/docker_confluence.md) |

## 应用镜像构建

应用镜像以基础镜像（如 `machine_erp_base`）为底座构建；各模块目录（Apps / Services / Servers / Tests）均提供独立 `Dockerfile`，可分别构建。基础镜像的构建与离线安装命令见 [docker_build.md](docker/machine/docker_build.md)。

## Nacos 配置中心

将 `nacos/yml` 下的 YAML 按粒度导入 Nacos：

| 配置 | 文件 | 说明 |
| --- | --- | --- |
| 共享配置 | [machine.yaml](nacos/yml/machine.yaml) | `machine.*` 公共配置（jwt / datasource / redis / rabbitmq / rocketmq / obs / ai 等） |
| 应用层 | [apps/](nacos/yml/apps/) | Apps 各应用入口配置 |
| 服务层 | [services/](nacos/yml/services/) | Services 各服务实现配置 |
| 基础设施层 | [servers/](nacos/yml/servers/) | 网关、工作流引擎配置 |
| 测试 | [test/](nacos/yml/test/) | 临时 / 测试配置 |

> 模板中的连接地址、账号密码与密钥为占位示例（如 `XXX`、`root`），导入前需按运行环境补齐。

## JVM 参数

| 环境 | 目录 | 说明 |
| --- | --- | --- |
| 本地 | [vm_options/local/](../vm_options/local/) | 按 Apps / Servers / Services / Tests 划分的本地启动参数 |
| 测试 | [vm_options/test/](../vm_options/test/) | 测试环境启动参数 |
