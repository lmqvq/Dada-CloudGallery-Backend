# Dada-CloudGallery Backend 项目理解文档

## 项目概述

**项目名称**: mq-picture-backend  
**项目类型**: 基于 Spring Boot 的云图库平台后端  
**主要功能**: 图片上传、管理、搜索、分享的云图库系统  

这是一个功能完整的云图库平台后端项目，支持公共图库、私有空间、团队协作等多种使用场景。

## 技术架构

### 核心框架
- **Spring Boot 2.7.2**: 主框架
- **Spring MVC**: Web层框架
- **MyBatis Plus 3.5.2**: 数据访问层，支持分页和逻辑删除
- **Spring AOP**: 切面编程，用于权限校验和日志记录
- **Spring Scheduler**: 定时任务支持

### 数据存储
- **MySQL**: 主数据库，存储用户、图片、空间等核心数据
- **Redis**: 缓存和分布式Session存储（可选配置）
- **Elasticsearch**: 搜索引擎，支持图片全文检索（可选配置）
- **腾讯云COS**: 对象存储，用于图片文件存储

### 工具库
- **Hutool**: 通用工具库
- **Apache Commons Lang3**: 工具类
- **EasyExcel**: Excel处理
- **Lombok**: 注解简化代码
- **Jackson**: JSON处理
- **Caffeine**: 本地缓存

### 业务特性
- **Knife4j**: API文档生成（Swagger增强版）
- **微信集成**: 支持微信公众号和开放平台登录
- **权限控制**: 基于注解的权限校验
- **全局异常处理**: 统一异常处理机制
- **多环境配置**: 支持dev/test/prod环境

## 数据库设计

### 核心表结构

#### 1. 用户表 (user)
```sql
- id: 用户ID
- userAccount: 用户账号
- userPassword: 密码
- userName: 用户昵称
- userAvatar: 头像URL
- userRole: 用户角色(user/admin/vip/ban)
- vipExpireTime: 会员过期时间
- unionId: 微信开放平台ID
- mpOpenId: 微信公众号openId
```

#### 2. 图片表 (picture)
```sql
- id: 图片ID
- url: 图片URL
- thumbnailUrl: 缩略图URL
- name: 图片名称
- introduction: 图片简介
- category: 分类
- tags: 标签(JSON数组)
- picSize/picWidth/picHeight: 图片尺寸信息
- picScale: 宽高比
- picFormat: 图片格式
- userId: 创建用户ID
- spaceId: 所属空间ID
- reviewStatus: 审核状态(0-待审核/1-通过/2-拒绝)
- reviewMessage: 审核信息
- reviewerId: 审核人ID
```

#### 3. 空间表 (space)
```sql
- id: 空间ID
- spaceName: 空间名称
- spaceLevel: 空间级别(0-普通版/1-专业版/2-旗舰版)
- maxSize/maxCount: 最大容量限制
- totalSize/totalCount: 当前使用量
- userId: 创建用户ID
```

#### 4. 帖子相关表
- **post**: 帖子表，支持标题、内容、标签
- **post_thumb**: 帖子点赞表
- **post_favour**: 帖子收藏表

## 项目结构

### 包结构说明
```
com.mq.picturebackend/
├── annotation/          # 自定义注解(如@AuthCheck权限校验)
├── aop/                # 切面编程(权限拦截器、日志拦截器)
├── common/             # 通用类(响应封装、错误码、分页请求)
├── config/             # 配置类(COS、微信、跨域、MyBatis等)
├── constant/           # 常量定义
├── controller/         # 控制器层
├── esdao/             # Elasticsearch数据访问
├── exception/          # 异常处理
├── generate/           # 代码生成器
├── job/               # 定时任务
├── manager/           # 业务管理层(文件管理、上传策略)
├── mapper/            # MyBatis映射器
├── model/             # 数据模型
│   ├── dto/           # 数据传输对象
│   ├── entity/        # 实体类
│   ├── enums/         # 枚举类
│   └── vo/            # 视图对象
├── service/           # 服务层接口
├── utils/             # 工具类
└── wxmp/              # 微信公众号相关
```

## 核心业务功能

### 1. 用户管理
- **用户注册/登录**: 支持账号密码和微信登录
- **权限控制**: 基于角色的权限管理(user/admin/vip/ban)
- **会员系统**: 支持VIP会员功能

### 2. 图片管理
- **图片上传**: 支持文件上传和URL导入
- **图片处理**: 自动生成缩略图，提取图片元信息
- **图片审核**: 管理员可审核用户上传的图片
- **批量操作**: 支持批量上传、编辑、删除
- **图片搜索**: 支持按名称、标签、分类等多维度搜索

### 3. 空间管理
- **公共空间**: 所有用户可见的图片库
- **私有空间**: 用户个人图片空间
- **空间级别**: 不同级别有不同的容量限制
- **权限控制**: 空间所有者才能管理空间内容

### 4. 文件存储
- **腾讯云COS**: 主要的文件存储方案
- **上传优化**: 支持图片压缩、秒传等优化
- **CDN加速**: 通过COS实现图片加速访问

## 关键设计模式

### 1. 策略模式 - 图片上传
```java
// 抽象上传模板
PictureUploadTemplate
├── FilePictureUpload    # 文件上传策略
└── UrlPictureUpload     # URL上传策略
```

### 2. 模板方法模式 - 代码生成
- 使用FreeMarker模板生成Controller、Service、DTO等代码
- 支持快速生成标准CRUD功能

### 3. AOP切面编程
- **@AuthCheck**: 权限校验注解
- **LogInterceptor**: 请求日志记录
- **AuthInterceptor**: 权限拦截器

## 缓存策略

### 多级缓存设计
1. **本地缓存(Caffeine)**: 热点数据缓存，5分钟过期
2. **分布式缓存(Redis)**: 用户Session、图片查询结果缓存
3. **数据库**: 最终数据存储

### 缓存应用场景
- 图片列表查询结果缓存
- 用户信息缓存
- 空间信息缓存

## 安全设计

### 1. 权限控制
- 基于Session的用户认证
- 角色权限控制(RBAC)
- 空间级别的数据隔离

### 2. 数据校验
- 参数校验和业务规则校验
- 文件类型和大小限制
- SQL注入防护(MyBatis Plus)

### 3. 审核机制
- 图片内容审核流程
- 管理员审核权限控制

## 性能优化

### 1. 查询优化
- 数据库索引优化
- 分页查询限制
- 多级缓存减少数据库访问

### 2. 文件处理优化
- 图片压缩和缩略图生成
- CDN加速访问
- 异步文件处理

### 3. 接口优化
- 批量操作减少网络请求
- 懒加载和分页加载
- 响应数据精简

## 扩展性设计

### 1. 模块化设计
- 清晰的分层架构
- 接口与实现分离
- 可插拔的组件设计

### 2. 配置化
- 多环境配置支持
- 外部化配置管理
- 功能开关控制

### 3. 代码生成
- 标准化的CRUD代码生成
- 模板化的业务代码结构

## 部署配置

### 环境要求
- JDK 1.8+
- MySQL 5.7+
- Redis (可选)
- Elasticsearch (可选)
- 腾讯云COS账号

### 配置说明
- 数据库连接配置
- Redis缓存配置
- 腾讯云COS配置
- 微信开放平台配置

这个项目展现了现代Java Web应用的最佳实践，包含了完整的业务功能、良好的架构设计和性能优化策略。
