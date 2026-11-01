# 基础镜像
FROM machine_erp_base:2026

# 设置工作目录
WORKDIR /app

# 将当前目录下的jar包复制到docker容器
COPY ./machine-services/machine-data-service/target/machine-data-service.jar ./machine-data-service.jar

# 暴露端口
EXPOSE 8080

# 启动参数
ENV SKY_AGENT=""
ENV JAVA_OPTS=""
ENV PARAMS=""

# 指定docker容器启动时运行jar包
ENTRYPOINT ["sh","-c","java ${SKY_AGENT} -jar $JAVA_OPTS machine-data-service.jar $PARAMS"]