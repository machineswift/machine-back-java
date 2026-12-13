## 网络

```bash
docker network create machine
```

## maven离线安装

```bash
docker save -o maven_3.10.0-amazoncorretto-25.tar maven:3.10.0-amazoncorretto-25

docker load -i maven_3.10.0-amazoncorretto-25.tar
```