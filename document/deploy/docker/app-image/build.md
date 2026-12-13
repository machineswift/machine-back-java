## 构建

```bash
docker build -t machine_erp_base:2026 .
docker save -o machine_erp_base_2026.tar machine_erp_base:2026
```
## 离线安装

```bash
docker load -i machine_erp_base_2026.tar
```