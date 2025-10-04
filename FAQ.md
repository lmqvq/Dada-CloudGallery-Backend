# 常见问题 FAQ

本文档收集了项目使用过程中的常见问题和解决方案。

## 目录
- [安装和配置](#安装和配置)
- [运行问题](#运行问题)
- [功能使用](#功能使用)
- [性能优化](#性能优化)
- [其他问题](#其他问题)

## 安装和配置

### Q: 如何配置数据库连接？

A: 修改 `application.yml` 中的数据库配置：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/mq_picture
    username: your_username
    password: your_password
```

### Q: 是否必须配置 Redis？

A: Redis 不是必须的。如果不使用 Redis，注释掉配置文件中的 Redis 相关配置，并且不要配置分布式 Session。

### Q: 如何获取腾讯云 COS 配置？

A:
1. 登录腾讯云控制台
2. 进入对象存储 COS 服务
3. 创建存储桶
4. 获取 SecretId 和 SecretKey
5. 配置到 `application.yml` 中

### Q: 微信登录如何配置？

A:
1. 注册微信公众平台或开放平台账号
2. 创建应用获取 AppId 和 AppSecret
3. 配置到 `application.yml` 的 `wx.mp` 或 `wx.open` 部分

## 运行问题

### Q: 启动时报错 "Cannot load driver class: com.mysql.cj.jdbc.Driver"

A: 确保 `pom.xml` 中包含 MySQL 驱动依赖：
```xml
<dependency>
    <groupId>mysql</groupId>
    <artifactId>mysql-connector-java</artifactId>
    <scope>runtime</scope>
</dependency>
```

### Q: 启动时报错 "Table doesn't exist"

A: 需要先执行数据库初始化脚本：
```bash
mysql -u root -p mq_picture < sql/create_table.sql
```

### Q: 端口 8101 被占用

A:
方法一：修改配置文件中的端口号
```yaml
server:
  port: 8102  # 改为其他端口
```

方法二：停止占用端口的进程
```bash
# Windows
netstat -ano | findstr 8101
taskkill /PID <进程ID> /F

# Linux/Mac
lsof -i :8101
kill -9 <进程ID>
```

### Q: 内存溢出 OutOfMemoryError

A: 增加 JVM 堆内存：
```bash
java -Xms512m -Xmx2048m -jar app.jar
```

## 功能使用

### Q: 如何上传图片？

A: 有两种方式：
1. 文件上传：通过 `/picture/upload` 接口上传本地文件
2. URL 导入：通过 `/picture/upload_by_url` 接口导入网络图片

### Q: 图片上传失败

A: 检查以下几点：
1. 文件大小是否超过限制（默认 10MB）
2. COS 配置是否正确
3. 网络连接是否正常
4. 查看后台日志获取详细错误信息

### Q: 如何创建私有空间？

A: 调用 `/space/add` 接口，设置相应参数：
```json
{
  "spaceName": "我的私有空间",
  "spaceLevel": 0
}
```

### Q: 如何搜索图片？

A: 使用 `/picture/search` 接口，支持多种搜索条件：
- name: 按图片名称搜索
- tags: 按标签搜索
- category: 按分类搜索
- userId: 按用户搜索

### Q: 邀请码如何使用？

A:
1. 用户注册时填写邀请码
2. 邀请者获得积分或其他奖励
3. 通过 `/invite/rank` 查看邀请排行榜

## 性能优化

### Q: 如何提高图片加载速度？

A:
1. 使用腾讯云 COS 的 CDN 加速
2. 使用缩略图接口加载小图
3. 开启 Redis 缓存
4. 配置浏览器缓存策略

### Q: 数据库查询慢怎么办？

A:
1. 检查是否有合适的索引
2. 优化 SQL 查询语句
3. 使用分页查询，避免一次加载大量数据
4. 开启 MyBatis Plus 的性能分析插件
5. 使用 Redis 缓存热点数据

### Q: 如何减少内存占用？

A:
1. 调整 JVM 参数
2. 优化图片处理逻辑，及时释放资源
3. 使用对象池技术
4. 定期分析内存使用情况

## 其他问题

### Q: 如何查看 API 文档？

A: 启动项目后访问 `http://localhost:8101/api/doc.html`

### Q: 如何开启调试日志？

A: 在 `application.yml` 中配置：
```yaml
logging:
  level:
    com.mq.picturebackend: DEBUG
```

### Q: 如何部署到生产环境？

A: 请参考 [DEPLOYMENT.md](DEPLOYMENT.md) 文档。

### Q: 项目支持哪些数据库？

A: 目前主要支持 MySQL 5.7+。如需支持其他数据库，需要：
1. 添加相应数据库驱动依赖
2. 修改数据源配置
3. 调整 SQL 语句（如果有数据库特定语法）

### Q: 如何升级到新版本？

A:
1. 查看 [CHANGELOG.md](CHANGELOG.md) 了解变更内容
2. 备份数据库和配置文件
3. 更新代码到新版本
4. 执行数据库升级脚本（如果有）
5. 更新配置文件
6. 重启服务

### Q: 如何贡献代码？

A: 请参考 [CONTRIBUTING.md](CONTRIBUTING.md) 文档。

### Q: 在哪里报告 Bug？

A: 在 [GitHub Issues](https://github.com/lmqvq/Dada-CloudGallery-Backend/issues) 页面提交 Bug 报告。

---

如果以上内容没有解决您的问题，请：
1. 查看项目 [Wiki](https://github.com/lmqvq/Dada-CloudGallery-Backend/wiki)
2. 在 [Issues](https://github.com/lmqvq/Dada-CloudGallery-Backend/issues) 中搜索相关问题
3. 提交新的 Issue
4. 联系维护者