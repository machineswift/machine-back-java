## 网络

```bash
docker network create machine
```

## 离线安装

```bash
docker save -o mysql_26.10.tar mysql:26.10

docker load -i mysql_26.10.tar
```

## 创建数据目录

```bash
sudo mkdir -p /srv/data/mysql/{data,backups,conf.d}

sudo chown -R 999:999 /srv/data/mysql/data
sudo chmod 755 /srv/data/mysql/conf.d
```

## 启动 mysql

```bash
docker run -d \
    --name mysql   \
    --hostname mysql \
    --network machine \
    -p 3306:3306 \
    -v /srv/data/mysql/data:/var/lib/mysql \
    -v /srv/data/mysql/backups:/backups \
    -v /srv/data/mysql/conf.d:/etc/mysql/conf.d \
    -e MYSQL_ROOT_PASSWORD=root \
    --cpus=2 \
    --memory=4g \
    --restart unless-stopped \
    mysql:26.10 \
    --mysql-native-password=ON \
    --character-set-server=utf8mb4 \
    --collation-server=utf8mb4_general_ci
```