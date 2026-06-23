# 待办事项

## 高优先级

- [x] **权限验证打通** - PermissionAspect 移至 crm-common，支持从 Gateway 传递的 X-User-Permissions header 读取权限
- [x] **动态菜单实现** - 后端提供 `/auth/menus` 接口，前端顶部导航栏根据用户角色动态渲染菜单
- [ ] **登录页优化** - 添加验证码功能，防止暴力破解

## 中优先级

- [ ] **Token管理完善** - Redis存token、Filter过滤token、未登录/过期跳转登录页（部分已实现，需统一各服务）
- [ ] **API测试文档** - 补充Apifox接口文档：调用登录接口从响应体获取accessToken，后续请求携带Cookie即可

## 已完成

- [x] 可视化报表后端实现
- [x] JWT认证体系（crm-auth + gateway JwtAuthenticationFilter）
- [x] 用户角色权限数据库表结构（sys_menu, sys_role, sys_role_menu, sys_user_role）
- [x] 跨服务权限校验修复（PermissionAspect 支持 Gateway Header）
- [x] 动态菜单接口（`GET /auth/menus` 返回树形菜单）
- [x] 前端动态菜单渲染（顶部导航栏根据权限动态显示）
- [x] 按钮级权限控制（`v-permission` 指令）
