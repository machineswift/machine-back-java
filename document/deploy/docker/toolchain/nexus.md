## 网络

```bash
docker network create machine
```

## 离线安装

```bash
docker save -o nexus3_3.96.5.tar sonatype/nexus3:3.96.5

docker load -i nexus3_3.96.5.tar
```

## 创建数据目录

```bash
sudo mkdir -p /srv/data/nexus

sudo chown -R 200:200 /srv/data/nexus
sudo chmod 750 /srv/data/nexus
```

### docker部署
```text
docker run -d \
    --name nexus \
    --hostname nexus \
    --network machine \
    -p 28081:8081 \
    -v /srv/data/nexus:/nexus-data \
    --cpus=4 \
    --memory=8g \
    --restart unless-stopped \
sonatype/nexus3:3.96.5
```

### 查看 admin 密码
```text
docker exec nexus cat /nexus-data/admin.password
16e83f51-282f-44ef-94ae-60590722a6ee
```

### setting.xml 配置
```text
1.复制当前目录下面的 setting.xml
2.修改 mirrors-->mirror-->url 里面的ip和端口
```