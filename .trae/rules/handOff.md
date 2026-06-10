---
alwaysApply: false
description: 在执行一次拉取或者提交后进行查看
---

基于JAVA SpringBoot的智能办公系统开发实训方案，使用Spring boot，Mysql，RabbitMq，Elasticsearch、MinIO，Redis Template，Vue3、ElementPlus、UniApp、 ECharts 等技术栈。

# CRM 项目已实现功能

## 1. 用户管理模块（SysUser）

### 1.1 实体类
- **文件**: `com.ccsu.crm.entity.SysUser`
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

### 1.2 API 接口

| 方法 | 路径 | 说明 | 参数 |
|------|------|------|------|
| GET | `/sysUsers/get/{id}` | 根据ID查询用户 | Path: id |
| GET | `/sysUsers` | 查询所有用户 | 无 |
| GET | `/sysUsers/page` | 分页查询用户 | Query: current, size, username, phone |
| POST | `/sysUsers/insert` | 新增用户 | Body: SysUser JSON |
| PUT | `/sysUsers/update/{id}` | 更新用户 | Path: id, Body: SysUser JSON |
| DELETE | `/sysUsers/delete/{id}` | 删除用户 | Path: id |

### 1.3 分页查询详情
- **接口**: `GET /sysUsers/page`
- **参数**:
  - `current` - 当前页码（默认1）
  - `size` - 每页大小（默认10）
  - `username` - 用户名模糊查询（可选）
  - `phone` - 手机号模糊查询（可选）
- **实现**: 使用 MyBatis-Plus 的 `LambdaQueryWrapper` 构建查询条件

## 2. 基础配置

### 2.1 MyBatis-Plus 配置
- **文件**: `com.ccsu.crm.config.MybatisPlusConfig`
- **功能**: 配置分页插件（支持 MySQL）

### 2.2 自动填充配置
- **文件**: `com.ccsu.crm.config.MyMetaObjectHandler`
- **功能**: 
  - 插入时自动填充 `createTime` 和 `updateTime`
  - 更新时自动填充 `updateTime`

### 2.3 全局异常处理
- **文件**: `com.ccsu.crm.common.GlobalExceptionHandler`
- **功能**: 捕获所有异常并返回统一错误响应

### 2.4 统一响应格式
- **文件**: `com.ccsu.crm.common.Result`
- **格式**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {},
  "timestamp": "2026-06-09T10:00:00"
}
```

## 3. 技术栈
- Spring Boot
- MyBatis-Plus
- Swagger/OpenAPI 3.0
- Lombok
- MySQL

## 4. 前端模块（Vue3 + TypeScript + ElementPlus）

### 4.1 技术栈
- Vue 3 + TypeScript + Vite
- ElementPlus（UI组件库）
- Vue Router（路由管理）
- Pinia（状态管理）
- Axios（HTTP请求）

### 4.2 项目结构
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

### 4.3 已实现功能
- 用户管理页面（CRUD、搜索、分页）
- Vite开发代理配置（解决跨域）
- 前端gitignore合并到根目录

## 5. 项目结构
```
src/main/java/com/ccsu/crm/
├── common/           # 公共类
│   ├── GlobalExceptionHandler.java
│   └── Result.java
├── config/           # 配置类
│   ├── MybatisPlusConfig.java
│   └── MyMetaObjectHandler.java
├── controller/       # 控制器
│   └── UserController.java
├── entity/           # 实体类
│   └── SysUser.java
├── mapper/           # Mapper接口
│   └── SysUserMapper.java
├── service/          # 服务接口
│   ├── UserService.java
│   └── impl/
│       └── UserServiceImpl.java
└── CrmApplication.java
```
