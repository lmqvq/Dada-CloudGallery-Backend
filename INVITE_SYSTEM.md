# 邀请排行榜系统使用文档

## 功能概述

基于 Redis ZSET 实现的用户邀请和排行榜功能，支持：

1. ✅ 用户注册时自动生成唯一6位邀请码
2. ✅ 注册时可填写邀请码建立邀请关系
3. ✅ 支持自定义邀请码
4. ✅ Redis ZSET 实现高效排行榜
5. ✅ Top 100 排行榜查询
6. ✅ 查看自己周围的排名
7. ✅ **分数规则：每邀请一人获得 100 分**

## 分数规则说明

### 当前规则
- **每邀请一人获得**: `100` 分
- **分数字段**: `inviteCount`（虽然命名为 Count，但实际存储的是分数）
- **排行规则**: 按分数降序排列

### 配置位置
分数规则在 `InviteConstant` 常量类中配置：

```java
public interface InviteConstant {
    /**
     * 邀请一人获得的分数
     */
    int INVITE_SCORE_PER_USER = 100;
}
```

### 修改分数规则
如需修改分数（如活动期间双倍积分），只需修改 `INVITE_SCORE_PER_USER` 常量即可。

### 示例
- 用户A邀请了 5 个人 → 获得 `5 × 100 = 500` 分
- 用户B邀请了 10 个人 → 获得 `10 × 100 = 1000` 分
- 排行榜：用户B（1000分）排名第一，用户A（500分）排名第二

## 数据库变更

### 执行 SQL 脚本

```bash
mysql -u root -p mq_picture < sql/invite_system.sql
```

### 字段说明

| 字段名 | 类型 | 说明 |
|--------|------|------|
| invite_code | VARCHAR(6) | 用户邀请码，唯一索引 |
| inviter_id | BIGINT | 邀请人用户ID |
| invite_count | INT | 邀请分数（每邀请一人 +100），默认0 |

## Redis 配置

### 1. 开启 Redis 配置

编辑 `application.yml`，取消注释 Redis 配置：

```yaml
spring:
  redis:
    database: 1
    host: localhost
    port: 6379
    timeout: 5000
    password: 123456  # 如果有密码
```

### 2. Redis 数据结构

```
Key: inviteRank
Type: ZSET
Member: 用户ID（字符串）
Score: 邀请分数（整数，每邀请一人 +100）
```

## API 接口说明

### 1. 用户注册（带邀请码）

**接口**: `POST /api/user/register`

**请求体**:
```json
{
  "userAccount": "testuser",
  "userPassword": "12345678",
  "checkPassword": "12345678",
  "inviteCode": "ABC123"  // 可选
}
```

**响应**:
```json
{
  "code": 0,
  "data": 1234567890,
  "message": "ok"
}
```

### 2. 获取 Top N 排行榜

**接口**: `GET /api/invite/rank/top?topN=100`

**参数**:
- `topN`: 前N名，默认100，最大100

**响应**:
```json
{
  "code": 0,
  "data": [
    {
      "userId": 1,
      "userName": "user_1",
      "userAvatar": "https://...",
      "inviteCode": "ABC123",
      "inviteCount": 500,
      "rank": 1
    }
  ],
  "message": "ok"
}
```

### 3. 获取用户周围排名

**接口**: `GET /api/invite/rank/around?range=5`

**参数**:
- `range`: 前后范围，默认5，最大50

**需要登录**

**响应**: 同上

### 4. 获取我的邀请信息

**接口**: `GET /api/invite/my/info`

**需要登录**

**响应**:
```json
{
  "code": 0,
  "data": {
    "myInviteCode": "ABC123",
    "myInviteCount": 1000,
    "myRank": 25,
    "inviterInfo": {
      "userId": 100,
      "userName": "inviter_user",
      "userAvatar": "https://..."
    }
  },
  "message": "ok"
}
```

### 5. 更新我的邀请码

**接口**: `POST /api/invite/my/code/update`

**需要登录**

**请求体**:
```json
{
  "newInviteCode": "MYCODE"
}
```

**说明**:
- 邀请码必须是6位
- 只能包含数字和大写字母
- 不能包含易混淆字符（0、O、I、1、l）

**响应**:
```json
{
  "code": 0,
  "data": true,
  "message": "ok"
}
```

### 6. 同步排行榜数据（管理员）

**接口**: `POST /api/invite/rank/sync`

**需要管理员权限**

**说明**: 从数据库同步所有用户邀请数据到 Redis

## 邀请码规则

### 字符集
- 使用字符: `23456789ABCDEFGHJKLMNPQRSTUVWXYZ`
- 排除字符: `0、O、I、1、l`（避免混淆）
- 长度: 6位

### 生成规则
1. 用户注册时自动生成
2. 基于用户ID生成，确保分布均匀
3. 自动检查唯一性，冲突时重新生成
4. 用户可自定义修改（需唯一）

