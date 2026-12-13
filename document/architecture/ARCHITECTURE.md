# 🏗️ 架构规范文档

本文档描述 Machine 微服务后端工程的架构与分层规范，依赖版本以根 [pom.xml](../../pom.xml) 为准。

## 📋 架构概览

Machine 微服务平台采用基于 Spring Cloud Alibaba 的分层微服务架构。服务可按模块独立构建和部署；可用性、容量和扩展能力取决于部署拓扑及运行环境。

### 架构设计原则

- **🔧 微服务治理**: Nacos 服务注册发现与配置中心 + Spring Cloud Gateway 统一网关 + OpenFeign 服务调用 + 链路追踪
- **🏗️ 分层架构**: **Generals**（SDK） + **Starters**（启动器） + **Servers**（网关/工作流） + **Apps**（应用入口） + **Clients**（Feign 客户端） + **Services**（业务服务） + **Tests**（测试/示例），职责清晰，易于维护
- **⚡ 数据访问**: MyBatis-Plus 与 dynamic-datasource；实际数据源由模块和运行配置决定，不默认承诺读写分离。
- **📊 数据与缓存**: MySQL 用于 Nacos/XXL-JOB 等基础设施，PostgreSQL 用于业务及工作流数据，Redis 用于缓存等场景。其他中间件按实际模块和部署配置选用。

---

## 📋 工程分层规范

根 [pom.xml](../../pom.xml) 包含 7 个一级模块：**machine-generals**、**machine-starters**、**machine-apps**、**machine-servers**、**machine-clients**、**machine-services**、**machine-tests**。以下按对外暴露与业务分层展开。

### 📦 Generals / Starters（补充说明）

- **machine-generals**：通用 SDK，如 `machine-base-sdk`（基础枚举/异常/工具）、`machine-self-sdk`（含 AppContext 等）、`machine-feishu-sdk`、`machine-huawei-sdk`、`machine-beisen-sdk`，被 Apps/Services/Starters 依赖。
- **machine-starters**：各类 Boot Starter（base、nacos、security、mybatis、redis、ai、mq、wechat、obs、search 等），为 Apps/Services 提供可插拔能力。
- **machine-tests**：测试与示例模块，如 `machine-flink-test`、`machine-temp-test`，用于集成与演示。

---

### 🚀 APP 应用层规范

对应工程目录：`machine-apps/`（machine-iam-app、machine-admin-app、machine-partner-app、machine-openapi-app、machine-mq-app、machine-xxljob-app）。

#### 技术栈
- **Spring Boot**: 4.0.7（与根 pom 一致）
- **Spring MVC**: Web 框架
- **Spring Security**: 认证授权

#### 职责说明
对外提供HTTP接口，处理请求参数验证、权限控制、业务逻辑编排

#### 设计模式
- RESTful API设计
- 统一异常处理
- 标准化响应格式

#### 安全机制
- `@PreAuthorize` 权限控制
- `@Validated` 参数验证
- JWT Token认证

#### 目录结构

APP 层负责对外提供 HTTP 接口，处理请求参数验证、权限控制、业务逻辑编排等。**包名**：`com.machine.app.{module}.{business}`（如 `com.machine.app.iam.user`、`com.machine.app.data.tag`）。

```
machine-apps/machine-{module}-app/
├── src/main/java/com/machine/app/{module}/
│   └── {business}/                          # 业务域（如 user、tag、organization）
│       ├── {Business}Controller.java        # 或 controller/{Business}Controller.java
│       ├── controller/vo/                   # 或 vo/（与业务平级）
│       │   ├── request/                     # 请求 VO
│       │   │   ├── {Business}CreateRequestVo.java
│       │   │   ├── {Business}UpdateRequestVo.java
│       │   │   └── {Business}QueryPageRequestVo.java
│       │   └── response/                    # 响应 VO
│       │       ├── {Business}DetailResponseVo.java
│       │       └── {Business}ListResponseVo.java
│       └── business/                        # 业务编排层
│           ├── I{Business}Business.java
│           └── impl/
│               └── I{Business}BusinessImpl.java
```

