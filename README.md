# 设计部工作量考核系统

## 📋 项目简介

设计部工作量考核系统（MLS Check System）是一个面向企业设计部门的工作量记录与考核管理平台。系统采用**前后端完全分离架构**，通过 RESTful API 实现高度解耦，支持员工日常工作任务记录、图片上传、工作量统计与审核等功能。

### ✨ 核心功能

#### 1. 用户认证与权限管理
- **登录认证**：基于账号密码的登录机制（密码明文存储）
- **角色管理**：支持三种角色（admin/manager/employee）
- **会话管理**：基于 Token 的用户会话保持
- **路由守卫**：前端路由级别的权限控制

#### 2. 工作记录管理
- **任务记录**：支持带图片的任务记录（包含难度、客户、花型类型、工艺类型等信息）
- **其他工作**：支持非任务类工作内容的文字记录
- **日期筛选**：按日期查询和展示工作记录
- **CRUD 操作**：完整的增删改查功能
- **图片管理**：图片上传、预览、删除功能

#### 3. 系统参数配置
- **动态下拉框**：所有下拉选项从数据库动态获取
- **参数类型**：
  - 难度系数（difficulty）：3.0/2.0/1.0
  - 花型类型（pattern_type）：可配置的花型分类
  - 理单人员（order_type）：理单人员列表
  - 工艺类型（process_type）：活性/数码等工艺
- **集中管理**：统一的系统参数表管理所有配置项

#### 4. 图片特征提取（可选功能）
- **Docker 集成**：调用 Docker 容器化的图像算法服务
- **多特征提取**：支持 5 种特征向量（Color、GLCM、LBP、VGG、VIT）
- **特征存储**：特征向量以 BLOB 格式存储在数据库
- **异步处理**：特征提取异步执行，不阻塞主流程
- **开关控制**：可通过配置文件启用/禁用该功能

#### 5. 工作量审核（预留功能）
- **审核状态**：记录审核状态（未审核/已审核）
- **审核人员**：记录审核人和审核时间
- **审核流程**：支持主管对员工工作记录的审核

## 技术栈

### 后端技术

| 技术 | 版本 | 说明 |
|------|------|------|
| Java | JDK 8 | 运行环境 |
| Spring Boot | 2.7.18 | 核心框架 |
| MyBatis-Plus | 3.5.4 | ORM 框架 |
| MySQL | 8.0+ | 数据库 |
| HikariCP | - | 数据库连接池 |
| Lombok | - | 代码简化工具 |
| Hutool | 5.8.22 | Java 工具库 |

### 前端技术

| 技术 | 版本 | 说明 |
|------|------|------|
| Vue | 3.4.x | 前端框架 |
| Vue Router | 4.3.x | 路由管理 |
| Pinia | 2.1.x | 状态管理 |
| Element Plus | 2.5.x | UI 组件库 |
| Axios | 1.6.x | HTTP 客户端 |
| Vite | 4.5.x | 构建工具 |
| Sass | 1.69.x | CSS 预处理器 |

### 部署技术

| 技术 | 说明 |
|------|------|
| Docker | 容器化部署 |
| Docker Compose | 多容器编排 |
| Nginx | 前端静态资源服务 |

## 环境要求

### 开发环境

- **JDK**: 1.8（必须）
- **Maven**: 3.6+
- **Node.js**: 18.x+
- **npm**: 9.x+
- **MySQL**: 8.0+

### 生产环境

- **Docker**: 20.10+
- **Docker Compose**: 2.0+

## 📁 项目结构

