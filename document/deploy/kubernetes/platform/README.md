# 平台资源

集群级公共资源与约定。清单文件只放 `yaml`，说明统一收在本文件。

[← 返回集群部署](README.md)

## 命名空间

清单：[namespace.yaml](namespace.yaml)，名称 `cj-app-sjzx-prod`（与各模块 `deploy.yml` 一致）。

```bash
kubectl apply -f namespace.yaml
kubectl get ns cj-app-sjzx-prod
```

## 镜像拉取凭据

`imagePullSecrets` 名称为 `xjzc.super.app`，需在各命名空间创建，内容为 Harbor 账号的 docker-registry Secret：

```bash
kubectl -n cj-app-sjzx-prod create secret docker-registry xjzc.super.app \
  --docker-server=<harbor-host> \
  --docker-username=<user> \
  --docker-password=<password>

kubectl -n cj-app-sjzx-prod get secret xjzc.super.app
```

> 凭据不入仓。本地与 CI 通过环境变量或密钥管理系统注入。

## StorageClass

有状态中间件（MySQL、PostgreSQL、MinIO、Elasticsearch 等）需要可用的 StorageClass：

```bash
kubectl get storageclass
```

默认值待按集群供给方式确认后填入中间件清单的 `storageClassName`。未确认前先使用集群默认 StorageClass。

## 外部入口

对外暴露方式待确认，二选一：

- **Ingress**：需要集群已安装 Ingress Controller（`kubectl get ingressclass`）。
- **NodePort**：无 Controller 时的兜底方案。

网关 `machine-gateway-server` 是主要入口；中间件管理台（Nacos、XXL-Job、MinIO 控制台等）建议只在集群内网暴露，不配置 Ingress。

## 密钥约定

- 应用与中间件的密码、连接串**不写入清单**，统一走 `Secret` + `envFrom` / `valueFrom`。
- 禁止在 `k8s/` 下提交明文密码；示例值统一写成 `XXX`。
