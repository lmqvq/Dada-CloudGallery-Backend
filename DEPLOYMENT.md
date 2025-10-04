# 部署指南

本文档介绍如何在不同环境下部署 Dada-CloudGallery-Backend 项目。

## 目录
- [本地开发环境](#本地开发环境)
- [测试环境部署](#测试环境部署)
- [生产环境部署](#生产环境部署)
- [Docker 部署](#docker-部署)
- [常见问题](#常见问题)

## 本地开发环境

### 1. 环境准备

确保已安装：
- JDK 1.8+
- Maven 3.6+
- MySQL 5.7+
- Redis（可选）
- IDE（推荐 IntelliJ IDEA）

### 2. 数据库配置

```sql
-- 创建数据库
CREATE DATABASE mq_picture DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 导入表结构
USE mq_picture;
source sql/create_table.sql;
```

### 3. 配置文件

复制配置文件模板：
```bash
cp application.yml.example src/main/resources/application.yml
```

修改 `application.yml` 中的配置：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/mq_picture
    username: your_username
    password: your_password

# 腾讯云 COS 配置
cos:
  client:
    secretId: your_secret_id
    secretKey: your_secret_key
    region: ap-guangzhou
    bucket: your-bucket
```

### 4. 启动项目

```bash
# 使用 Maven
mvn spring-boot:run

# 或者在 IDE 中运行 MainApplication
```

访问 API 文档：http://localhost:8101/api/doc.html

## 测试环境部署

### 1. 打包项目

```bash
mvn clean package -DskipTests
```

### 2. 上传到服务器

```bash
scp target/mq-picture-backend-0.0.1-SNAPSHOT.jar user@server:/path/to/app/
scp application-test.yml user@server:/path/to/app/
```

### 3. 启动服务

```bash
# 后台启动
nohup java -jar mq-picture-backend-0.0.1-SNAPSHOT.jar --spring.profiles.active=test > app.log 2>&1 &

# 查看日志
tail -f app.log
```

## 生产环境部署

### 1. 环境准备

- 配置防火墙规则
- 配置 Nginx 反向代理
- 配置 SSL 证书
- 配置数据库主从复制（可选）
- 配置 Redis 集群（可选）

### 2. Nginx 配置

```nginx
server {
    listen 80;
    server_name your-domain.com;
    
    # 重定向到 HTTPS
    return 301 https://$server_name$request_uri;
}

server {
    listen 443 ssl;
    server_name your-domain.com;
    
    ssl_certificate /path/to/cert.pem;
    ssl_certificate_key /path/to/key.pem;
    
    location /api/ {
        proxy_pass http://localhost:8101/api/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```

### 3. 使用 Systemd 管理服务

创建服务文件 `/etc/systemd/system/mq-picture.service`：

```ini
[Unit]
Description=MQ Picture Backend
After=network.target

[Service]
Type=simple
User=your-user
WorkingDirectory=/path/to/app
ExecStart=/usr/bin/java -jar -Xms512m -Xmx1024m -Dspring.profiles.active=prod mq-picture-backend-0.0.1-SNAPSHOT.jar
Restart=always
RestartSec=10

[Install]
WantedBy=multi-user.target
```

管理服务：
```bash
# 启动服务
sudo systemctl start mq-picture

# 设置开机自启
sudo systemctl enable mq-picture

# 查看状态
sudo systemctl status mq-picture

# 查看日志
journalctl -u mq-picture -f
```

## Docker 部署

### 1. 创建 Dockerfile

```dockerfile
FROM openjdk:8-jre-slim

WORKDIR /app

COPY target/mq-picture-backend-0.0.1-SNAPSHOT.jar app.jar
COPY application-prod.yml application-prod.yml

EXPOSE 8101

ENV JAVA_OPTS="-Xms512m -Xmx1024m"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar --spring.profiles.active=prod"]
```

### 2. 构建镜像

```bash
docker build -t mq-picture-backend:1.0.0 .
```

### 3. 运行容器

```bash
docker run -d \
  --name mq-picture-backend \
  -p 8101:8101 \
  -v /path/to/logs:/app/logs \
  --restart=always \
  mq-picture-backend:1.0.0
```

### 4. Docker Compose

创建 `docker-compose.yml`：

```yaml
version: "3.8"

services:
  app:
    image: mq-picture-backend:1.0.0
    container_name: mq-picture-backend
    ports:
      - "8101:8101"
    environment:
      - SPRING_PROFILES_ACTIVE=prod
      - JAVA_OPTS=-Xms512m -Xmx1024m
    volumes:
      - ./logs:/app/logs
      - ./application-prod.yml:/app/application-prod.yml
    restart: always
    depends_on:
      - mysql
      - redis

  mysql:
    image: mysql:5.7
    container_name: mq-picture-mysql
    environment:
      MYSQL_ROOT_PASSWORD: your_password
      MYSQL_DATABASE: mq_picture
    ports:
      - "3306:3306"
    volumes:
      - mysql-data:/var/lib/mysql
      - ./sql:/docker-entrypoint-initdb.d
    restart: always

  redis:
    image: redis:7-alpine
    container_name: mq-picture-redis
    ports:
      - "6379:6379"
    command: redis-server --requirepass your_redis_password
    volumes:
      - redis-data:/data
    restart: always

volumes:
  mysql-data:
  redis-data:
```

启动服务：
```bash
docker-compose up -d
```

## 性能优化

### 1. JVM 参数调优

```bash
java -jar \
  -Xms1g -Xmx2g \
  -XX:+UseG1GC \
  -XX:MaxGCPauseMillis=200 \
  -XX:+HeapDumpOnOutOfMemoryError \
  -XX:HeapDumpPath=/path/to/dumps/ \
  app.jar
```

### 2. 数据库优化

- 添加合适的索引
- 配置连接池参数
- 开启慢查询日志
- 定期优化表

### 3. Redis 缓存优化

- 配置合理的过期时间
- 使用 Redis 集群
- 监控缓存命中率

## 监控和日志

### 1. 应用监控

- Spring Boot Actuator
- Prometheus + Grafana
- Skywalking

### 2. 日志收集

- ELK Stack (Elasticsearch, Logstash, Kibana)
- 配置日志轮转

## 常见问题

### 1. 端口被占用

```bash
# 查找占用端口的进程
lsof -i :8101

# 杀死进程
kill -9 <PID>
```

### 2. 内存溢出

- 增加 JVM 堆内存
- 检查内存泄漏
- 分析堆转储文件

### 3. 数据库连接失败

- 检查数据库是否启动
- 检查连接配置
- 检查防火墙规则

### 4. 文件上传失败

- 检查 COS 配置
- 检查文件大小限制
- 检查网络连接

## 安全建议

1. 定期更新依赖版本
2. 使用强密码
3. 启用 HTTPS
4. 配置防火墙规则
5. 定期备份数据
6. 监控异常日志
7. 使用安全的 Session 配置

## 备份策略

### 数据库备份

```bash
# 每日备份
0 2 * * * mysqldump -u root -p mq_picture > /backup/mq_picture_$(date +\%Y\%m\%d).sql

# 保留最近 7 天的备份
find /backup -name "mq_picture_*.sql" -mtime +7 -delete
```

### 文件备份

定期备份上传的文件和配置文件。

---

更多问题请查看 [FAQ](FAQ.md) 或提交 Issue。