```
mls_check_/
├── mls-check-backend/                      # 后端项目（Spring Boot）
│   ├── src/main/java/com/mls/check/
│   │   ├── MlsCheckApplication.java        # 启动类
│   │   ├── common/                         # 公共模块
│   │   │   ├── Result.java                 # 统一响应封装类
│   │   │   ├── ResultCode.java             # 响应状态码枚举
│   │   │   ├── BusinessException.java      # 业务异常类
│   │   │   └── GlobalExceptionHandler.java # 全局异常处理器
│   │   ├── config/                         # 配置类
│   │   │   ├── CorsConfig.java             # 跨域配置
│   │   │   ├── MyBatisPlusConfig.java      # MyBatis Plus 配置
│   │   │   ├── WebMvcConfig.java           # Web MVC 配置（静态资源映射）
│   │   │   ├── FileUploadProperties.java   # 文件上传配置属性
│   │   │   └── RestTemplateConfig.java     # HTTP 客户端配置
│   │   ├── controller/                     # 控制器层（API 接口）
│   │   │   ├── AuthController.java         # 认证接口（登录/登出）
│   │   │   ├── WorkRecordController.java   # 工作记录接口
│   │   │   ├── SystemParamController.java  # 系统参数接口
│   │   │   └── FileController.java         # 文件上传/访问接口
│   │   ├── dto/                            # 数据传输对象
│   │   │   ├── LoginDTO.java               # 登录请求 DTO
│   │   │   ├── LoginVO.java                # 登录响应 VO
│   │   │   ├── WorkRecordDTO.java          # 工作记录请求 DTO
│   │   │   ├── WorkRecordVO.java           # 工作记录响应 VO
│   │   │   └── SystemParamVO.java          # 系统参数 VO
│   │   ├── entity/                         # 实体类（数据库映射）
│   │   │   ├── Employee.java               # 员工信息实体
│   │   │   ├── WorkRecord.java             # 工作记录实体
│   │   │   ├── SystemParam.java            # 系统参数实体
│   │   │   └── DataVector.java             # 特征向量实体（可选）
│   │   ├── mapper/                         # MyBatis Mapper 接口
│   │   │   ├── EmployeeMapper.java         # 员工数据访问接口
│   │   │   ├── WorkRecordMapper.java       # 工作记录数据访问接口
│   │   │   ├── SystemParamMapper.java      # 系统参数数据访问接口
│   │   │   └── DataVectorMapper.java       # 特征向量数据访问接口
│   │   └── service/                        # 业务逻辑层
│   │       ├── AuthService.java            # 认证服务接口
│   │       ├── EmployeeService.java        # 员工服务接口
│   │       ├── WorkRecordService.java      # 工作记录服务接口
│   │       ├── SystemParamService.java     # 系统参数服务接口
│   │       ├── FileService.java            # 文件服务接口
│   │       ├── FeatureExtractionService.java # 特征提取服务接口（可选）
│   │       └── impl/                       # 服务实现类
│   │           ├── AuthServiceImpl.java
│   │           ├── EmployeeServiceImpl.java
│   │           ├── WorkRecordServiceImpl.java
│   │           ├── SystemParamServiceImpl.java
│   │           ├── FileServiceImpl.java
│   │           └── FeatureExtractionServiceImpl.java
│   ├── src/main/resources/
│   │   ├── application.yml                 # 应用配置文件（核心配置）
│   │   └── mapper/                         # MyBatis XML 映射文件
│   │       ├── EmployeeMapper.xml
│   │       ├── WorkRecordMapper.xml
│   │       ├── SystemParamMapper.xml
│   │       └── DataVectorMapper.xml
│   ├── Dockerfile                          # 后端 Docker 构建文件
│   └── pom.xml                             # Maven 依赖配置
│
├── mls-check-frontend/                     # 前端项目（Vue 3）
│   ├── src/
│   │   ├── api/                            # API 请求封装
│   │   │   ├── request.js                  # Axios 封装（拦截器、统一处理）
│   │   │   ├── auth.js                     # 认证 API
│   │   │   ├── workRecord.js               # 工作记录 API
│   │   │   └── systemParam.js              # 系统参数 API
│   │   ├── assets/                         # 静态资源
│   │   │   └── styles/                     # 样式文件
│   │   ├── components/                     # 公共组件
│   │   │   ├── layout/                     # 布局组件
│   │   │   │   └── AppLayout.vue           # 主布局（侧边栏+内容区）
│   │   │   └── work-report/                # 工作汇报相关组件
│   │   │       ├── TaskCard.vue            # 任务卡片组件
│   │   │       ├── OtherWorkCard.vue       # 其他工作卡片组件
│   │   │       ├── AddTaskDialog.vue       # 新增任务弹窗
│   │   │       └── TaskDetailDialog.vue    # 任务详情弹窗
│   │   ├── router/                         # 路由配置
│   │   │   └── index.js                    # 路由定义（含路由守卫）
│   │   ├── stores/                         # Pinia 状态管理
│   │   │   ├── user.js                     # 用户状态管理
│   │   │   └── workRecord.js               # 工作记录状态管理
│   │   ├── views/                          # 页面视图
│   │   │   ├── login/                      # 登录页
│   │   │   │   └── LoginView.vue
│   │   │   └── work-report/                # 工作汇报页
│   │   │       └── WorkReportView.vue
│   │   ├── App.vue                         # 根组件
│   │   └── main.js                         # 入口文件
│   ├── Dockerfile                          # 前端 Docker 构建文件（多阶段构建）
│   ├── nginx.conf                          # Nginx 配置（反向代理）
│   ├── vite.config.js                      # Vite 配置（端口、代理）
│   ├── package.json                        # npm 依赖配置
│   └── index.html                          # HTML 入口
│
├── docker-compose.yml                      # Docker Compose 编排文件
├── init.sql                                # 数据库初始化脚本
├── README.md                               # 项目说明文档（本文件）
├── Task.md                                 # 开发任务文档
├── 考核系统需求分析.md                     # 需求分析文档
├── 考核系统数据据库设计.md                 # 数据库设计文档
├── 特征提取要求.md                         # 特征提取技术文档（可选功能）
└── 花型提取界面要求.md                     # 花型提取功能文档（扩展功能）
```

## ⚙️ 安装与配置

### 1. 数据库配置

#### 1.1 创建数据库

首先创建 MySQL 数据库并执行初始化脚本：

```bash
# 登录 MySQL
mysql -u root -p

# 执行初始化脚本
source /path/to/init.sql
```

或者使用 MySQL 客户端工具（如 Navicat、DBeaver）直接导入 `init.sql` 文件。

#### 1.2 数据库表结构

系统包含以下核心数据表：

| 表名 | 说明 | 主要字段 |
|------|------|---------|
| `employees` | 员工信息表 | employee_id, name, login_account, password, role |
| `work_records` | 工作记录表 | record_id, employee_id, work_date, image_path, difficulty, customer |
| `system_params` | 系统参数表 | param_id, param_type, param_value, param_label |
| `data_vector` | 特征向量表（可选） | id, filename, color, glcm, lbp, vgg, vit |

#### 1.3 数据库连接配置

**远程数据库**（默认配置）：
```yaml
spring:
  datasource:
    url: jdbc:mysql://47.110.46.27:3306/mls_check_test?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true
    username: mls01
    password: 12345@Mls
```

**本地数据库**（需修改）：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/mls_check_test?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
    username: your-username
    password: your-password
```

### 2. 后端配置

修改 `mls-check-backend/src/main/resources/application.yml`：

#### 2.1 核心配置项

```yaml
# ============================================
# 服务器配置
# ============================================
server:
  port: 8082                                  # 后端服务端口
  servlet:
    context-path: /                           # 上下文路径

# ============================================
# 数据源配置
# ============================================
spring:
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://47.110.46.27:3306/mls_check_test?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true
    username: mls01
    password: 12345@Mls
    hikari:
      minimum-idle: 5
      maximum-pool-size: 20
      connection-timeout: 30000

  # 文件上传配置
  servlet:
    multipart:
      enabled: true
      max-file-size: 10MB                     # 单个文件最大大小
      max-request-size: 50MB                  # 请求最大大小

