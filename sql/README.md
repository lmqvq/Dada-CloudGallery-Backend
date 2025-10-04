# SQL 目录

本目录包含项目的数据库脚本文件。

## 文件说明

- `create_table.sql`: 数据库建表语句
- `init_data.sql`: 初始化数据（可选）

## 使用方法

1. 创建数据库：
```sql
CREATE DATABASE mq_picture DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. 执行建表脚本：
```bash
mysql -u root -p mq_picture < sql/create_table.sql
```

3. （可选）导入初始数据：
```bash
mysql -u root -p mq_picture < sql/init_data.sql
```