#### 代码示例

参考现有实现（如 `machine-iam-app` 中 `BIamUserController`、`IamSupplierUserController`，`machine-partner-app` 中 `SuperOrganizationController`，`machine-openapi-app` 中 `OpenApiShopController` 等）：

- 使用 `@RestController`、`@RequestMapping`
- 使用 `@PreAuthorize` 进行权限控制
- 使用 `@Validated` 进行参数验证
- 通过 Business 层调用下游 Service（经 Feign Client 或直连）

#### 服务模块

| 模块名称                | 说明                                             |
|-------------------------|--------------------------------------------------|
| **machine-iam-app**     | 身份认证与授权应用，基于Spring Security + OAuth2 |
| **machine-admin-app**   | 管理端 API                                      |
| **machine-partner-app** | 超级管理端 API（`Super*` 系列接口）              |
| **machine-openapi-app** | 开放API应用，提供第三方系统集成接口              |
| **machine-mq-app**      | 消息队列应用，处理异步消息和事件                 |
| **machine-xxljob-app**  | 定时任务应用，集成XXL-JOB分布式调度              |

---

### 🔗 CLIENT 客户端层规范

对应工程目录：`machine-clients/`（machine-iam-client、machine-data-client、machine-ai-client、machine-hrm-client、machine-crm-client、machine-scm-client、machine-tpp-client、machine-doc-client、machine-plugin-client、machine-search-client）。

#### 技术栈
- **OpenFeign**（随 Spring Cloud 版本）
- **Spring Cloud LoadBalancer**：负载均衡

#### 职责说明
服务间调用，实现 Apps 与 Services 之间的通信和数据传输

#### 设计模式
- 统一服务调用接口
- 自动传递用户上下文和链路追踪

#### 核心特性
- `@FeignClient` 注解
- `@SkipUserIdCheck` 跳过用户验证
- DTO数据传输

#### 目录结构

CLIENT 层使用 OpenFeign 实现微服务间调用。**包名**：`com.machine.client.{module}.{business}`。

```
machine-clients/machine-{module}-client/
├── src/main/java/com/machine/client/{module}/
│   └── {business}/
│       ├── I{Business}Client.java          # Feign 客户端接口（@FeignClient）
│       └── dto/
│           ├── input/                      # 输入 DTO
│           │   ├── {Business}CreateInputDto.java
│           │   └── {Business}UpdateInputDto.java 等
│           └── output/                     # 输出 DTO
│               ├── {Business}DetailOutputDto.java
│               └── {Business}ListOutputDto.java 等
```

#### 代码示例

**`IIamUserClient`** - 用户服务客户端

- 使用 `@FeignClient` 注解指定服务名称
- 使用 `@PostMapping`、`@GetMapping` 等注解
- 使用 `@SkipUserIdCheck` 跳过用户ID检查（可选）

#### 服务模块

| 模块名称                  | 说明                                  |
|---------------------------|---------------------------------------|
| **machine-iam-client**    | IAM服务客户端，提供用户认证相关接口   |
| **machine-data-client**   | 数据服务客户端，提供数据管理相关接口  |
| **machine-ai-client**     | AI服务客户端，提供AI能力相关接口      |
| **machine-hrm-client**    | HRM服务客户端，提供人力资源相关接口   |
| **machine-crm-client**    | CRM服务客户端，提供客户关系相关接口   |
| **machine-scm-client**    | SCM服务客户端，提供供应链相关接口     |
| **machine-tpp-client**    | TPP服务客户端，提供第三方平台相关接口 |
| **machine-doc-client**    | 文档服务客户端，提供文档管理相关接口  |
| **machine-plugin-client** | 插件服务客户端，提供插件管理相关接口  |
| **machine-search-client** | 搜索服务客户端，提供跨服务品牌检索接口 |

---

### ⚙️ SERVICE 服务层规范

对应工程目录：`machine-services/`（machine-iam-service、machine-data-service、machine-ai-service、machine-hrm-service、machine-crm-service、machine-scm-service、machine-tpp-service、machine-doc-service、machine-plugin-service、machine-search-service）。