# ============================================
# MyBatis Plus 配置
# ============================================
mybatis-plus:
  mapper-locations: classpath:mapper/*.xml
  type-aliases-package: com.mls.check.entity
  configuration:
    map-underscore-to-camel-case: true        # 下划线转驼峰
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl  # SQL 日志

# ============================================
# 自定义应用配置
# ============================================
app:
  # 图片上传配置
  upload:
    base-path: G:/A_Projects/MLS_check/mls_check_pic  # 图片存储根目录（需修改）
    allowed-types: jpg,jpeg,png,gif,bmp       # 允许的图片格式
    max-size: 10                              # 最大文件大小（MB）

  # 跨域配置
  cors:
    allowed-origins: "*"                      # 允许的来源（* 表示所有）
    allowed-methods: GET,POST,PUT,DELETE,OPTIONS
    allowed-headers: "*"
    allow-credentials: false                  # 是否允许携带凭证

  # 特征提取配置（可选功能）
  feature:
    enabled: false                            # 是否启用特征提取功能
    async: true                               # 是否异步执行
    docker-url: http://192.168.1.78:5000      # Docker 服务地址
```

#### 2.2 重要配置说明

| 配置项 | 说明 | 默认值 | 是否必须修改 |
|--------|------|--------|-------------|
| `server.port` | 后端服务端口 | 8082 | 否 |
| `spring.datasource.url` | 数据库连接地址 | 远程数据库 | 根据实际情况 |
| `app.upload.base-path` | 图片存储目录 | G:/A_Projects/... | **是** |
| `app.feature.enabled` | 是否启用特征提取 | false | 否 |
| `app.cors.allowed-origins` | 跨域来源 | * | 生产环境建议修改 |

### 3. 前端配置

#### 3.1 开发环境配置

修改 `mls-check-frontend/vite.config.js`：

```javascript
export default defineConfig({
  plugins: [vue()],

  // 路径别名
  resolve: {
    alias: {
      '@': path.resolve(__dirname, 'src')
    }
  },

  // 开发服务器配置
  server: {
    port: 3001,                               // 前端开发服务器端口
    host: '0.0.0.0',                          // 监听所有网络接口
    open: true,                               // 自动打开浏览器
    // API 代理配置
    proxy: {
      '/api': {
        target: 'http://localhost:8082',      // 后端服务地址
        changeOrigin: true                    // 改变请求头中的 origin
      }
    }
  },

  // 构建配置
  build: {
    outDir: 'dist',                           // 构建输出目录
    assetsDir: 'assets'                       // 静态资源目录
  }
})
```

#### 3.2 生产环境配置

生产环境使用 Nginx 反向代理，配置文件 `mls-check-frontend/nginx.conf`：

```nginx
server {
    listen 80;
    server_name localhost;

    # 前端静态资源
    location / {
        root /usr/share/nginx/html;
        index index.html;
        try_files $uri $uri/ /index.html;
    }

    # API 反向代理
    location /api/ {
        proxy_pass http://backend:8082/;      # 指向后端服务
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    }
}
```

## 运行指南

### 开发环境运行

#### 启动后端服务

```bash
cd mls-check-backend

# 安装依赖并编译
mvn clean install

# 启动服务
mvn spring-boot:run
```

后端服务默认运行在 `http://localhost:8082`

#### 启动前端服务

```bash
cd mls-check-frontend

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

前端服务默认运行在 `http://localhost:3001`

### Docker 部署

使用 Docker Compose 一键部署：

```bash
# 构建并启动所有服务
docker-compose up -d --build

# 查看服务状态
docker-compose ps

# 查看日志
docker-compose logs -f

# 停止服务
docker-compose down
```

部署完成后：
- 前端访问地址：`http://localhost`
- 后端 API 地址：`http://localhost:8082`

## 📡 API 文档

### 统一响应格式

所有 API 接口返回统一的 JSON 格式：

```json
{
  "code": 200,                    // 状态码：200-成功，其他-失败
  "message": "操作成功",           // 响应消息
  "data": { ... },                // 响应数据（可为 null）
  "timestamp": 1732608000000      // 时间戳
}
```

### 状态码说明

| 状态码 | 说明 | 场景 |
|--------|------|------|
| 200 | 成功 | 操作成功 |
| 400 | 请求错误 | 参数校验失败、业务逻辑错误 |
| 401 | 未授权 | 未登录或 Token 过期 |
| 403 | 禁止访问 | 权限不足 |
| 404 | 资源不存在 | 请求的资源不存在 |
| 500 | 服务器错误 | 系统内部错误 |

### 1. 认证接口

#### 1.1 用户登录

**接口地址**：`POST /api/auth/login`

**请求参数**：
```json
{
  "loginAccount": "zhangsan",     // 登录账号（必填）
  "password": "123456"            // 密码（必填）
}
```

**响应示例**：
```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "employeeId": 3,
    "name": "张三",
    "loginAccount": "zhangsan",
    "role": "employee",
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
  }
}
```

#### 1.2 退出登录

**接口地址**：`POST /api/auth/logout`

**请求参数**：无

**响应示例**：
```json
{
  "code": 200,
  "message": "退出成功",
  "data": null
}
```

#### 1.3 获取当前用户信息

**接口地址**：`GET /api/auth/current-user`

**请求头**：
```
Authorization: Bearer {token}
```

**响应示例**：
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "employeeId": 3,
    "name": "张三",
    "role": "employee"
  }
}
```

### 2. 工作记录接口

#### 2.1 获取工作记录列表（按日期）

**接口地址**：`GET /api/work-records/list`

**请求参数**：
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| employeeId | Integer | 是 | 员工ID |
| workDate | String | 是 | 工作日期（yyyy-MM-dd） |

**响应示例**：
```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    {
      "recordId": 1,
      "employeeId": 3,
      "employeeName": "张三",
      "workDate": "2025-11-26",
      "isOtherWork": 0,
      "imageName": "20251126_143022_a1b2c3d4.jpg",
      "imagePath": "20251126/20251126_143022_a1b2c3d4.jpg",
      "imageUrl": "/api/files/image/20251126/20251126_143022_a1b2c3d4.jpg",
      "difficulty": 3.0,
      "customer": "客户A",
      "orderType": "理单员1",
      "patternType": "花型A",
      "processType": "活性",
      "remark": "备注信息",
      "isApproved": 0,
      "createdAt": "2025-11-26T14:30:22"
    }
  ]
}
```

#### 2.2 获取记录详情

**接口地址**：`GET /api/work-records/{id}`

**路径参数**：
| 参数 | 类型 | 说明 |
|------|------|------|
| id | Integer | 记录ID |

**响应示例**：同上单条记录格式

#### 2.3 新增工作记录

**接口地址**：`POST /api/work-records`

**请求参数**：
```json
{
  "employeeId": 3,
  "workDate": "2025-11-26",
  "isOtherWork": 0,                           // 0-任务，1-其他工作
  "imagePath": "20251126/20251126_143022_a1b2c3d4.jpg",  // 任务必填
  "difficulty": 3.0,                          // 任务必填
  "customer": "客户A",                        // 可选
  "orderType": "理单员1",                     // 可选
  "patternType": "花型A",                     // 可选
  "processType": "活性",                      // 可选
  "remark": "备注信息",                       // 可选
  "otherWorkContent": null                    // 其他工作必填
}
```

**响应示例**：
```json
{
  "code": 200,
  "message": "新增成功",
  "data": {
    "recordId": 1
  }
}
```

#### 2.4 修改工作记录

**接口地址**：`PUT /api/work-records/{id}`

**路径参数**：
| 参数 | 类型 | 说明 |
|------|------|------|
| id | Integer | 记录ID |

**请求参数**：同新增接口

**响应示例**：
```json
{
  "code": 200,
  "message": "修改成功",
  "data": null
}
```

#### 2.5 删除工作记录

**接口地址**：`DELETE /api/work-records/{id}`

**路径参数**：
| 参数 | 类型 | 说明 |
|------|------|------|
| id | Integer | 记录ID |

**响应示例**：
```json
{
  "code": 200,
  "message": "删除成功",
  "data": null
}
```

### 3. 系统参数接口

#### 3.1 根据类型获取参数列表

**接口地址**：`GET /api/system-params/list`

**请求参数**：
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| paramType | String | 是 | 参数类型（difficulty/pattern_type/order_type/process_type） |

**响应示例**：
```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    {
      "paramId": 1,
      "paramType": "difficulty",
      "paramValue": "3.0",
      "paramLabel": "高难度",
      "sortOrder": 1
    },
    {
      "paramId": 2,
      "paramType": "difficulty",
      "paramValue": "2.0",
      "paramLabel": "中难度",
      "sortOrder": 2
    }
  ]
}
```

#### 3.2 获取所有参数（分组）

**接口地址**：`GET /api/system-params/all`

**请求参数**：无

**响应示例**：
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "difficulty": [
      {"paramValue": "3.0", "paramLabel": "高难度"},
      {"paramValue": "2.0", "paramLabel": "中难度"}
    ],
    "pattern_type": [
      {"paramValue": "花型A", "paramLabel": "花型A"}
    ],
    "order_type": [
      {"paramValue": "理单员1", "paramLabel": "理单员1"}
    ],
    "process_type": [
      {"paramValue": "活性", "paramLabel": "活性"},
      {"paramValue": "数码", "paramLabel": "数码"}
    ]
  }
}
```

### 4. 文件接口

#### 4.1 上传图片

**接口地址**：`POST /api/files/upload`

**请求类型**：`multipart/form-data`

**请求参数**：
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| file | File | 是 | 图片文件 |

**响应示例**：
```json
{
  "code": 200,
  "message": "上传成功",
  "data": {
    "imagePath": "20251126/20251126_143022_a1b2c3d4.jpg",
    "imageName": "原始文件名.jpg",
    "imageUrl": "/api/files/image/20251126/20251126_143022_a1b2c3d4.jpg"
  }
}
```

#### 4.2 访问图片

**接口地址**：`GET /api/files/image/{path}`

**路径参数**：
| 参数 | 类型 | 说明 |
|------|------|------|
| path | String | 图片相对路径（支持多级目录） |

**示例**：
```
GET /api/files/image/20251126/20251126_143022_a1b2c3d4.jpg
```

**响应**：直接返回图片二进制流

#### 4.3 删除图片

**接口地址**：`DELETE /api/files/delete`

**请求参数**：
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| imagePath | String | 是 | 图片相对路径 |

**响应示例**：
```json
{
  "code": 200,
  "message": "删除成功",
  "data": null
}
```

## 🏗️ 架构设计与开发规范

### 系统架构

本项目采用**前后端完全分离**的架构设计，通过 RESTful API 实现高度解耦：

```
┌─────────────────────────────────────────────────────────────┐
│                        用户浏览器                            │
└─────────────────────────────────────────────────────────────┘
                              │
                              │ HTTP/HTTPS
                              ▼
┌─────────────────────────────────────────────────────────────┐
│                    前端服务（Vue 3 + Vite）                  │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐      │
│  │  路由管理     │  │  状态管理     │  │  组件库       │      │
│  │ Vue Router   │  │   Pinia      │  │ Element Plus │      │
│  └──────────────┘  └──────────────┘  └──────────────┘      │
│                                                              │
│  ┌──────────────────────────────────────────────────────┐  │
│  │              API 请求层（Axios）                      │  │
│  └──────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────┘
                              │
                              │ RESTful API
                              ▼
┌─────────────────────────────────────────────────────────────┐
│              后端服务（Spring Boot + MyBatis Plus）          │
│                                                              │
│  ┌──────────────────────────────────────────────────────┐  │
│  │              Controller 层（API 接口）                │  │
│  │  AuthController | WorkRecordController | ...         │  │
│  └──────────────────────────────────────────────────────┘  │
│                              │                              │
│                              ▼                              │
│  ┌──────────────────────────────────────────────────────┐  │
│  │              Service 层（业务逻辑）                   │  │
│  │  AuthService | WorkRecordService | FileService       │  │
│  └──────────────────────────────────────────────────────┘  │
│                              │                              │
│                              ▼                              │
│  ┌──────────────────────────────────────────────────────┐  │
│  │              Mapper 层（数据访问）                    │  │
│  │  EmployeeMapper | WorkRecordMapper | ...             │  │
│  └──────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────┘
                              │
                              │ JDBC
                              ▼
┌─────────────────────────────────────────────────────────────┐
│                    MySQL 8.0 数据库                          │
│  employees | work_records | system_params | data_vector     │
└─────────────────────────────────────────────────────────────┘
```

### 后端分层架构

#### 1. Controller 层（控制层）
- **职责**：接收 HTTP 请求，参数校验，调用 Service 层，返回响应
- **规范**：
  - 使用 `@RestController` 注解
  - 统一使用 `Result<T>` 封装响应
  - 使用 `@Valid` 进行参数校验
  - 路径命名：`/api/{resource}`（如 `/api/work-records`）

**示例**：
```java
@RestController
@RequestMapping("/api/work-records")
public class WorkRecordController {

    @Autowired
    private WorkRecordService workRecordService;

    @PostMapping
    public Result<Integer> create(@Valid @RequestBody WorkRecordDTO dto) {
        Integer recordId = workRecordService.create(dto);
        return Result.success("新增成功", recordId);
    }
}
```

#### 2. Service 层（业务层）
- **职责**：业务逻辑处理，事务管理，调用 Mapper 层
- **规范**：
  - 接口与实现分离（`Service` 接口 + `ServiceImpl` 实现类）
  - 使用 `@Service` 注解
  - 使用 `@Transactional` 管理事务
  - 抛出 `BusinessException` 处理业务异常

**示例**：
```java
@Service
@Transactional
public class WorkRecordServiceImpl implements WorkRecordService {

    @Autowired
    private WorkRecordMapper workRecordMapper;

    @Override
    public Integer create(WorkRecordDTO dto) {
        // 业务逻辑处理
        WorkRecord record = new WorkRecord();
        BeanUtils.copyProperties(dto, record);
        workRecordMapper.insert(record);
        return record.getRecordId();
    }
}
```

#### 3. Mapper 层（数据访问层）
- **职责**：数据库操作，SQL 映射
- **规范**：
  - 使用 MyBatis Plus 的 `BaseMapper<T>`
  - 复杂查询使用 XML 映射文件
  - 使用 `@Mapper` 注解

**示例**：
```java
@Mapper
public interface WorkRecordMapper extends BaseMapper<WorkRecord> {

    /**
     * 根据员工ID和日期查询工作记录
     */
    List<WorkRecord> findByEmployeeIdAndDate(
        @Param("employeeId") Integer employeeId,
        @Param("workDate") LocalDate workDate
    );
}
```

### 前端架构设计

#### 1. 组件化开发
- **页面组件**：放在 `views` 目录，对应路由页面
- **业务组件**：放在 `components` 目录，可复用的业务组件
- **基础组件**：使用 Element Plus 组件库

**目录结构**：
```
src/
├── views/                    # 页面组件
│   ├── login/
│   │   └── LoginView.vue
│   └── work-report/
│       └── WorkReportView.vue
└── components/               # 业务组件
    ├── layout/
    │   └── AppLayout.vue
    └── work-report/
        ├── TaskCard.vue
        ├── AddTaskDialog.vue
        └── TaskDetailDialog.vue
