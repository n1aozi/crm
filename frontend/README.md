# CRM前端项目

基于Vue3 + TypeScript + ElementPlus的CRM前端项目

## 技术栈

- Vue 3
- TypeScript
- Vite
- Element Plus
- Vue Router
- Pinia
- Axios

## 项目结构

```
frontend/
├── src/
│   ├── api/          # API接口封装
│   ├── assets/       # 静态资源
│   ├── components/   # 公共组件
│   ├── router/       # 路由配置
│   ├── stores/       # Pinia状态管理
│   ├── views/        # 页面组件
│   ├── App.vue       # 根组件
│   ├── main.ts       # 入口文件
│   └── env.d.ts      # 类型声明
├── public/           # 公共静态资源
├── index.html        # HTML模板
├── vite.config.ts    # Vite配置
├── tsconfig.json     # TypeScript配置
└── package.json      # 项目配置
```

## 开发环境

### 安装依赖
```bash
npm install
```

### 启动开发服务器
```bash
npm run dev
```

### 构建生产版本
```bash
npm run build
```

### 预览生产版本
```bash
npm run preview
```

## 与后端集成

### 开发环境
- 前端运行在 `http://localhost:3000`
- 后端运行在 `http://localhost:8080`
- 通过Vite代理解决跨域问题

### 生产环境
1. 构建前端项目：`npm run build`
2. 将 `dist` 目录内容复制到Spring Boot的 `src/main/resources/static` 目录
3. 启动Spring Boot应用

## 功能模块

### 用户管理
- 用户列表展示
- 用户搜索（按用户名、手机号）
- 用户新增
- 用户编辑
- 用户删除
- 分页功能

## 开发规范

### 代码规范
- 使用TypeScript进行类型检查
- 使用ESLint进行代码检查
- 遵循Vue3组合式API规范

### 组件规范
- 使用 `<script setup>` 语法
- 使用TypeScript定义组件props和emits
- 使用Element Plus组件库

### API规范
- 统一封装Axios请求
- 统一处理响应和错误
- 使用TypeScript定义接口类型

## 部署说明

### 开发环境部署
1. 启动后端服务：`./mvnw spring-boot:run`
2. 启动前端服务：`npm run dev`
3. 访问 `http://localhost:3000`

### 生产环境部署
1. 构建前端：`npm run build`
2. 复制 `dist` 到Spring Boot静态资源目录
3. 打包Spring Boot：`./mvnw package`
4. 运行jar文件：`java -jar target/CRM-0.0.1-SNAPSHOT.jar`

## 常见问题

### 1. 跨域问题
开发环境通过Vite代理解决，生产环境通过Nginx反向代理或Spring Boot配置解决。

### 2. 类型错误
确保TypeScript配置正确，检查 `tsconfig.json` 和 `tsconfig.app.json` 文件。

### 3. 依赖安装失败
尝试清除npm缓存：`npm cache clean --force`

## 相关文档

- [Vue 3文档](https://v3.vuejs.org/)
- [TypeScript文档](https://www.typescriptlang.org/)
- [Element Plus文档](https://element-plus.org/)
- [Vite文档](https://vitejs.dev/)
- [Pinia文档](https://pinia.vuejs.org/)
- [Vue Router文档](https://router.vuejs.org/)
