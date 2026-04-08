# 1. 基础镜像：必须改为 8-jdk 或 openjdk:8-jre
FROM openjdk:8-jdk-slim

# 2. 作者信息（可选）
LABEL maintainer="caoshubin"

# 3. 复制 Jar 包：将你本地 target 目录下的 jar 包复制到容器里并改名为 app.jar
# 注意：执行 docker build 前必须先在本地 mvn clean package 成功
COPY target/*.jar app.jar

# 4. 启动命令：告诉容器启动时执行 java -jar /app.jar
ENTRYPOINT ["java", "-jar", "/app.jar"]