```

#### 2. API 封装
- **统一封装**：所有 API 请求统一封装在 `api` 目录
- **拦截器**：统一处理请求头、响应、错误

**示例**：
```javascript
// api/request.js - Axios 封装
import axios from 'axios'
import { ElMessage } from 'element-plus'

const request = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '',
  timeout: 30000
})

// 请求拦截器
request.interceptors.request.use(config => {
  const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
  if (userInfo.token) {
    config.headers['Authorization'] = `Bearer ${userInfo.token}`
  }
  return config
})

// 响应拦截器
request.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code === 200) {
      return res
    }
    ElMessage.error(res.message || '操作失败')
    return Promise.reject(new Error(res.message))
  },
  error => {
    ElMessage.error('网络错误')
    return Promise.reject(error)
  }
)

export default request
```

```javascript
// api/workRecord.js - 工作记录 API
import request from './request'

export const workRecordApi = {
  // 获取工作记录列表
  getList(employeeId, workDate) {
    return request.get('/api/work-records/list', {
      params: { employeeId, workDate }
    })
  },

  // 新增工作记录
  create(data) {
    return request.post('/api/work-records', data)
  }
}
```

#### 3. 状态管理（Pinia）
- **用户状态**：`stores/user.js` - 用户信息、登录状态
- **业务状态**：`stores/workRecord.js` - 工作记录、系统参数

**示例**：
```javascript
// stores/user.js
import { defineStore } from 'pinia'

