# 数据库初始化说明

## 文件说明

- `init.sql`: 数据库初始化脚本，包含建表语句和初始化数据

## 使用方法

### 方法一：命令行执行

```bash
# 1. 登录MySQL
mysql -u root -p

# 2. 执行初始化脚本
source /path/to/database/init.sql

# 或者直接执行
mysql -u root -p < database/init.sql
```

### 方法二：使用数据库管理工具

1. 打开 Navicat / DBeaver / MySQL Workbench 等工具
2. 连接到MySQL服务器
3. 打开 `init.sql` 文件
4. 执行脚本

## 数据库结构

### 表清单

| 表名 | 说明 | 记录数 |
|------|------|--------|
| employees | 员工信息表 | 5条测试数据 |
| tasks | 任务表 | 空表 |
| other_works | 其他工作表 | 空表 |
| system_params | 系统参数表 | 20条初始数据 |
| operation_logs | 操作日志表 | 空表 |

### 默认账号

| 角色 | 账号 | 密码 | 说明 |
|------|------|------|------|
| 系统管理员 | admin | 123456 | 拥有所有权限 |
| 部门主管 | manager | 123456 | 审核和统计权限 |
| 普通员工 | zhangsan | 123456 | 提交工作汇报 |
| 普通员工 | lisi | 123456 | 提交工作汇报 |
| 普通员工 | wangwu | 123456 | 提交工作汇报 |

**⚠️ 重要提示：**
- 密码采用明文存储，首次登录后请立即修改默认密码！
- 请确保数据库访问权限严格控制，避免密码泄露

## 系统参数说明

### 难度系数 (difficulty)
- 3.0 - 困难
- 2.0 - 中等
- 1.0 - 简单

### 工艺类型 (process_type)
- 活性
- 数码

### 理单人员 (order_type)
- 张理单
- 李理单
- 王理单
- 赵理单
- 刘理单

### 花型类型 (pattern_type)
- 几何图案
- 花卉图案
- 抽象图案
- 动物图案
- 风景图案
- 卡通图案
- 民族图案
- 条纹图案
- 格子图案
- 其他

**注意：** 可以根据实际业务需求在系统管理界面中添加、修改或删除这些参数。

## 数据库配置建议

### 开发环境配置

```properties
# application-dev.yml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/workload_system?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: your_password
    driver-class-name: com.mysql.cj.jdbc.Driver
```

### 生产环境配置

```properties
# application-prod.yml
spring:
  datasource:
    url: jdbc:mysql://your_host:3306/workload_system?useUnicode=true&characterEncoding=utf8&useSSL=true&serverTimezone=Asia/Shanghai
    username: workload_user
    password: strong_password
    driver-class-name: com.mysql.cj.jdbc.Driver
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5
      connection-timeout: 30000
      idle-timeout: 600000
      max-lifetime: 1800000
```

## 常见问题

### Q1: 执行脚本时报错 "Unknown database"
**A:** 脚本会自动创建数据库，请确保MySQL用户有创建数据库的权限。

### Q2: 密码安全问题
**A:** 本系统密码采用明文存储，请注意：
- 严格控制数据库访问权限
- 使用防火墙限制数据库访问IP
- 定期提醒用户修改密码
- 数据库备份文件需加密存储

### Q3: 中文显示乱码
**A:** 确保数据库字符集为 utf8mb4，执行以下命令检查：
```sql
SHOW VARIABLES LIKE 'character%';
```

### Q4: 外键约束错误
**A:** 确保MySQL版本为 8.0+，并且InnoDB引擎已启用。

### Q5: 如何重置数据库
**A:** 删除数据库后重新执行初始化脚本：
```sql
DROP DATABASE IF EXISTS workload_system;
source /path/to/database/init.sql;
```

## 维护建议

### 定期备份

```bash
# 每日备份脚本
#!/bin/bash
DATE=$(date +%Y%m%d_%H%M%S)
mysqldump -u root -p workload_system > backup_${DATE}.sql
gzip backup_${DATE}.sql
```

### 性能优化

```sql
-- 定期分析表
ANALYZE TABLE tasks;
ANALYZE TABLE other_works;

-- 定期优化表
OPTIMIZE TABLE tasks;
OPTIMIZE TABLE other_works;
```

### 数据归档

建议每年归档一次历史数据，保持主表数据量在合理范围内。

## 联系方式

如有问题，请联系系统管理员。

