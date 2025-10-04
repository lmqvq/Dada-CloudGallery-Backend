# 贡献指南

感谢您对 LMQICU 项目的关注！我们欢迎任何形式的贡献。

## 贡献方式

### 报告问题

如果您发现了 Bug 或有新的功能建议：

1. 在 [Issues](https://github.com/lmqvq/Dada-CloudGallery-Backend/issues) 页面搜索是否已有相关问题
2. 如果没有，创建新的 Issue，并提供以下信息：
   - 清晰的标题
   - 详细的问题描述
   - 复现步骤（针对 Bug）
   - 期望的行为
   - 实际的行为
   - 环境信息（操作系统、Java 版本等）
   - 相关截图或日志

### 提交代码

#### 开发流程

1. **Fork 项目**
   - 点击项目页面右上角的 "Fork" 按钮

2. **克隆到本地**
   ```bash
   git clone https://github.com/lmqvq/Dada-CloudGallery-Backend.git
   cd Dada-CloudGallery-Backend
   ```

3. **创建特性分支**
   ```bash
   git checkout -b feature/your-feature-name
   # 或
   git checkout -b fix/your-bug-fix
   ```

4. **进行开发**
   - 遵循项目的代码规范
   - 编写必要的单元测试
   - 确保所有测试通过
   - 更新相关文档

5. **提交更改**
   ```bash
   git add .
   git commit -m "feat: add new feature" # 遵循 Conventional Commits 规范
   ```

6. **推送到远程仓库**
   ```bash
   git push origin feature/your-feature-name
   ```

7. **创建 Pull Request**
   - 在 GitHub 上打开 Pull Request
   - 填写详细的 PR 描述
   - 关联相关的 Issue（如有）
   - 等待 Code Review

#### Commit 消息规范

我们使用 [Conventional Commits](https://www.conventionalcommits.org/) 规范：

```
<type>(<scope>): <subject>

<body>

<footer>
```

**Type 类型：**
- `feat`: 新功能
- `fix`: Bug 修复
- `docs`: 文档更新
- `style`: 代码格式调整（不影响代码逻辑）
- `refactor`: 代码重构
- `perf`: 性能优化
- `test`: 测试相关
- `chore`: 构建过程或辅助工具的变动

**示例：**
```
feat(picture): add batch upload feature

Implement batch picture upload with progress tracking
and error handling for failed uploads.

Closes #123
```

## 代码规范

### Java 代码规范

1. **命名规范**
   - 类名：大驼峰命名（PascalCase）
   - 方法名：小驼峰命名（camelCase）
   - 常量：全大写下划线分隔（UPPER_SNAKE_CASE）
   - 变量：小驼峰命名（camelCase）

2. **注释规范**
   - 类和接口必须有 JavaDoc 注释
   - 公共方法必须有 JavaDoc 注释
   - 复杂逻辑必须有行内注释说明

3. **代码格式**
   - 使用 4 个空格缩进
   - 每行代码不超过 120 个字符
   - 合理使用空行分隔代码块

### 数据库规范

1. 表名使用小写字母和下划线
2. 必须有主键和索引
3. 必须有 `createTime` 和 `updateTime` 字段
4. 必须有 `isDelete` 逻辑删除字段

## 测试要求

1. 新功能必须包含单元测试
2. Bug 修复必须包含回归测试
3. 测试覆盖率不低于 70%
4. 所有测试必须通过才能提交 PR

```bash
# 运行测试
mvn test

# 查看测试覆盖率
mvn clean test jacoco:report
```

## Code Review 标准

您的 Pull Request 需要满足以下条件才能被合并：

- ✅ 代码符合项目规范
- ✅ 所有测试通过
- ✅ 没有明显的性能问题
- ✅ 文档已更新
- ✅ 至少一位维护者审核通过
- ✅ 解决了所有 Review 意见

## 开发环境搭建

### 必需软件

- JDK 1.8 或更高版本
- Maven 3.6+
- MySQL 5.7+
- Redis（可选）
- IDE（推荐 IntelliJ IDEA）

### 配置步骤

1. 安装必需软件
2. 导入项目到 IDE
3. 配置数据库和 Redis
4. 复制 `application.yml.example` 为 `application.yml`
5. 修改配置文件中的数据库连接信息
6. 运行 `sql/create_table.sql` 初始化数据库
7. 启动项目

## 获取帮助

如果您在贡献过程中遇到问题：

- 查看项目文档
- 在 Issue 中提问
- 联系维护者：lmqicu@qq.com

## 行为准则

参与本项目的所有人员都应遵守以下准则：

- 尊重他人，友好交流
- 接受建设性批评
- 关注项目的整体利益
- 展现同理心和包容性

## 许可协议

通过提交代码，您同意您的贡献将以 Apache 2.0 协议发布。

---

再次感谢您的贡献！🎉