export const useUserStore = defineStore('user', {
  state: () => ({
    employeeId: null,
    name: '',
    role: '',
    token: ''
  }),

  actions: {
    setUserInfo(userInfo) {
      this.employeeId = userInfo.employeeId
      this.name = userInfo.name
      this.role = userInfo.role
      this.token = userInfo.token
      localStorage.setItem('userInfo', JSON.stringify(userInfo))
    },

    clearUserInfo() {
      this.$reset()
      localStorage.removeItem('userInfo')
    }
  }
})
```

### 开发规范

#### 1. 命名规范

| 类型 | 规范 | 示例 |
|------|------|------|
| Java 类名 | 大驼峰（PascalCase） | `WorkRecordController` |
| Java 方法名 | 小驼峰（camelCase） | `getByEmployeeId` |
| Java 常量 | 全大写下划线分隔 | `MAX_FILE_SIZE` |
| 数据库表名 | 小写下划线分隔 | `work_records` |
| 数据库字段名 | 小写下划线分隔 | `employee_id` |
| Vue 组件 | 大驼峰（PascalCase） | `WorkReportView.vue` |
| Vue 方法名 | 小驼峰（camelCase） | `handleSubmit` |
| API 路径 | 小写中划线分隔 | `/api/work-records` |

#### 2. 代码规范

**后端规范**：
1. **统一响应封装**：所有 API 响应使用 `Result<T>` 统一封装
2. **全局异常处理**：通过 `GlobalExceptionHandler` 统一处理异常
3. **参数校验**：使用 `@Valid` 注解进行参数校验
4. **配置外部化**：关键配置统一放在 `application.yml` 中
5. **日志规范**：使用 `@Slf4j` 注解，合理使用日志级别
6. **事务管理**：涉及数据修改的方法使用 `@Transactional`

**前端规范**：
1. **组件化开发**：业务组件统一放在 `components` 目录
2. **API 封装**：所有接口调用统一封装在 `api` 目录
3. **状态管理**：使用 Pinia 进行全局状态管理
4. **路由守卫**：统一处理登录验证和权限控制
5. **错误处理**：统一使用 Element Plus 的 `ElMessage` 提示
6. **代码复用**：提取公共逻辑为 composables 或 utils

#### 3. 注释规范

**Java 注释**：
```java
/**
 * 工作记录服务实现类
 * 提供工作记录的增删改查功能
 *
 * @author MLS
 * @since 2025-11-26
 */
@Service
public class WorkRecordServiceImpl implements WorkRecordService {