#### 技术栈
- **Spring Boot**: 4.0.7
- **MyBatis-Plus**: 版本由根 pom 统一管理（当前 3.5.17）
- **多数据源**: 使用 dynamic-datasource-spring-boot4；具体数据源由模块配置决定

#### 职责说明
核心业务逻辑实现，包含服务接口、数据访问层、事务管理

#### 设计模式
- 分层清晰，职责单一
- 支持 `@Transactional` 事务管理

#### 数据访问
DAO层 + Mapper层 + Entity层，支持复杂查询和批量操作

#### 目录结构

SERVICE 层负责核心业务逻辑与数据访问。**包名**：`com.machine.service.{module}.{business}`（如 `com.machine.service.data.tag`）。

```
machine-services/machine-{module}-service/
├── src/main/java/com/machine/service/{module}/
│   └── {business}/
│       ├── service/                       # 服务层
│       │   ├── I{Business}Service.java
│       │   └── impl/
│       │       └── {Business}ServiceImpl.java
│       ├── dao/                           # 数据访问层
│       │   ├── I{Business}Dao.java
│       │   ├── impl/
│       │   │   └── {Business}DaoImpl.java
│       │   └── mapper/
│       │       ├── entity/
│       │       │   └── {Business}Entity.java
│       │       └── {Business}Mapper.java   # Mapper 接口
│       └── server/                        # 对内 HTTP 接口（供 Feign 调用）
│           └── {Business}Server.java
```

#### 服务模块

| 模块名称                   | 说明                                            |
|----------------------------|-------------------------------------------------|
| **machine-iam-service**    | 身份认证服务，用户、角色、权限、组织管理        |
| **machine-data-service**   | 数据管理服务，智能标签、门店、素材、附件管理    |
| **machine-ai-service**     | AI智能服务，集成Spring AI框架，提供智能分析能力 |
| **machine-hrm-service**    | 人力资源服务，员工、部门、组织架构管理          |
| **machine-crm-service**    | 客户关系管理服务，客户、会员管理                |
| **machine-scm-service**    | 供应链管理服务，类目、属性、商品系列、商品（SPU / 商品 / SKU）与运费模板 |
| **machine-tpp-service**    | 第三方平台服务，微信、飞书、华为云等集成        |
| **machine-doc-service**    | 文档服务，文档管理和转换                        |
| **machine-plugin-service** | 插件服务，支持插件化扩展                        |
| **machine-search-service** | 搜索服务，基于 Elasticsearch 提供跨服务的品牌检索与分页裁决 |

---

### 🖥️ SERVER 服务器层规范

对应工程目录：`machine-servers/`。

#### 职责说明
提供基础设施服务和管理控制台，支持系统运维和监控。

#### 服务模块

| 模块名称                   | 说明                                                                   |
|----------------------------|------------------------------------------------------------------------|
| **machine-gateway-server** | API 网关，基于 Spring Cloud Gateway，统一入口、路由、限流熔断          |
| **machine-camunda-server** | 工作流服务器，Cibseven BPM（Camunda 分支）控制台，流程设计、监控与管理 |

---

### 🗄️ 数据层架构

#### 架构说明

多数据源架构设计，支持不同业务场景的数据存储需求。表结构与建库脚本见 [数据库设计文档](../database/README.md)。

#### 数据库选型

| 数据库/中间件 | 用途 |
| --- | --- |
| **MySQL** | 基础设施数据库，例如 Nacos、XXL-JOB；部分模块可按配置使用其他数据源 |
| **PostgreSQL** | 业务数据与工作流引擎数据；具体库名以[数据库文档](../database/README.md)及运行配置为准 |
| **Redis** | 缓存及其他由模块启用的 Redis 能力 |
| **Elasticsearch** | 品牌检索索引，由 `machine-search-service` 维护，需安装 IK 分词插件 |

数据库及外部中间件版本由部署环境决定。仓库中的部署文件或测试模块不必然表示所有服务都依赖相应组件。

---

