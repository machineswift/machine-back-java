<div align="center">

# 🚀 Machine 企业级智能管理平台

![Machine Logo](https://img.shields.io/badge/Machine-微服务平台-blue?style=for-the-badge&logo=spring)

[![Project](https://img.shields.io/badge/Project-2026.12.15--RELEASE-blue.svg)](pom.xml)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.7-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Spring Cloud](https://img.shields.io/badge/Spring%20Cloud-2025.1.2-blue.svg)](https://spring.io/projects/spring-cloud)
[![Spring Cloud Alibaba](https://img.shields.io/badge/Spring%20Cloud%20Alibaba-2025.1.0.0-orange.svg)](https://github.com/alibaba/spring-cloud-alibaba)
[![Java](https://img.shields.io/badge/Java-25-red.svg)](https://openjdk.java.net/)
[![Maven](https://img.shields.io/badge/Maven-3.9+-blue.svg)](https://maven.apache.org/)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

**企业级智能化微服务平台 · 一站式数字化解决方案**

[在线演示](#-在线演示) • [搜索服务](#-搜索服务machine-search-service) • [项目结构](#-项目结构) • [文档](#-文档导航)

</div>

---

## 📖 项目简介

**Machine** 是一个面向企业的智能化微服务平台，致力于为企业提供一站式的数字化解决方案。平台涵盖人力资源管理（HRM）、客户关系管理（CRM）、供应链管理（SCM）、身份认证（IAM）、AI 智能等核心业务模块，帮助企业实现业务流程的数字化转型和智能化升级。

与 [Machine Monolith Java](https://gitee.com/machineswift/machine-monolith-java) 同源共建，单体版本与微服务版本业务能力保持一致。

### 🎮 在线演示

> **👉 [http://www.machinerust.cn](http://www.machinerust.cn)**

| 角色    | 账号      | 密码       |
|-------|---------|----------|
| 👤 访客 | `demo`  | `123456` |
| 👤 访客 | `guest` | `123456` |

### ✨ 核心特性

**🏗️ 架构与工程**
- **微服务架构**：Spring Cloud + Spring Cloud Alibaba，服务注册发现与配置中心（Nacos）、统一网关（Gateway）、远程调用（OpenFeign）。
- **分层工程**：Generals（SDK）/ Starters（自动配置）/ Servers（网关、工作流）/ Apps（应用入口）/ Clients（Feign 接口）/ Services（业务实现）。
- **多数据源**：MyBatis-Plus + dynamic-datasource，MySQL 承载基础设施库，PostgreSQL 承载业务与工作流数据。
- **可观测性**：SkyWalking APM、p6spy SQL 日志、SpringDoc OpenAPI 接口文档。

**🔐 身份与安全（IAM）**
- **统一认证授权**：网关 + Spring Security + OAuth2 + JWT；支持账号密码、短信验证码、图形验证码（Kaptcha）与三方登录（JustAuth）。
- **组织与权限**：用户（公司 / 门店 / 供应商）、角色、权限、组织架构、字典枚举。
- **认证中心-客户端管理**：OAuth2 客户端（Registered Client）全生命周期管理（增删改查 / 启停 / 密钥重置），内置 Caffeine + Redis 缓存，配套授权码模式授权确认页（Consent），支撑开放平台接入。
- **审计日志中心**：登录 / 访问 / 操作 / 附件操作四类日志统一管理，异步落库、全链路可追溯，支持按模块实体筛选与操作明细审计。
- **用户偏好**：基于 UserConfig 的首页程序坞（Dock）个性化配置与持久化。
- **Webhook 事件推送**：事件分类 / 事件定义 / 接收端三层配置，按 OAuth2 客户端与事件订阅扇出投递；支持投递任务重试 / 批量重试 / 取消 / 暂停续投、接收端熔断（CLOSED / OPEN / HALF_OPEN）与运行监控。

**🧩 业务能力**
- **数据管理（Data）**：区域、门店、品牌（父子分类）、素材 / 附件 / 下载中心（一次提交多个附件并按分组自动识别复用）、标签（分类 / 选项）、供应商、加盟商、商家管理（主体信息、资质证照、结算账户）、短信。
- **供应链（SCM）· 类目与属性**：前台 / 后台类目、属性组 / 属性 / 属性值、后台类目与属性 / 属性值关系（必填、展示、可检索配置）、品牌配置。
- **供应链（SCM）· 商品中心**：SPU（类目 / 品牌 / 系列 / 关键属性 / 图文）→ 商品（归属商家、关联运费模板、销售属性）→ SKU（编码、条码、多级价格、重量体积、规格附件）三级建模，商品系列按品牌归类 SPU；审核状态机支持提交 / 撤回 / 审核回调，商品同时维护业务状态、售卖状态（上架 / 下架 / 系统下架）与风控状态。
- **供应链（SCM）· 运费模板**：按件数 / 重量 / 体积计费，支持单品 / 店铺 / 单品+店铺混合运费、满额包邮、首件首费 + 续件续费、区域差异化规则与默认模板。
- **客户关系（CRM）**：客户、会员。
- **人力资源（HRM）**：部门、员工、岗位。
- **消息中心**：站内应用消息与消息模板。
- **工作流引擎**：集成 Cibseven BPM（Camunda 分支），支持业务流程建模与执行。

**🤖 智能化与生态集成**
- **AI 能力**：集成 Spring AI 与 Spring AI Alibaba，提供 AI 模型 / 供应商资源管理与智能化业务场景。
- **微信生态**：小程序、公众号、企业微信（Portal / JS-SDK / 菜单 / 媒体）。
- **开放平台**：OpenAPI 开放接口、Webhook 事件推送与三方登录。
- **第三方集成**：飞书、华为云、北森，以及 xgj、yunxi 等插件化对接。

**☁️ 平台支撑**
- **对象存储**：基于 x-file-storage，一处接入 MinIO、华为云 OBS、阿里云 OSS、腾讯云 COS；`machine-obs-boot-starter` 提供模块实体校验注册表（`ModuleEntityValidatorRegistry`），统一素材 / 附件 / 下载的归属校验与操作日志采集。
- **文档处理**：Apache Tika + jodconverter，支持文档解析与格式转换。
- **消息与调度**：RocketMQ 5 消息驱动（`machine-mq-app`）：事务消息发布业务事件、延迟消息驱动 Webhook 投递、消费品牌索引同步事件，支持可靠消息与消费重试；XXL-Job（`machine-xxljob-app`）负责 Webhook 投递补偿、品牌索引对账等分布式任务调度。

---

## 🔧 技术栈

当前项目版本：**2026.12.15-RELEASE**。

| 类型           | 技术 / 组件                        | 版本                     |
| ------------ | ------------------------------ | ---------------------- |
| **语言与构建**    | Java                           | 25                     |
|              | Maven                          | 3.9+                   |
|              | Lombok                         | 1.18.46                |
| **运行框架**     | Spring Boot                    | 4.0.7                  |
| **微服务**      | Spring Cloud                   | 2025.1.2               |
|              | Spring Cloud Alibaba           | 2025.1.0.0             |
|              | Spring Cloud Gateway           | 随 Spring Cloud         |
| **服务治理**     | Nacos                          | 随 Spring Cloud Alibaba |
| **安全认证**     | Spring Security + OAuth2 + JWT | 随 Spring Boot          |
|              | JustAuth（三方登录）                 | 1.16.7                 |
|              | Kaptcha（验证码）                   | 2.3.2                  |
|              | Nimbus JOSE JWT                | 10.9.1                 |
| **持久化**      | MyBatis-Plus                   | 3.5.17                 |
|              | MyBatis                        | 3.5.19                 |
|              | dynamic-datasource（多数据源）       | 4.5.0                  |
|              | p6spy（SQL 日志）                  | 2.0.1                  |
| **数据库**      | PostgreSQL / MySQL             | —                      |
| **缓存**       | Redisson                       | 4.7.0                  |
|              | Jedis                          | 8.0.1                  |
|              | Caffeine                       | 3.2.4                  |
|              | jedis-lock（Redis 分布式锁）         | 1.0.0                  |
| **搜索引擎**     | Elasticsearch Java Client      | 9.4.2                  |
|              | Elasticsearch（服务端）               | 9.x（需 IK 分词插件）        |
| **消息与调度**    | RocketMQ（rocketmq-v5-client-spring-boot-starter） | 2.3.6                  |
|              | XXL-Job                        | 3.4.2                  |
| **工作流**      | Cibseven BPM（Camunda 分支）       | 2.2.0                  |
|              | GraalVM JS（脚本引擎）               | 23.0.6                 |
| **AI**       | Spring AI                      | 2.0.0                  |
|              | Spring AI Alibaba              | 2.0.0-M1.1             |
| **对象存储**     | x-file-storage                 | 2.3.0                  |
|              | MinIO SDK                      | 8.5.2                  |
|              | 华为云 OBS SDK                    | 3.22.12                |
|              | 阿里云 OSS SDK                    | 3.16.1                 |
|              | 腾讯云 COS SDK                    | 5.6.260                |
| **文档转换**     | Apache Tika                    | 4.0.0                  |
|              | jodconverter                   | 4.4.11                 |
| **API 文档**   | SpringDoc OpenAPI (Swagger UI) | 3.1.0                  |
|              | Swagger Annotations Jakarta    | 2.2.52                 |
| **可观测性**     | Apache SkyWalking              | 9.8.0                  |
| **流处理**      | Apache Flink                   | 2.3.0                  |
|              | Flink Connector Kafka          | 5.0.0-2.2              |
| **HTTP 客户端** | OkHttp 5                       | 5.5.0                  |
|              | HttpClient 5                   | 5.6.4                  |
|              | HttpCore 5                     | 5.4.3                  |
|              | Apache HttpClient 4            | 4.5.14                 |
| **字节码与 AOP** | ByteBuddy + ByteBuddy Agent    | 1.18.12                |
|              | Javassist                      | 3.33.0-GA              |
|              | AspectJ Weaver + Runtime       | 1.9.25.1               |
| **微信 SDK**   | 小程序 / 公众号 / 企业微信 / 开放平台 / 支付   | 4.8.6.B                |
| **飞书 SDK**   | Lark OAPI SDK                  | 2.0.2                  |
| **华为云**      | API Gateway SDK                | 3.2.4                  |
| **工具库**      | Hutool                         | 5.8.47                 |
|              | Guava                          | 33.7.1-jre             |
|              | Gson                           | 2.14.0                 |
|              | FastExcel                      | 1.3.0                  |
|              | jsoup（HTML 解析）                 | 1.23.2                 |
|              | commons-compress               | 1.28.0                 |
|              | pinyin4j（汉字转拼音）                | 2.5.0                  |
|              | TransmittableThreadLocal       | 2.14.5                 |
|              | Bouncy Castle                  | 1.85.2                 |
| **其他**       | JaVers（对象变更对比）                 | 7.11.8                 |
|              | Jakarta EE Platform            | 11.0.0                 |

---

## 🚀 快速开始

### 环境要求

| 依赖         | 说明                                 |
|------------|------------------------------------|
| JDK        | 25                                 |
| Maven      | 3.9+                               |
| MySQL      | 基础设施库（Nacos、XXL-Job）               |
| PostgreSQL | 业务与工作流库（与 `machine-services` 对应）   |
| Elasticsearch | 品牌检索索引（`machine-search-service` 需要，需 IK 分词插件） |
| Redis      | 缓存 / Redisson 分布式锁                 |
| RocketMQ   | 消息队列（事务事件分发 / Webhook 延迟投递 / 品牌索引同步）         |
| Nacos      | 注册中心 + 配置中心                        |
| XXL-Job    | 分布式任务调度中心（`machine-xxljob-app` 需要） |

### 启动步骤

1. **初始化数据库**：按 [数据库设计文档](document/database/README.md) 执行 MySQL 与 PostgreSQL 建库脚本，并导入对应初始化数据。
2. **部署中间件**：参考 [Docker 中间件部署](document/deploy/docker/middleware/) 启动 Nacos、Redis、MySQL、PostgreSQL、RocketMQ、Elasticsearch（安装 IK 分词插件）、XXL-Job 等基础设施；集群环境见 [Kubernetes 部署](document/deploy/kubernetes/README.md)。
3. **导入 Nacos 配置**：将 [Nacos 配置模板](document/deploy/config/nacos/) 下的 YAML 配置按模块（Apps / Services / Servers）导入 Nacos 配置中心。
4. **启动服务**：依次启动 `machine-servers`（网关、工作流引擎）→ `machine-services`（业务服务，含 `machine-search-service`）→ `machine-apps`（各应用入口），JVM 参数可参考 [本地 JVM 配置](document/deploy/config/vm_options/local/)。

> 💡 搜索服务需在 Nacos 共享配置中提供 `machine.elasticsearch.uris`（及可选的 `username` / `password` / `api-key`），并确保索引别名 `machine_brand_search` 可用；索引初始化与同步细节见 [搜索服务](#-搜索服务machine-search-service)。

> 💡 想快速体验业务能力？可先运行同源的 [Machine Monolith Java](https://gitee.com/machineswift/machine-monolith-java) 单体版本。

---

## 📁 项目结构

```text
machine-back-java/
├── machine-apps/                      # 应用层（对外 HTTP 入口）
│   ├── machine-admin-app/             # 管理端 API
│   ├── machine-iam-app/               # 身份认证与授权应用
│   ├── machine-mq-app/                # 消息消费（RocketMQ：事件分发 / Webhook 投递 / 品牌索引同步）
│   ├── machine-openapi-app/           # 开放 API
│   ├── machine-partner-app/           # 超级管理端 API
│   └── machine-xxljob-app/            # XXL-Job 执行器（Webhook 补偿 / 品牌索引对账）
├── machine-clients/                   # Feign 客户端层（服务间 RPC 接口 + DTO）
│   ├── machine-ai-client/             # AI 接口
│   ├── machine-crm-client/            # CRM 接口
│   ├── machine-data-client/           # 数据管理接口
│   ├── machine-doc-client/            # 文档接口
│   ├── machine-hrm-client/            # HRM 接口
│   ├── machine-iam-client/            # 身份认证接口
│   ├── machine-plugin-client/         # 插件接口
│   ├── machine-scm-client/            # SCM 接口
│   ├── machine-search-client/         # 品牌搜索接口
│   └── machine-tpp-client/            # 第三方平台接口
├── machine-services/                  # 业务实现层（业务逻辑 + Mapper/DAO）
│   ├── machine-ai-service/            # AI 实现
│   ├── machine-crm-service/           # CRM 实现
│   ├── machine-data-service/          # 数据管理实现（含商家管理 / 文件中心）
│   ├── machine-doc-service/           # 文档实现
│   ├── machine-hrm-service/           # HRM 实现
│   ├── machine-iam-service/           # 身份认证实现
│   ├── machine-plugin-service/        # 插件实现
│   ├── machine-scm-service/           # SCM 实现（类目 / 系列 / 运费模板 / SPU / 商品 / SKU）
│   ├── machine-search-service/        # 品牌搜索编排（Elasticsearch 索引维护 / 检索 / 对账）
│   └── machine-tpp-service/           # 第三方平台实现
├── machine-servers/                   # 基础设施服务
│   ├── machine-camunda-server/        # Cibseven BPM 工作流引擎
│   └── machine-gateway-server/        # Spring Cloud Gateway 网关
├── machine-starters/                  # Spring Boot Starter 自动配置
│   ├── machine-ai-boot-starter/       # AI 自动配置
│   ├── machine-base-boot-starter/     # 基础自动配置
│   ├── machine-mq-boot-starter/       # 消息队列自动配置
│   ├── machine-mybatis-boot-starter/  # MyBatis-Plus 自动配置
│   ├── machine-nacos-boot-starter/    # Nacos 自动配置
│   ├── machine-obs-boot-starter/      # 对象存储自动配置
│   ├── machine-redis-boot-starter/    # Redis / Redisson 自动配置
│   ├── machine-sdk-boot-starter/      # 三方 SDK 自动配置
│   ├── machine-search-boot-starter/   # 搜索自动配置（索引治理 / 批量 / 检索 / 对账）
│   ├── machine-security-boot-starter/ # 安全认证自动配置
│   ├── machine-web-boot-starter/      # Web 自动配置（访问/操作日志、线程池）
│   └── machine-wechat-boot-starter/   # 微信 SDK 自动配置
├── machine-generals/                  # 通用共享 SDK
│   ├── machine-base-sdk/              # 通用 SDK（枚举、异常、工具类）
│   ├── machine-beisen-sdk/            # 北森 SDK
│   ├── machine-feishu-sdk/            # 飞书 SDK
│   ├── machine-huawei-sdk/            # 华为云 SDK
│   └── machine-self-sdk/              # 自研 SDK
├── machine-tests/                     # 测试与示例
│   ├── machine-flink-test/            # Flink 流处理示例
│   └── machine-temp-test/             # 临时测试
├── pom.xml                            # 父 POM
└── README.md
```

### 模块说明

| 层级           | 目录                  | 职责                              |
|--------------|---------------------|---------------------------------|
| **Apps**     | `machine-apps/`     | 应用入口，对外暴露 HTTP API              |
| **Clients**  | `machine-clients/`  | Feign 客户端接口 + DTO 定义，服务间 RPC 调用 |
| **Services** | `machine-services/` | 业务逻辑实现 + 数据访问（Mapper/DAO）       |
| **Servers**  | `machine-servers/`  | 基础设施服务（网关、工作流引擎）                |
| **Starters** | `machine-starters/` | Spring Boot 自动配置封装，按需引入         |
| **Generals** | `machine-generals/` | 通用 SDK，可供外部项目引用                 |
| **Tests**    | `machine-tests/`    | 测试与示例                           |

---

## 📚 文档导航

| 文档                                                                     | 说明                                     |
|------------------------------------------------------------------------|----------------------------------------|
| [架构与规范](document/architecture/ARCHITECTURE.md)                         | 技术架构、异常规范、Git 规范、OpenAPI 认证、Webhook 事件 |
| [异常处理规范](document/architecture/EXCEPTION.md)                           | 统一异常码定义与全局异常处理约定                       |
| [Git 规范](document/architecture/GIT_STANDARD.md)                        | 分支策略、Commit 约定、Merge Request 流程        |
| [OAuth2 认证 / OpenAPI 接入](document/architecture/auth2/REGISTERED_CLIENT.md) | OAuth2 客户端创建、令牌换取与开放接口调用流程                |
| [Webhook 事件](document/architecture/WEBHOOK_EVENT.md)                   | Webhook 回调报文、AES 加密、响应格式与接入示例         |
| [部署与配置（Kubernetes）](document/deploy/kubernetes/README.md)                     | 集群约定、应用 `deploy.yml` 索引、中间件与平台清单    |
| ├─ [Docker 中间件](document/deploy/docker/middleware/)                     | MySQL / PostgreSQL / Redis / Nacos / RocketMQ 等 docker run 示例 |
| ├─ [应用镜像构建](document/deploy/docker/app-image/build.md)               | 基础镜像与模块镜像构建说明                        |
| ├─ [Nacos 配置中心](document/deploy/config/nacos/)                        | Apps / Services / Servers 的 YAML 配置示例  |
| ├─ [JVM 参数](document/deploy/config/vm_options/)                       | 本地与测试环境 JVM 启动参数配置               |
| ├─ [CI 流水线](document/deploy/cicd/Jenkinsfile)                          | 镜像构建与部署清单渲染流水线                    |
| └─ [部署验收单](document/deploy/runbook/deploy-checklist.md)              | 部署前后自检、健康检查与回滚预案                |
| [数据库设计](document/database/README.md)                                   | MySQL / PostgreSQL 表结构、初始化数据与脚本说明      |
| ├─ [MySQL 建库脚本](document/database/mysql/table/schema.sql)              | 基础设施库（Nacos、XXL-Job）                   |
| ├─ [PostgreSQL 建库脚本](document/database/postgresql/table/schema.sql)    | 业务与工作流库（按服务模块划分）                       |
| ├─ [SCM 类目表结构](document/database/postgresql/table/scm/machine-scm-category-table.sql) | 类目 / 属性 / 品牌配置 / 系列共 15 张表              |
| ├─ [SCM 商品表结构](document/database/postgresql/table/scm/machine-scm-product-table.sql) | 运费模板 / SPU / 商品 / SKU 共 13 张表            |
| └─ [Webhook 表结构](document/database/postgresql/table/biam/machine-biam-webhook-table.sql) | 事件 / 接收端 / 订阅 / 投递 / 熔断共 9 张表           |

---

## 📊 架构图

### 🏗️ 技术架构

> 详细的技术栈选型、基础设施和第三方集成信息，请参考 [架构规范文档](document/architecture/ARCHITECTURE.md)

<div align="center">
  <img src="https://foruda.gitee.com/images/1752487175170367124/6654ebcb_1743170.jpeg" alt="技术架构" width="80%"/>
</div>

### 🐳 部署架构

<div align="center">
  <img src="https://foruda.gitee.com/images/1752486981421917964/325c5625_1743170.jpeg" alt="部署架构" width="80%"/>
</div>

---

## 📄 许可证

本项目基于 [MIT License](LICENSE) 开源。

---

## 📞 联系我们

📧 **邮箱**: machineswift@qq.com

---

<div align="center">

**如果本项目对您有帮助，欢迎 ⭐ Star**

Made with ❤️ by Machine Team

</div>
