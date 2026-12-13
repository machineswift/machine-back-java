# 基础镜像
FROM machine_erp_base:2026

# 工作目录
WORKDIR /app

ADD target/machine-iam-app.jar .

# 暴露服务端口
EXPOSE 8080

# JVM 参数
ENV SKY_AGENT="" \
    JAVA_OPTS="" \
    PARAMS=""

# 启动应用
ENTRYPOINT ["sh","-c","exec java -Djava.awt.headless=true ${JAVA_OPTS} ${SKY_AGENT} -jar machine-iam-app.jar ${PARAMS}"]