# 集群中间件清单

平台中间件的 K8s 清单。**当前尚未提供具体清单**，本文件是落地清单与取舍说明。

[← 返回集群部署](../README.md) · [端口表](../../port-matrix.md)

## 命名与组织

- 一个组件一个文件：`<component>.yaml`，多资源用 `---` 分隔（StatefulSet / Service / PVC 等）。
- 端口沿用 [port-matrix.md](../../port-matrix.md) 的**容器内端口**，不重复定义宿主机端口。
- 镜像版本与 [部署总览 BOM](../../README.md#组件清单bom) 保持一致。

## 落地清单

### 第一优先（有状态 + 强依赖）

| 组件 | 文件 | 资源类型 | 状态 |
| --- | --- | --- | --- |
| MySQL | `mysql.yaml` | StatefulSet + Service + PVC | ☐ 待提供 |
| PostgreSQL | `postgresql.yaml` | StatefulSet + Service + PVC | ☐ 待提供 |
| Redis | `redis.yaml` | Deployment + Service | ☐ 待提供 |
| Nacos | `nacos.yaml` | StatefulSet + Service | ☐ 待提供 |

### 第二优先

| 组件 | 文件 | 资源类型 | 状态 |
| --- | --- | --- | --- |
| MinIO | `minio.yaml` | StatefulSet + Service + PVC | ☐ 待提供 |
| RocketMQ | `rocketmq.yaml` | NameServer + Broker + Service | ☐ 待提供 |
| RabbitMQ | `rabbitmq.yaml` | StatefulSet + Service | ☐ 待提供 |
| XXL-Job | `xxljob.yaml` | Deployment + Service | ☐ 待提供 |
| SkyWalking | `skywalking.yaml` | OAP + UI + Service | ☐ 待提供 |

### 按需（可能走云托管，先确认再写清单）

| 组件 | 文件 | 说明 |
| --- | --- | --- |
| Elasticsearch | `elasticsearch.yaml` | 若用云搜索，只写接入说明 |
| Doris | `doris.yaml` | 若用云 OLAP，只写接入说明 |
| Milvus | `milvus.yaml` | 若用云向量库，只写接入说明 |
| ScyllaDB | `scylladb.yaml` | 若用云宽列库，只写接入说明 |

## 编写规范

1. **不写明文密钥**：密码、连接串走 `Secret`（约定见 [../platform/README.md](../platform/README.md)）。
2. **必须设探针**：`readinessProbe` + `livenessProbe`，端口取自端口表。
3. **必须设资源**：`requests` / `limits`，参考本地 Docker 文档的 `--cpus` / `--memory`。
4. **必须有 PVC**：有状态组件挂载 PVC，`storageClassName` 待 [platform](../platform/README.md) 确认。
5. **单副本起步**：集群级中间件先 `replicas: 1`，验证通过后再扩展。
6. **不引入 Helm**：本目录为文档型仓库，清单直接 `kubectl apply` 即可。

## 验证（每个组件落地后）

```bash
kubectl -n cj-app-sjzx-prod get pods,svc,pvc
kubectl -n cj-app-sjzx-prod logs statefulset/<component> --tail=100
kubectl -n cj-app-sjzx-prod run nettest --rm -it --image=busybox --restart=Never \
  -- telnet <component> <container-port>
```
