# Dada-CloudGallery-Backend - 云图库平台

<div align="center">
  <img src="https://img.shields.io/badge/Java-1.8+-blue" alt="Java Version">
  <img src="https://img.shields.io/badge/Spring%20Boot-2.7.2-brightgreen" alt="Spring Boot Version">
  <img src="https://img.shields.io/badge/MyBatis%20Plus-3.5.2-red" alt="MyBatis Plus Version">
  <img src="https://img.shields.io/badge/License-Apache%202.0-orange" alt="License">
</div>

## 📖 项目介绍

Dada-CloudGallery-Backend 是一个功能完整的云图库平台后端项目，支持图片上传、管理、搜索、分享等功能。项目采用现代化的技术栈，具有良好的架构设计和性能优化策略。

### ✨ 核心特性

- 🖼️ **图片管理**：支持文件上传和 URL 导入，自动生成缩略图
- 🔍 **智能搜索**：支持按名称、标签、分类等多维度搜索（集成 Elasticsearch）
- 👥 **用户系统**：完整的用户注册登录、权限管理、会员体系
- 📦 **空间管理**：公共空间和私有空间，灵活的权限控制
- 🎯 **邀请系统**：用户邀请码功能，实时排行榜（基于 Redis ZSET）
- 🔐 **安全审核**：图片内容审核机制，管理员审核流程
- 📱 **微信集成**：支持微信公众号和开放平台登录
- 🚀 **高性能**：多级缓存策略，CDN 加速，异步处理

## 🏗️ 技术架构

### 后端技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Spring Boot | 2.7.2 | 核心框架 |
| MyBatis Plus | 3.5.2 | 持久层框架 |
| MySQL | 5.7+ | 主数据库 |
| Redis | 7.0+ | 缓存和排行榜 |
| Elasticsearch | 7.x | 搜索引擎（可选）|
| 腾讯云 COS | - | 对象存储 |
| Knife4j | 3.0.3 | API 文档 |
| Hutool | 5.8.8 | 工具库 |
| Caffeine | 2.9.1 | 本地缓存 |

### 架构设计

```
┌─────────────────────────────────────────┐
│           Controller Layer              │
│  (API接口、参数校验、权限控制)            │
└─────────────────┬───────────────────────┘
                  │
┌─────────────────▼───────────────────────┐
│            Service Layer                │
│     (业务逻辑、事务管理)                  │
└─────────────────┬───────────────────────┘
                  │
┌─────────────────▼───────────────────────┐
│          Manager Layer                  │
│   (文件管理、上传策略、缓存管理)           │
└─────────────────┬───────────────────────┘
                  │
┌─────────────────▼───────────────────────┐
│           Mapper Layer                  │
│        (数据访问、SQL映射)                │
└─────────────────────────────────────────┘
```

## 🚀 快速开始

### 环境要求

- JDK 1.8+
- MySQL 5.7+
- Redis 7.0+（可选）
- Maven 3.6+
- 腾讯云 COS 账号（图片存储）

### 安装步骤

1. **克隆项目**
```bash
git clone https://github.com/lmqvq/Dada-CloudGallery-Backend.git
cd Dada-CloudGallery-Backend
```

2. **创建数据库**
```sql
CREATE DATABASE mq_picture DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

3. **导入数据库表结构**
```bash
mysql -u root -p mq_picture < sql/create_table.sql
```

4. **配置文件**

复制 `application.yml.example` 为 `application.yml`，并修改以下配置：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/mq_picture
    username: your_username
    password: your_password

  redis:
    host: localhost
    port: 6379
    password: your_redis_password

# 腾讯云 COS 配置
cos:
  client:
    accessKey: your_access_key
    secretKey: your_secret_key
    region: ap-guangzhou
    bucket: your-bucket-name
```

5. **启动项目**
```bash
mvn clean package
java -jar target/mq-picture-backend-0.0.1-SNAPSHOT.jar
```

6. **访问接口文档**

打开浏览器访问：`http://localhost:8080/api/doc.html`

## 📚 核心功能模块

### 用户管理
- 用户注册/登录（账号密码、微信登录）
- 基于角色的权限管理（user/admin/vip/ban）
- VIP 会员系统
- 用户邀请码和排行榜

### 图片管理
- 多种上传方式（文件上传、URL 导入）
- 自动生成缩略图和提取元信息
- 图片审核流程
- 批量操作支持
- 多维度搜索

### 空间管理
- 公共空间和私有空间
- 不同级别的容量限制
- 空间权限控制

### 邀请排行榜
- 基于 Redis ZSET 实现
- 实时排名查询
- 支持查询 Top N 和用户周围排名
- 自定义邀请码

## 📖 API 文档

项目集成了 Knife4j，启动后访问 `http://localhost:8080/api/doc.html` 查看完整的 API 文档。

主要接口分类：
- 用户接口：`/api/user/*`
- 图片接口：`/api/picture/*`
- 空间接口：`/api/space/*`
- 邀请接口：`/api/invite/*`
- 帖子接口：`/api/post/*`

## 🔧 配置说明

### 多环境配置

项目支持多环境配置：
- `application-dev.yml`：开发环境
- `application-test.yml`：测试环境
- `application-prod.yml`：生产环境

切换环境：
```yaml
spring:
  profiles:
    active: dev  # 可选：dev, test, prod
```

### 功能开关

```yaml
# 是否开启 Redis 缓存
spring.redis.enabled: true

# 是否开启 Elasticsearch
elasticsearch.enabled: false

# 是否开启微信登录
wx.open.enable: true
```

## 🤝 贡献指南

欢迎贡献代码！请查看 [CONTRIBUTING.md](CONTRIBUTING.md) 了解详细的贡献指南。

### 开发流程

1. Fork 本项目
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 开启 Pull Request

## 📄 开源协议

本项目采用 [Apache 2.0](LICENSE) 协议开源。

## 👥 贡献者

感谢所有为这个项目做出贡献的开发者！

## 📧 联系方式

- Issue：[GitHub Issues](https://github.com/lmqvq/Dada-CloudGallery-Backend/issues)
- Email：lmqicu@qq.com
- 在线体验：https://cloudgallery.online

## ⭐ Star History

如果这个项目对你有帮助，欢迎 Star 支持！

## 📝 更新日志

查看 [CHANGELOG.md](CHANGELOG.md) 了解版本更新历史。

---

**Made with ❤️ by LMQICU Team**