    /**
     * 根据员工ID和日期查询工作记录
     *
     * @param employeeId 员工ID
     * @param workDate 工作日期
     * @return 工作记录列表
     */
    @Override
    public List<WorkRecordVO> getByEmployeeIdAndDate(Integer employeeId, LocalDate workDate) {
        // 实现逻辑
    }
}
```

**Vue 注释**：
```vue
<script setup>
/**
 * 工作汇报主页面
 * 支持按日期查询任务列表，支持新增、查看详情
 */
import { ref, onMounted } from 'vue'

/**
 * 加载指定日期的工作记录
 */
async function loadRecords() {
  // 实现逻辑
}
</script>
```

## 默认账号

系统初始化后提供以下测试账号：

| 账号 | 密码 | 角色 | 说明 |
|------|------|------|------|
| admin | 123456 | 管理员 | 系统管理员账号 |
| manager | 123456 | 主管 | 部门主管账号 |
| zhangsan | 123456 | 员工 | 测试员工账号 |
| lisi | 123456 | 员工 | 测试员工账号 |
| wangwu | 123456 | 员工 | 测试员工账号 |

> ⚠️ **安全提示**：生产环境部署前请务必修改默认密码！

## ❓ 常见问题与解决方案

### 1. 后端启动失败

#### 问题：数据库连接错误

**错误信息**：
```
Communications link failure
The last packet sent successfully to the server was 0 milliseconds ago
```

**解决方案**：
1. 检查 MySQL 服务是否已启动
2. 检查数据库连接配置是否正确：
   ```yaml
   spring:
     datasource:
       url: jdbc:mysql://localhost:3306/mls_check_test?...
       username: your-username
       password: your-password
   ```
3. 检查数据库是否已创建：
   ```sql
   CREATE DATABASE IF NOT EXISTS mls_check_test;
   ```
4. 检查防火墙是否阻止了数据库端口（3306）

#### 问题：端口被占用

**错误信息**：
```
Port 8082 was already in use
```

**解决方案**：
1. 查找占用端口的进程：
   ```bash
   # Windows
   netstat -ano | findstr :8082

   # Linux/Mac
   lsof -i :8082
   ```
2. 终止占用端口的进程或修改配置文件中的端口号

#### 问题：Maven 依赖下载失败

**解决方案**：
1. 检查网络连接
2. 使用阿里云 Maven 镜像（已在 `pom.xml` 中配置）
3. 清除本地 Maven 缓存：
   ```bash
   mvn clean
   rm -rf ~/.m2/repository
   mvn install
   ```

### 2. 前端启动失败

#### 问题：依赖安装错误

**错误信息**：
```
npm ERR! code ERESOLVE
npm ERR! ERESOLVE unable to resolve dependency tree
```

**解决方案**：
```bash
# 方案1：清除缓存后重新安装
rm -rf node_modules package-lock.json
npm cache clean --force
npm install

# 方案2：使用 --legacy-peer-deps
npm install --legacy-peer-deps

# 方案3：使用 cnpm（国内推荐）
npm install -g cnpm --registry=https://registry.npmmirror.com
cnpm install
```

#### 问题：Vite 启动失败

**错误信息**：
```
Error: Cannot find module '@vitejs/plugin-vue'
```

**解决方案**：
```bash
npm install @vitejs/plugin-vue --save-dev
```

### 3. 图片上传失败

#### 问题：图片存储路径不存在

**错误信息**：
```
java.nio.file.NoSuchFileException: G:\A_Projects\MLS_check\mls_check_pic
```

**解决方案**：
1. 创建图片存储目录：
   ```bash
   # Windows
   mkdir G:\A_Projects\MLS_check\mls_check_pic

   # Linux/Mac
   mkdir -p /your/upload/path
   ```
2. 确保目录有写入权限：
   ```bash
   # Linux/Mac
   chmod 755 /your/upload/path
   ```
3. 修改配置文件中的路径：
   ```yaml
   app:
     upload:
       base-path: G:/A_Projects/MLS_check/mls_check_pic  # 使用正斜杠
   ```

#### 问题：文件大小超限

**错误信息**：
```
Maximum upload size exceeded
```

**解决方案**：
修改配置文件中的文件大小限制：
```yaml
spring:
  servlet:
    multipart:
      max-file-size: 10MB      # 单个文件最大大小
      max-request-size: 50MB   # 请求最大大小
