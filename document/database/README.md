# 数据库文档

本文档索引仓库中实际提供的 MySQL 和 PostgreSQL 建库、表结构及初始化数据脚本。连接地址、数据库账号和运行时数据源映射由部署环境及 Nacos 配置决定；请勿仅根据服务名推断目标数据库。

[返回项目首页](../../README.md) · [部署与配置](../deploy/README.md)

## 数据库清单

### MySQL

[建库脚本](mysql/table/schema.sql)当前创建以下数据库，并提供对应的表结构脚本：

| 数据库 | 用途 | 表结构脚本 |
| --- | --- | --- |
| `machine_nacos` | Nacos | [machine-nacos-table.sql](mysql/table/machine-nacos-table.sql) |
| `machine_xxljob` | XXL-Job | [machine-xxljob-table.sql](mysql/table/machine-xxljob-table.sql) |

MySQL 初始化数据：

| 文件 | 用途 |
| --- | --- |
| [machine-xxljob-data.sql](mysql/data/machine-xxljob-data.sql) | XXL-Job 初始化数据 |

### PostgreSQL

[建库脚本](postgresql/table/schema.sql)当前创建以下数据库，并提供对应的表结构脚本：

| 数据库 | 用途 | 表结构脚本 |
| --- | --- | --- |
| `machine_camunda` | Cibseven 工作流引擎 | 由引擎自动建表 |
| `machine_iam` | IAM | [base-table](postgresql/table/biam/machine-biam-base-table.sql)、[base-log](postgresql/table/biam/machine-biam-log-table.sql)、[oauth2-table](postgresql/table/biam/machine-biam-oauth2-table.sql)、[webhook-table](postgresql/table/biam/machine-biam-webhook-table.sql) |
| `machine_data` | 数据管理 | [base](postgresql/table/data/machine-data-base-table.sql)、[brand](postgresql/table/data/machine-data-brand-table.sql)、[file](postgresql/table/data/machine-data-file-table.sql)、[tag](postgresql/table/data/machine-data-tag-table.sql) |
| `machine_ai` | AI | [base](postgresql/table/ai/machine-ai-base-table.sql)、[chat](postgresql/table/ai/machine-ai-chat-table.sql) |
| `machine_hrm` | HRM | [machine-hrm-table.sql](postgresql/table/machine-hrm-table.sql) |
| `machine_crm` | CRM | [identity](postgresql/table/crm/machine-crm-identity-table.sql)、[business](postgresql/table/crm/machine-crm-business-table.sql) |
| `machine_scm` | SCM | [base](postgresql/table/scm/machine-scm-base-table.sql)、[category](postgresql/table/scm/machine-scm-category-table.sql)、[product](postgresql/table/scm/machine-scm-product-table.sql) |
| `machine_tpp` | TPP | [machine-tpp-table.sql](postgresql/table/machine-tpp-table.sql) |

PostgreSQL 初始化数据：

| 文件 | 用途 |
| --- | --- |
| [machine-iam_biam-data.sql](postgresql/data/iam/machine-iam_biam-data.sql) | IAM 初始化数据 |
| [machine-data_base-data.sql](postgresql/data/data/machine-data_base-data.sql)、[machine-data_area-data.sql](postgresql/data/data/machine-data_area-data.sql) | Data 初始化数据 |
| [machine-scm_base-data.sql](postgresql/data/scm/machine-scm_base-data.sql) | SCM 初始化数据 |

## 文件目录

```text
document/database/
├── mysql/
│   ├── table/
│   │   ├── schema.sql
│   │   ├── machine-nacos-table.sql
│   │   └── machine-xxljob-table.sql
│   └── data/
│       └── machine-xxljob-data.sql
└── postgresql/
    ├── table/
    │   ├── schema.sql
    │   ├── ai/
    │   ├── biam/
    │   ├── crm/
    │   ├── data/
    │   ├── scm/
    │   ├── machine-hrm-table.sql
    │   ├── machine-plugin-table.sql
    │   └── machine-tpp-table.sql
    ├── data/
    │   ├── iam/
    │   │   └── machine-iam_biam-data.sql
    │   ├── data/
    │   │   ├── machine-data_base-data.sql
    │   │   └── machine-data_area-data.sql
    │   └── scm/
    │       └── machine-scm_base-data.sql
```
