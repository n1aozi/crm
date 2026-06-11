---
alwaysApply: false
description: 在执行一次拉取或者提交后进行查看
---

基于JAVA SpringBoot的智能办公系统开发实训方案，使用Spring boot，Mysql，RabbitMq，Elasticsearch、MinIO，Redis Template，Vue3、ElementPlus、UniApp、 ECharts 等技术栈。

# CRM 项目已实现功能

## 1. Spring Cloud 微服务架构（已迁移完成）

### 1.1 模块划分

| 模块 | 端口 | 职责 |
|------|------|------|
| crm-common | - | 公共模块（Result、异常处理、MQ配置） |
| crm-auth | 8081 | 认证授权服务（JWT登录/注册） |
| crm-system | 8083 | 用户管理服务（CRUD） |
| crm-gateway | 8080 | API网关（路由、JWT过滤） |

### 1.2 启动顺序
Nacos Server (Docker) → crm-auth / crm-system（可并行）→ crm-gateway

### 1.3 一键启停脚本
- `./start.sh` - 编译并按顺序启动所有服务
- `./stop.sh` - 停止所有服务

### 1.4 Nacos 配置中心（crm-dev 命名空间）

| 配置文件 | 内容 |
|----------|------|
| common-db.yml | 数据库连接（MySQL crm库） |
| common-rabbitmq.yml | RabbitMQ 连接配置 |
| crm-auth.yml | auth 模块专属配置（MyBatis-Plus、JWT、SpringDoc） |
| crm-system.yml | system 模块专属配置 |
| crm-gateway.yml | Gateway 路由配置 |

## 2. crm-common 公共模块

### 2.1 统一响应格式
- **文件**: `com.ccsu.crm.common.result.Result`
- **格式**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {},
  "timestamp": "2026-06-09T10:00:00"
}
```

### 2.2 全局异常处理
- **文件**: `com.ccsu.crm.common.exception.GlobalExceptionHandler`
- **功能**: 捕获所有异常并返回统一错误响应

### 2.3 业务异常
- **文件**: `com.ccsu.crm.common.exception.BusinessException`

### 2.4 RabbitMQ 配置
- **文件**: `com.ccsu.crm.common.mq.RabbitMQConfig`
- **常量**: `com.ccsu.crm.common.mq.MqConstants`
- **消息体**: `com.ccsu.crm.common.mq.MessageDto`

## 3. crm-auth 认证授权服务

### 3.1 功能
- 用户登录（JWT 生成 token）
- 用户注册
- 密码加密（BCrypt）
- JWT 工具类（可配置 secret 和 expiration）

### 3.2 API 接口

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/v1/auth/login` | 用户登录 |
| POST | `/api/v1/auth/register` | 用户注册 |

### 3.3 项目结构
```
crm-auth/src/main/java/com/ccsu/crm/auth/
├── AuthApplication.java
├── config/
│   ├── MybatisPlusConfig.java    # 分页插件配置
│   └── MyMetaObjectHandler.java  # 自动填充 createTime/updateTime
├── controller/
│   ├── AuthController.java       # 登录/注册接口
│   └── SystemController.java     # 系统接口
├── dto/
│   ├── LoginRequest.java
│   ├── LoginResponse.java
│   └── RegisterRequest.java
├── entity/
│   └── SysUser.java
├── mapper/
│   └── SysUserMapper.java
├── service/
│   ├── AuthService.java
│   └── impl/AuthServiceImpl.java
└── util/
    └── JwtUtil.java
```

## 4. crm-system 用户管理服务

### 4.1 功能
- 用户 CRUD（增删改查、分页查询）
- MyBatis-Plus 自动填充、逻辑删除

### 4.2 API 接口

| 方法 | 路径 | 说明 | 参数 |
|------|------|------|------|
| GET | `/api/v1/system/sysUsers/get/{id}` | 根据ID查询用户 | Path: id |
| GET | `/api/v1/system/sysUsers` | 查询所有用户 | 无 |
| GET | `/api/v1/system/sysUsers/page` | 分页查询用户 | Query: current, size, username, phone |
| POST | `/api/v1/system/sysUsers/insert` | 新增用户 | Body: SysUser JSON |
| PUT | `/api/v1/system/sysUsers/update/{id}` | 更新用户 | Path: id, Body: SysUser JSON |
| DELETE | `/api/v1/system/sysUsers/delete/{id}` | 删除用户 | Path: id |

### 4.3 项目结构
```
crm-system/src/main/java/com/ccsu/crm/system/
├── SystemApplication.java
├── controller/
│   └── UserController.java
├── entity/
│   └── SysUser.java
├── mapper/
│   └── SysUserMapper.java
├── service/
│   ├── UserService.java
│   └── impl/UserServiceImpl.java
```

## 5. crm-gateway API 网关

### 5.1 功能
- 路由转发（基于 Nacos 服务发现）
- JWT 认证过滤器
- 跨域配置（CORS）

### 5.2 路由规则

| 路径 | 目标服务 |
|------|----------|
| `/api/v1/auth/**` | crm-auth |
| `/api/v1/system/**` | crm-system |
| `/api/v1/customer/**` | crm-business（待实现） |
| `/api/v1/opportunity/**` | crm-business（待实现） |
| `/api/v1/order/**` | crm-business（待实现） |
| `/api/v1/ai/**` | crm-ai（待实现） |
| `/api/v1/analytics/**` | crm-analytics（待实现） |
| `/api/v1/file/**` | crm-business（待实现） |

### 5.3 项目结构
```
crm-gateway/src/main/java/com/ccsu/crm/gateway/
├── GatewayApplication.java
├── config/
│   └── GlobalExceptionHandler.java
└── filter/
    └── JwtAuthenticationFilter.java
```

## 6. SysUser 实体类
- **表名**: `sys_user`
- **字段**:
  - `id` - 用户ID（自增主键）
  - `username` - 用户名
  - `password` - 密码
  - `realName` - 真实姓名
  - `phone` - 手机号
  - `email` - 邮箱
  - `avatar` - 头像URL
  - `status` - 状态（0禁用，1启用）
  - `createTime` - 创建时间（自动填充）
  - `updateTime` - 更新时间（自动填充）
  - `deleted` - 逻辑删除标识（0未删除，1已删除）

## 7. 前端模块（Vue3 + TypeScript + ElementPlus）

### 7.1 技术栈
- Vue 3 + TypeScript + Vite
- ElementPlus（UI组件库）
- Vue Router（路由管理）
- Pinia（状态管理）
- Axios（HTTP请求）

### 7.2 项目结构
```
frontend/
├── src/
│   ├── api/              # API接口定义
│   │   └── user.ts       # 用户管理API
│   ├── assets/           # 静态资源
│   ├── components/       # 公共组件
│   ├── router/           # 路由配置
│   │   └── index.ts
│   ├── stores/           # Pinia状态管理
│   │   └── user.ts
│   ├── views/            # 页面视图
│   │   └── UserManage.vue  # 用户管理页面
│   ├── App.vue
│   └── main.ts
├── vite.config.ts        # Vite配置（含代理跨域）
└── package.json
```

### 7.3 已实现功能
- 用户管理页面（CRUD、搜索、分页）
- Vite开发代理配置（解决跨域）

## 8. 环境依赖
- Java 17
- Spring Boot 3.2.5 + Spring Cloud 2023.0.1 + Spring Cloud Alibaba 2023.0.1.0
- MySQL 3306（数据库名 crm，用户名 root，密码 123456）
- Nacos 2.4.0（Docker，需映射 8848/9848/9849 三个端口）
- RabbitMQ（localhost:5672）