```

### 4. 跨域问题

#### 问题：前端请求后端接口报跨域错误

**错误信息**：
```
Access to XMLHttpRequest at 'http://localhost:8082/api/...' from origin 'http://localhost:3001' has been blocked by CORS policy
```

**解决方案**：
1. 检查后端 CORS 配置（已在 `CorsConfig.java` 中配置）：
   ```java
   @Configuration
   public class CorsConfig implements WebMvcConfigurer {
       @Override
       public void addCorsMappings(CorsRegistry registry) {
           registry.addMapping("/**")
                   .allowedOrigins("*")
                   .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                   .allowedHeaders("*");
       }
   }
   ```
2. 检查前端代理配置（`vite.config.js`）：
   ```javascript
   server: {
     proxy: {
       '/api': {
         target: 'http://localhost:8082',
         changeOrigin: true
       }
     }
   }
   ```

### 5. Docker 部署问题

#### 问题：Docker 镜像构建失败

**解决方案**：
1. 确保 Docker 服务已启动
2. 检查 Dockerfile 语法
3. 清理 Docker 缓存：
   ```bash
   docker system prune -a
   ```

#### 问题：容器启动失败

**解决方案**：
1. 查看容器日志：
   ```bash
   docker-compose logs -f backend
   docker-compose logs -f frontend
   ```
2. 检查端口是否被占用
3. 检查数据库连接配置

### 6. 图片显示问题

#### 问题：图片无法显示

**可能原因**：
1. 图片路径错误
2. 静态资源映射配置错误
3. 图片文件不存在

**解决方案**：
1. 检查图片 URL 是否正确：
   ```
   http://localhost:8082/api/files/image/20251126/xxx.jpg
   ```
2. 检查后端静态资源映射配置（`WebMvcConfig.java`）：
   ```java
   @Override
   public void addResourceHandlers(ResourceHandlerRegistry registry) {
       registry.addResourceHandler("/api/files/image/**")
               .addResourceLocations("file:" + uploadBasePath + "/");
   }
   ```
3. 检查图片文件是否存在于存储目录

### 7. 特征提取功能问题（可选功能）

#### 问题：Docker 服务连接失败

**错误信息**：
```
Connection refused: connect
```

**解决方案**：
1. 检查 Docker 服务是否启动
2. 检查 Docker 服务地址配置：
   ```yaml
   app:
     feature:
       docker-url: http://192.168.1.78:5000
   ```
3. 测试 Docker 服务连通性：
   ```bash
   curl http://192.168.1.78:5000/health
   ```
4. 如不需要该功能，可禁用：
   ```yaml
   app:
     feature:
       enabled: false
   ```

### 8. 性能问题

#### 问题：系统响应慢

**优化建议**：
1. **数据库优化**：
   - 添加索引：
     ```sql
     CREATE INDEX idx_work_date ON work_records(work_date);
     CREATE INDEX idx_employee_id ON work_records(employee_id);
     ```
   - 定期清理历史数据

2. **图片优化**：
   - 压缩图片大小
   - 使用 CDN 加速

3. **缓存优化**：
   - 启用 Redis 缓存（可选）
   - 前端使用 LocalStorage 缓存系统参数

4. **JVM 优化**：
   ```bash
   java -Xms512m -Xmx1024m -jar app.jar
   ```

## 🔧 扩展功能

### 1. 图片特征提取（可选）

系统支持可选的图片特征提取功能，用于图像相似度搜索和智能分析。

#### 功能说明
- **多特征提取**：支持 5 种特征向量（Color、GLCM、LBP、VGG、VIT）
- **Docker 集成**：调用 Docker 容器化的图像算法服务
- **异步处理**：特征提取异步执行，不阻塞主流程
- **数据库存储**：特征向量以 BLOB 格式存储在 `data_vector` 表

#### 启用方式

1. 修改配置文件 `application.yml`：
   ```yaml
   app:
     feature:
       enabled: true                          # 启用特征提取
       async: true                            # 异步执行
       docker-url: http://192.168.1.78:5000   # Docker 服务地址
   ```

2. 确保 Docker 服务已启动并可访问

3. 创建 `data_vector` 表（如果不存在）：
   ```sql
   CREATE TABLE `data_vector` (
     `id` INT NOT NULL AUTO_INCREMENT,
     `filename` VARCHAR(255) NOT NULL UNIQUE,
     `color` LONGBLOB,
     `glcm` LONGBLOB,
     `lbp` LONGBLOB,
     `vgg` LONGBLOB,
     `vit` LONGBLOB,
     `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
     PRIMARY KEY (`id`),
     UNIQUE KEY `uk_filename` (`filename`)
   ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
   ```

#### 技术文档
详细的技术实现文档请参考：[特征提取要求.md](./特征提取要求.md)

### 2. 花型提取（扩展功能）

系统预留了花型提取功能的扩展接口，用于从服装或面料图片中提取花型图案。

#### 功能说明
- **参考图上传**：用户上传参考图片
- **智能提取**：调用 AI 算法提取花型图案
- **无缝拼接**：生成可无缝拼接的花型图案

#### 开发文档
详细的开发要求请参考：[花型提取界面要求.md](./花型提取界面要求.md)

## 📊 数据库设计

### 核心表结构

#### 1. employees（员工信息表）

| 字段名 | 类型 | 说明 | 约束 |
|--------|------|------|------|
| employee_id | INT | 员工编号 | 主键，自增 |
| name | VARCHAR(50) | 姓名 | NOT NULL |
| login_account | VARCHAR(50) | 登录账号 | NOT NULL, UNIQUE |
| password | VARCHAR(50) | 密码（明文） | NOT NULL |
| role | VARCHAR(20) | 角色 | NOT NULL, DEFAULT 'employee' |
| remark | TEXT | 备注 | NULL |
| is_active | TINYINT | 是否启用 | NOT NULL, DEFAULT 1 |
| created_at | DATETIME | 创建时间 | NOT NULL, DEFAULT CURRENT_TIMESTAMP |
| updated_at | DATETIME | 更新时间 | NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP |

**索引**：
- PRIMARY KEY (`employee_id`)
- UNIQUE KEY `uk_login_account` (`login_account`)

#### 2. work_records（工作记录表）

| 字段名 | 类型 | 说明 | 约束 |
|--------|------|------|------|
| record_id | INT | 记录编号 | 主键，自增 |
| employee_id | INT | 员工编号 | NOT NULL, 外键 |
| work_date | DATE | 工作日期 | NOT NULL |
| is_other_work | TINYINT | 是否为其他工作 | NOT NULL, DEFAULT 0 |
| other_work_content | TEXT | 其他工作内容 | NULL |
| image_name | VARCHAR(255) | 图片原始文件名 | NULL |
| image_path | VARCHAR(255) | 图片存储路径 | NULL |
| difficulty | DECIMAL(2,1) | 难度系数 | NULL |
| customer | VARCHAR(100) | 客户名称 | NULL |
| order_type | VARCHAR(50) | 理单人员 | NULL |
| pattern_type | VARCHAR(50) | 花型类型 | NULL |
| process_type | VARCHAR(20) | 工艺类型 | NULL |
| remark | TEXT | 备注 | NULL |
| is_approved | TINYINT | 是否已审核 | NOT NULL, DEFAULT 0 |
| approved_by | INT | 审核人员工编号 | NULL, 外键 |
| approved_at | DATETIME | 审核时间 | NULL |
| created_at | DATETIME | 创建时间 | NOT NULL, DEFAULT CURRENT_TIMESTAMP |
| updated_at | DATETIME | 更新时间 | NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP |

**索引**：
- PRIMARY KEY (`record_id`)
- KEY `idx_employee_id` (`employee_id`)
- KEY `idx_work_date` (`work_date`)
- KEY `idx_is_approved` (`is_approved`)

**外键**：
- FOREIGN KEY (`employee_id`) REFERENCES `employees` (`employee_id`)
- FOREIGN KEY (`approved_by`) REFERENCES `employees` (`employee_id`)

#### 3. system_params（系统参数表）

| 字段名 | 类型 | 说明 | 约束 |
|--------|------|------|------|
| param_id | INT | 参数编号 | 主键，自增 |
| param_type | VARCHAR(50) | 参数类型 | NOT NULL |
| param_value | VARCHAR(100) | 参数值 | NOT NULL |
| param_label | VARCHAR(100) | 参数显示名称 | NOT NULL |
| sort_order | INT | 排序顺序 | NOT NULL, DEFAULT 0 |
| is_active | TINYINT | 是否启用 | NOT NULL, DEFAULT 1 |
| created_at | DATETIME | 创建时间 | NOT NULL, DEFAULT CURRENT_TIMESTAMP |
| updated_at | DATETIME | 更新时间 | NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP |

**索引**：
- PRIMARY KEY (`param_id`)
- KEY `idx_param_type` (`param_type`)

**参数类型说明**：
- `difficulty`：难度系数（3.0/2.0/1.0）
- `pattern_type`：花型类型
- `order_type`：理单人员
- `process_type`：工艺类型（活性/数码）

#### 4. data_vector（特征向量表，可选）

| 字段名 | 类型 | 说明 | 约束 |
|--------|------|------|------|
| id | INT | 主键ID | 主键，自增 |
| filename | VARCHAR(255) | 图片文件名 | NOT NULL, UNIQUE |
| color | LONGBLOB | Color特征向量 | NULL |
| glcm | LONGBLOB | GLCM特征向量 | NULL |
| lbp | LONGBLOB | LBP特征向量 | NULL |
| vgg | LONGBLOB | VGG特征向量 | NULL |
| vit | LONGBLOB | VIT特征向量 | NULL |
| create_time | DATETIME | 创建时间 | DEFAULT CURRENT_TIMESTAMP |

**索引**：
- PRIMARY KEY (`id`)
- UNIQUE KEY `uk_filename` (`filename`)
- KEY `idx_create_time` (`create_time`)

### 数据库关系图

```
┌─────────────────┐
│   employees     │
│  (员工信息表)    │
├─────────────────┤
│ employee_id (PK)│◄─────┐
│ name            │      │
│ login_account   │      │
│ password        │      │
│ role            │      │
└─────────────────┘      │
                         │ FK
                         │
┌─────────────────┐      │
│  work_records   │      │
│  (工作记录表)    │      │
├─────────────────┤      │
│ record_id (PK)  │      │
│ employee_id (FK)├──────┘
│ work_date       │
│ image_path      │
│ difficulty      │
│ ...             │
└─────────────────┘

┌─────────────────┐
│ system_params   │
│  (系统参数表)    │
├─────────────────┤
│ param_id (PK)   │
│ param_type      │
│ param_value     │
│ param_label     │
└─────────────────┘

┌─────────────────┐
│  data_vector    │
│ (特征向量表)     │
├─────────────────┤
│ id (PK)         │
│ filename (UK)   │
│ color (BLOB)    │
│ glcm (BLOB)     │
│ lbp (BLOB)      │
│ vgg (BLOB)      │
│ vit (BLOB)      │
└─────────────────┘
```

## 📈 业务流程

### 1. 用户登录流程

```
用户输入账号密码
    ↓
前端调用 /api/auth/login
    ↓
后端验证账号密码
    ↓
生成 Token 并返回用户信息
    ↓
前端保存用户信息到 LocalStorage
    ↓
跳转到工作汇报页面
```

### 2. 工作记录创建流程

```
用户点击"新增任务"
    ↓
打开新增任务弹窗
    ↓
用户上传图片
    ↓
前端调用 /api/files/upload
    ↓
后端保存图片到本地目录
    ↓
返回图片路径
    ↓
用户填写任务信息
    ↓
前端调用 /api/work-records
    ↓
后端保存工作记录到数据库
    ↓
（可选）异步调用特征提取服务
    ↓
刷新工作记录列表
```

### 3. 图片访问流程

```
前端请求图片
    ↓
GET /api/files/image/{path}
    ↓
后端读取本地图片文件
    ↓
返回图片二进制流
    ↓
前端显示图片
```

## 🚀 性能优化建议

### 1. 数据库优化
- **索引优化**：为常用查询字段添加索引
- **分页查询**：大数据量查询使用分页
- **定期清理**：定期清理历史数据

### 2. 图片优化
- **图片压缩**：上传时自动压缩图片
- **CDN 加速**：使用 CDN 加速图片访问
- **懒加载**：前端使用图片懒加载

### 3. 缓存优化
- **Redis 缓存**：缓存系统参数、用户信息
- **前端缓存**：使用 LocalStorage 缓存配置数据
- **HTTP 缓存**：设置合理的缓存策略

### 4. 代码优化
- **异步处理**：耗时操作使用异步处理
- **批量操作**：批量插入/更新数据
- **连接池**：合理配置数据库连接池

## 📝 版本信息

- **当前版本**：v1.0.0
- **发布日期**：2025-11-26
- **开发团队**：MLS 设计部
- **技术栈**：
  - 后端：Spring Boot 2.7.18 + MyBatis Plus 3.5.4 + MySQL 8.0
  - 前端：Vue 3.4.x + Element Plus 2.5.x + Vite 4.5.x
  - 部署：Docker + Docker Compose + Nginx
- **兼容性**：
  - JDK 8（必须）
  - Node.js 18+
  - MySQL 8.0+
  - Docker 20.10+

## 📄 许可证

本项目为内部使用系统，版权归属于相关企业。未经授权，不得用于商业用途。

## 🤝 贡献指南

### 开发流程
1. Fork 本仓库
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 提交 Pull Request

### 代码审查
- 所有代码必须经过 Code Review
- 遵循项目的代码规范和命名规范
- 添加必要的注释和文档
- 确保所有测试通过

## 📞 联系方式

如有问题或建议，请联系：
- **项目负责人**：MLS 设计部
- **技术支持**：请提交 Issue 或联系开发团队

## 📚 相关文档

- [需求分析文档](./考核系统需求分析.md)
- [数据库设计文档](./考核系统数据据库设计.md)
- [开发任务文档](./Task.md)
- [特征提取技术文档](./特征提取要求.md)
- [花型提取功能文档](./花型提取界面要求.md)

---

**最后更新时间**：2025-11-26
**文档版本**：v1.0.0