## 🛠️ 技术栈选型

以下版本与根 [pom.xml](../../pom.xml) 中 `dependencyManagement` 一致，构建时以实际 pom 为准。

### 🚀 核心技术栈

| 分类              | 技术组件             | 版本（根 pom）          | 说明                                       |
|-------------------|----------------------|-------------------------|--------------------------------------------|
| **🏗️ 微服务框架** | Spring Cloud         | 2025.1.2                | 微服务基础框架                             |
|                   | Spring Cloud Alibaba | 2025.1.0.0              | 阿里云微服务生态                           |
| **🌐 Web 框架**   | Spring Boot          | 4.0.7                   | Web 应用框架                               |
| **🤖 AI 框架**    | Spring AI            | 2.0.0                   | Spring AI 集成                             |
|                   | Spring AI Alibaba    | 2.0.0-M1.1              | 阿里云 AI 集成                             |
| **🔧 服务治理**   | Nacos                | 随 Spring Cloud Alibaba | 服务注册与配置中心                         |
|                   | Spring Cloud Gateway | 随 Spring Cloud         | API 网关                                   |
|                   | OpenFeign            | 随 Spring Cloud         | 服务间调用                                 |
| **🔐 安全认证**   | Spring Security      | 随 Spring Boot          | 认证授权（OAuth2、JWT）                    |
| **⏰ 任务调度**   | XXL-JOB              | 3.4.2（xxl-job-core）   | 分布式任务调度                             |
| **💾 数据访问**   | MyBatis-Plus         | 3.5.17                  | ORM（mybatis-plus-spring-boot4-starter）   |
| **⚙️ 工作流引擎** | Cibseven BPM         | 2.2.0                   | 业务流程管理（cibseven-bom，Camunda 分支） |
| **🔍 链路追踪**   | SkyWalking           | 9.7.0（apm-toolkit）    | 分布式链路追踪                             |
| **🔎 搜索引擎**   | Elasticsearch       | 9.x（Java Client）     | 品牌检索；索引由 `machine-search-service` 维护 |
| **📚 API 文档**   | springdoc-openapi    | 3.1.0                   | OpenAPI 文档；swagger-annotations 2.2.52   |

---

### 🏗️ 基础设施与可选集成

Nacos、数据库、Redis、消息队列、对象存储、AI 服务及 XXL-JOB 等外部依赖按所部署模块配置。仓库提供相应的模块、Starter 或部署示例，不代表每种中间件都由本工程统一管理，也不意味着所有部署都必须启用。外部组件版本和拓扑以实际部署方案为准。

---

### 🔧 第三方集成

| 分类            | 技术组件 | 版本   | 状态      | 用途说明                     |
|-----------------|----------|--------|-----------|------------------------------|
| **💬 即时通讯** | 微信生态 | 4.8.6.B | ✅ 已集成 | 微信小程序、公众号、企业微信 |
| **☁️ 云服务**   | 华为云   | 3.2.4  | ✅ 已集成 | 华为云API网关                |
| **📋 办公协作** | 飞书     | 2.0.2  | ✅ 已集成 | 飞书开放平台                 |
| **🏢 企业服务** | 北森     | -      | ✅ 已集成 | 北森HR系统集成               |
| **🔐 身份认证** | JustAuth | 1.16.7 | ✅ 已集成 | 第三方登录集成               |

---

## 🎯 设计规范

### 📝 命名规范

| 层级           | 命名规范                                                       | 示例                     |
|----------------|----------------------------------------------------------------|--------------------------|
| **Controller** | `{Business}Controller`                                         | `DataTagController`      |
| **Business**   | `I{Business}Business` / `I{Business}BusinessImpl`              | `IDataTagBusiness`       |
| **Service**    | `I{Business}Service` / `{Business}ServiceImpl`                 | `IDataTagService`        |
| **DAO**        | `I{Business}Dao` / `{Business}DaoImpl`                         | `IDataTagDao`            |
| **Entity**     | `{Business}Entity`                                             | `DataTagEntity`          |
| **VO**         | `{Business}{Action}RequestVo` / `{Business}{Action}ResponseVo` | `DataTagCreateRequestVo` |
| **DTO**        | `{Business}{Action}InputDto` / `{Business}{Action}OutputDto`   | `DataTagCreateInputDto`  |

