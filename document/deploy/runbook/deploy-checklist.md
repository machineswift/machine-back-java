# 集群部署验收单

部署前自检与部署后验收，逐项执行并勾选。任一项失败即停止，不要继续下一步。

[← 返回运维手册](README.md) · [集群说明](../kubernetes/README.md)

## A. 部署前

| # | 检查项 | 命令 | 期望 |
| --- | --- | --- | --- |
| A1 | 集群可访问 | `kubectl version --short` | 客户端与服务端版本一致 |
| A2 | 命名空间存在 | `kubectl get ns cj-app-sjzx-prod` | `Active` |
| A3 | 拉取凭据存在 | `kubectl -n cj-app-sjzx-prod get secret xjzc.super.app` | 存在 |
| A4 | StorageClass 可用 | `kubectl get storageclass` | 至少一个默认 SC |
| A5 | 镜像已推送 | `docker pull <registry>/<project>/<module>:<tag>` | 拉取成功 |
| A6 | 镜像版本已确定 | 查看 `deploy.yml` 的 `image` | `{{imageVersion}}` 已替换为具体 tag，**不是** `dev` 浮动标签 |
| A7 | 副本数已确认 | 查看 `deploy.yml` 的 `replicas` | `{{replicat}}` 已替换为整数 |
| A8 | 配置已导入 Nacos | 在 Nacos 控制台按 dataId 检索 | 与 [config/nacos/](../config/nacos/) 一致 |
| A9 | 中间件就绪 | `kubectl -n cj-app-sjzx-prod get pods` | 依赖的中间件 `Running`（见 [k8s/middleware/](../kubernetes/middleware/)） |

## B. 部署后

| # | 检查项 | 命令 | 期望 |
| --- | --- | --- | --- |
| B1 | Pod 全部就绪 | `kubectl -n cj-app-sjzx-prod get deploy,statefulset` | `READY` 等于期望副本数 |
| B2 | 无异常重启 | `kubectl -n cj-app-sjzx-prod get pods` | `RESTARTS` 为 0 或稳定 |
| B3 | 无 CrashLoop | `kubectl -n cj-app-sjzx-prod get pods \| grep -i crashloop` | 无输出 |
| B4 | 启动日志无异常 | `kubectl -n cj-app-sjzx-prod logs deploy/<module> --tail=200` | 无 `ERROR` / `Exception` 关键堆栈 |
| B5 | 服务已注册 | Nacos 控制台服务列表 | 目标服务与实例数正确 |
| B6 | 健康检查通过 | `kubectl -n cj-app-sjzx-prod exec deploy/<module> -- wget -qO- localhost:8080/actuator/health` | `status: UP` |
| B7 | 内部连通 | `kubectl -n cj-app-sjzx-prod run nettest --rm -it --image=busybox --restart=Never -- telnet <svc> <port>` | 连通 |
| B8 | 网关入口可用 | `curl -i http://<ingress-or-nodeport>/` | 返回非 5xx |
| B9 | APM 有数据 | SkyWalking UI（OAP 地址见集群约定） | 服务出现在拓扑中 |
| B10 | 日志接入 | `kubectl -n cj-app-sjzx-prod logs deploy/<module> \| head` | 有输出且时间正确 |

## C. 回滚预案

| 场景 | 操作 |
| --- | --- |
| 新版本启动失败 | `kubectl -n cj-app-sjzx-prod rollout undo deploy/<module>` |
| 需指定版本回滚 | `kubectl -n cj-app-sjzx-prod set image deploy/<module> <container>=<image>:<previous-tag>` |
| 中间件异常 | 回退清单到上一提交（`kubectl apply -f <file>`），数据目录保持不动 |

## D. 记录

| 项 | 内容 |
| --- | --- |
| 部署人 | |
| 部署时间 | |
| 镜像版本 | |
| 相关提交 | |
| 异常与处理 | |