## 使用示例

### 场景1: 用户注册并使用邀请码

```bash
# 1. 用户A注册
curl -X POST http://localhost:8101/api/user/register \
  -H "Content-Type: application/json" \
  -d '{
    "userAccount": "userA",
    "userPassword": "12345678",
    "checkPassword": "12345678"
  }'

# 用户A会自动获得邀请码，例如: ABC123

# 2. 用户B使用用户A的邀请码注册
curl -X POST http://localhost:8101/api/user/register \
  -H "Content-Type: application/json" \
  -d '{
    "userAccount": "userB",
    "userPassword": "12345678",
    "checkPassword": "12345678",
    "inviteCode": "ABC123"
  }'

# 此时用户A的 inviteCount 会 +100
# Redis 排行榜也会更新
```

### 场景2: 查看排行榜

```bash
# 查看 Top 10
curl http://localhost:8101/api/invite/rank/top?topN=10

# 查看我周围的排名（需要登录）
curl http://localhost:8101/api/invite/rank/around?range=5 \
  -H "Cookie: JSESSIONID=xxx"
```

### 场景3: 自定义邀请码

```bash
# 修改我的邀请码为 MYCODE（需要登录）
curl -X POST http://localhost:8101/api/invite/my/code/update \
  -H "Content-Type: application/json" \
  -H "Cookie: JSESSIONID=xxx" \
  -d '{"newInviteCode": "MYCODE"}'
```

## 性能优化

### Redis ZSET 优势
1. **O(log N)** 时间复杂度的排名查询
2. 支持范围查询（Top N、周围排名）
3. 自动排序，无需额外计算
4. 支持增量更新

### 缓存策略
- 邀请人数存储在数据库和 Redis 双写
- 排行榜实时从 Redis 读取
- 支持定时或手动同步数据

## 注意事项

1. **Redis 必须开启**: 排行榜功能依赖 Redis
2. **数据一致性**: 系统已配置定时任务，每小时自动同步数据
3. **邀请码唯一性**: 自定义邀请码时会检查是否已被使用
4. **权限控制**: 修改邀请码需要登录，手动同步数据需要管理员权限

## 定时任务

系统已配置自动同步任务，无需手动干预。

### 配置说明

**定时任务类**: `SyncInviteRankJob`

```java
@Component
public class SyncInviteRankJob {
    /**
     * 每小时执行一次，同步用户邀请分数到 Redis
     * Cron 表达式: 0 0 * * * ?
     */
    @Scheduled(cron = "0 0 * * * ?")
    public void syncInviteRank() {
        inviteRankService.syncAllUserInviteCount();
    }
}
```

**执行时间**: 每天 00:00, 01:00, 02:00, ..., 23:00（每小时整点）

**作用**: 自动将数据库中的用户邀请分数同步到 Redis，保证排行榜数据一致性

### 日志查看

查看定时任务执行日志：
```bash
# 查看应用日志
tail -f logs/application.log | grep "邀请排行榜同步"

# 输出示例
2025-10-04 00:00:00 INFO  - 开始执行邀请排行榜同步定时任务
2025-10-04 00:00:00 INFO  - 开始同步用户邀请分数到 Redis
2025-10-04 00:00:01 INFO  - 同步完成，共同步 150 条用户邀请分数数据
2025-10-04 00:00:01 INFO  - 邀请排行榜同步定时任务执行成功
```

### 手动触发同步

如果需要立即同步数据（如修改了分数规则），可以调用管理员接口：

```bash
curl -X POST http://localhost:8101/api/invite/rank/sync \
  -H "Cookie: JSESSIONID=xxx"
```

**注意**: 此接口需要管理员权限

## 监控与维护

### 查看 Redis 数据

```bash
# 连接 Redis
redis-cli

# 查看排行榜总数
ZCARD inviteRank

# 查看 Top 10
ZREVRANGE inviteRank 0 9 WITHSCORES

# 查看某个用户的排名和分数
ZREVRANK inviteRank 1234567890
ZSCORE inviteRank 1234567890
```

### 数据库查询

```sql
-- 查看邀请分数最多的用户
SELECT id, user_name, invite_code, invite_count
FROM user
WHERE invite_count > 0
ORDER BY invite_count DESC
LIMIT 10;

-- 查看某个用户的邀请关系和分数
SELECT
    u.id, u.user_name, u.invite_code, u.invite_count,
    inviter.user_name AS inviter_name
FROM user u
LEFT JOIN user inviter ON u.inviter_id = inviter.id
WHERE u.id = 1234567890;
```

## 扩展建议

1. **邀请奖励**: 邀请成功后给予奖励（积分、会员等）
2. **邀请详情**: 查看我邀请的所有用户列表
3. **邀请统计**: 按时间维度统计邀请数据
4. **邀请活动**: 定期举办邀请活动，设置排行榜奖励
5. **防作弊**: 添加邀请验证机制，防止恶意刷邀请