---

### 🔧 技术规范

#### 数据类型规范
- **主键ID**: 使用 `String` 类型，32位UUID格式
- **时间字段**: 使用 `Long` 类型，Unix时间戳（毫秒）
- **状态字段**: 使用枚举类型，如 `StatusEnum`

#### 注解使用规范
- **权限控制**: 使用 `@PreAuthorize` 注解
- **参数验证**: 使用 `@Validated` 和 `@NotNull`、`@NotBlank` 等注解
- **事务管理**: 使用 `@Transactional` 注解
- **日志记录**: 使用 `@Slf4j` 注解，记录关键操作

---

### 🔐 权限规范

#### 权限编码格式
- **功能权限**: 使用 `{APP}:{MODULE}:{DIRECTORY}:{BUSINESS}:{ACTION}` 格式，目录段可省略（模块下直接挂菜单时）
  - `APP`：`MACHINE` / `MANAGE_APP`（管理端）/ `PARTNER_APP`（伙伴端）/ `CUSTOMER_APP`（消费者端）/ `OPENAPI_APP`（开放平台）
  - `MODULE`：管理端一级模块，如 `SYSTEM`、`DATA`、`SCM`、`CRM`、`BI`、`PCE`、`AI`、`FM`、`HRM`
  - `DIRECTORY`：模块内的分组目录，如 `DATA` 下的 `COMMON`、`ORG`、`CONTENT`
  - 前端页面与按钮统一使用 `MANAGE_APP:...` 前缀，后端接口 `@PreAuthorize` 使用同一套编码
  - 编码层级必须与菜单层级同构：目录下的菜单、菜单下的按钮，编码逐级追加段
- **数据权限**: 通过组织架构和角色进行控制
- **API权限**: 使用 `@PreAuthorize("hasAuthority('权限编码')")` 注解

#### 菜单层级规范
管理端菜单固定为三级结构：**模块（MODULE）→ 分组目录（DIRECTORY）→ 菜单（MENU）**，按钮（BUTTON）挂在菜单下。

```
t_biam_permission
├── MODULE      MANAGE_APP:DATA          基础数据
├── DIRECTORY   MANAGE_APP:DATA:COMMON  通用资料
├── MENU        MANAGE_APP:DATA:COMMON:BRAND   品牌管理
└── BUTTON      MANAGE_APP:DATA:COMMON:BRAND:CREATE
```

- **不要平铺**：一个模块下的菜单超过 4~5 个就应分组，否则侧边栏难以浏览。
- **分组的判据是「数据主题 + 使用范围」**，不是「技术实现」：跨业务域共用的主数据（品牌、标签）放 `COMMON`，组织与渠道（区域、门店、供应商、加盟商、机器商家）放 `ORG`，内容资产（素材、消息模板）放 `CONTENT`。
- **不要用单一业务域命名跨域数据**：品牌、标签同时被商品、营销、CRM、内容使用，归到「商品资料」会造成语义错位，后续其他域引用时无处安放。目录名要能容纳未来 3~5 个菜单，不能只描述当前已有的 2 个。
- **新增菜单先并入已有目录**，确无归属再开新目录；新开目录时同步在 `t_biam_permission` 建 `DIRECTORY` 节点。
- 服务端有硬校验：菜单只能挂在模块或目录下，按钮只能挂在菜单或按钮下 —— 目录节点必须是 `DIRECTORY`，不能拿 `MENU` 充数。
- 前端路由里，目录节点只给 `path` + `meta`（无 `component`），菜单节点才带 `component`；`meta.code` 必须与数据库节点 `code` 完全一致，否则前端控制台报「找不到权限码对应的路由配置」。

