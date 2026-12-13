## 网络

```bash
docker network create machine
```

## 离线安装

```bash
docker save -o jenkins_2.588-jdk25.tar jenkins/jenkins:2.588-jdk25

docker load -i jenkins_2.588-jdk25.tar
```

## 创建数据目录

```bash
sudo mkdir -p /srv/data/jenkins


sudo chown -R 1000:1000 /srv/data/jenkins
sudo chmod 750 /srv/data/jenkins
```

## 宿主机上 docker.sock 的真实 GID

```bash
stat -c '%g' /var/run/docker.sock
```


## docker部署
```text
docker run -d \
  --name jenkins \
  --hostname jenkins \
  --network machine \
  -p 18080:8080 -p 50000:50000 \
  -v /srv/data/jenkins:/var/jenkins_home \
  -v /var/run/docker.sock:/var/run/docker.sock \
  -v /usr/bin/docker:/usr/bin/docker \
  --group-add 981 \
  -e TZ=Asia/Shanghai \
  --cpus=4 \
  --memory=8g \
  --restart unless-stopped \
  jenkins/jenkins:2.588-jdk25
```

## 查看 admin 密码
```text
docker logs jenkins | grep "Please use the following password"
# 或
cat /srv/data/jenkins/secrets/initialAdminPassword

root/root
```