#### 模块归属边界
- `MANAGE_APP:SYSTEM`：系统自身能力（用户/角色/组织、认证、日志中心、webhook、工作台）。判断标准：该功能是「系统怎么运行」。
- `MANAGE_APP:DATA`：全域主数据（品牌、门店、区域、素材、标签等）。判断标准：无业务状态机、全域共享、变更缓慢的参考数据。
- 带审核、上下架、价格、库存等状态机的对象（类目、属性、SPU、SKU）属于 `MANAGE_APP:SCM` 业务域，不进 `DATA`。
- **BFF 跟菜单走，数据跟主权走**：`MANAGE_APP:SYSTEM` 下那些「跨业务域聚合」的查询页——日志中心的附件日志、工作台的下载中心——其 Controller / Business 统一放在 `machine-iam-app` 的 `com.machine.app.iam.biam.*`，接口前缀 `iam/biam/*`；底层数据仍在原服务（`t_data_download`、附件与操作日志在 `machine-data-service`），BFF 只通过 client 聚合，不迁数据、不迁表。
  - 已落地：`iam/biam/attachment_log`（原 `admin/data/file_center/attachment_log`）、`iam/biam/download`（原 `admin/data/file_center/download`）
  - 页面内的文件下载地址由 BFF 用 `ObsFileService.generatePresignedUrl` 直接签发（`iam/biam/download/url`），不再让前端跨业务域去借「素材管理」的接口——前端模块之间保持零跨模块 import

> ⚠️ 菜单树由 `t_biam_permission` 驱动（前端按 `meta.code` 匹配路由定义）。调整模块归属或层级必须同步改权限树数据，仅改前端路由文件不会改变菜单挂载位置。

#### 权限编码示例

| 权限编码                                    | 说明             |
|---------------------------------------------|------------------|
| `MANAGE_APP:DATA:COMMON:BRAND:CREATE`      | 创建品牌         |
| `MANAGE_APP:DATA:COMMON:BRAND:UPDATE`      | 修改品牌         |
| `MANAGE_APP:DATA:COMMON:TAG:CREATE`        | 创建智能标签     |
| `MANAGE_APP:DATA:COMMON:TAG:UPDATE`        | 修改智能标签     |
| `MANAGE_APP:DATA:COMMON:TAG:DELETE`        | 删除智能标签     |
| `MANAGE_APP:DATA:ORG:SHOP:UPDATE`           | 修改门店         |
| `MANAGE_APP:DATA:CONTENT:MATERIAL:CREATE`   | 上传素材         |

---

### 🌐 上下文管理

#### 用户上下文
- **获取方式**: 通过 `AppContextHolder.getContext().getUserId()` 获取当前用户 ID；该类位于 `machine-base-sdk` 的 `com.machine.sdk.base.context` 包。

#### 请求追踪
- **链路追踪**: 使用 `traceId` 进行请求链路追踪

#### Feign 调用
- **自动传递**: 自动传递用户 ID 和 traceId 到下游服务

#### 跳过检查
- **注解使用**: 使用 `@SkipUserIdCheck` 注解跳过用户 ID 验证（Feign 调用链中可选）

---

## 📖 相关文档

### 🛠️ 开发规范

- [⚠️ 异常规范文档](EXCEPTION.md) - HTTP 状态码使用规范和异常处理机制
- [🌿 Git 规范文档](GIT_STANDARD.md) - 分支管理和提交规范
- [🔗 Webhook 对接规范](WEBHOOK_EVENT.md) - 事件推送接口规范
- [🔐 OAuth2 认证规范](auth2/REGISTERED_CLIENT.md) - 开放平台认证流程

### 🚀 部署指南

- [🏗️ 部署与配置](../deploy/README.md) - Nacos 配置模板、JVM 参数和 Docker 镜像构建说明

> 💡 **提示**：Nacos 配置文件中有空白模板和示例值，部署前需按运行环境补齐。

### 🗄️ 数据库设计

- [📊 数据库脚本清单](../database/README.md) - 仓库当前提供的建库、部分表结构及初始化脚本

> 💡 **提示**：该文档按仓库现有文件列出 SQL 脚本；并非所有模块的完整数据模型或生产迁移方案。
