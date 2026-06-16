# JWT认证授权系统设计文档

## 1. 项目概述

本项目为CRM系统的认证授权模块，采用JWT（JSON Web Token）实现用户身份验证和权限控制。

## 2. 实施计划

### 第一阶段：JWT和拦截器（权限的"地基"）
**目标：** 建立可工作的认证授权框架

**任务清单：**
1. 添加JWT依赖（jjwt库）
2. 创建JWT工具类（JwtUtils）
   - 生成token
   - 解析token
   - 验证token有效性
   - 获取用户信息
3. 创建用户认证接口（/api/auth/login）
   - 接收用户名/密码
   - 验证用户凭证
   - 返回JWT token
4. 创建认证拦截器（AuthInterceptor）
   - 验证token有效性
   - 解析用户信息
   - 设置请求属性
5. 配置拦截器（WebMvcConfig）
   - 白名单路径配置
   - 拦截路径配置
6. 创建权限注解（@RequiresPermission）
   - 定义权限码
   - 支持方法级别权限控制
7. 创建权限切面（PermissionAspect）
   - 拦截带注解的方法
   - 验证用户权限
8. 异常处理
   - 认证失败异常（401）
   - 权限不足异常（403）

**产出：** 可工作的认证授权框架，支持用户登录和权限验证

### 第二阶段：动态菜单和权限表设计（权限的"地图"）
**目标：** 建立完整的权限数据模型

**任务清单：**
1. 数据库表设计
   - 菜单表（menu）：id, name, path, icon, parent_id, sort_order, permission_code
   - 角色表（role）：id, name, description
   - 角色菜单关联表（role_menu）：role_id, menu_id
   - 用户角色关联表（user_role）：user_id, role_id
2. 实现菜单CRUD接口
   - 获取菜单树
   - 新增/修改/删除菜单
3. 实现角色CRUD接口
   - 获取角色列表
   - 新增/修改/删除角色
4. 实现权限分配接口
   - 为角色分配菜单权限
   - 为用户分配角色
5. 修改JWT工具类
   - token中包含用户角色和权限信息
6. 修改拦截器
   - 根据权限码验证请求

**产出：** 完整的权限数据模型和API

### 第三阶段：前端页面和动态渲染（权限的"展示"）
**目标：** 实现前端权限控制界面

**任务清单：**
1. 开发顾客前端页面基础框架
2. 实现动态菜单渲染
   - 根据用户角色获取菜单
   - 动态生成导航菜单
3. 实现路由守卫
   - 根据权限控制页面访问
   - 未授权页面重定向
4. 实现按钮级别权限控制
   - 根据权限码显示/隐藏按钮
   - 权限指令封装
5. 用户管理界面
   - 用户列表
   - 角色分配
   - 权限查看

**产出：** 完整的前端权限控制界面

## 3. 技术设计

### 3.1 JWT Token设计

**单token方案（24h过期）：**
```java
public class JwtUtils {
    private static final String SECRET_KEY = "your-secret-key";
    private static final long EXPIRATION_TIME = 24 * 60 * 60 * 1000; // 24小时
    
    public enum TokenType {
        ACCESS, REFRESH
    }
    
    public static String generateToken(Long userId, String username, 
                                     List<String> roles, TokenType type) {
        // 根据type设置不同过期时间
        long expiration = type == TokenType.ACCESS ? 
            2 * 60 * 60 * 1000 :  // 2小时
            7 * 24 * 60 * 60 * 1000; // 7天
        
        return Jwts.builder()
                .setSubject(username)
                .claim("userId", userId)
                .claim("roles", roles)
                .claim("type", type)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(SignatureAlgorithm.HS512, SECRET_KEY)
                .compact();
    }
    
    public static Claims parseToken(String token) {
        return Jwts.parser()
                .setSigningKey(SECRET_KEY)
                .parseClaimsJws(token)
                .getBody();
    }
    
    public static boolean validateToken(String token) {
        try {
            parseToken(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
```

**后期扩展为双token：**
- Access Token：2小时过期
- Refresh Token：7天过期
- 前端自动刷新机制

### 3.2 拦截器设计

```java
@Component
public class AuthInterceptor implements HandlerInterceptor {
    
    @Autowired
    private JwtUtils jwtUtils;
    
    @Override
    public boolean preHandle(HttpServletRequest request, 
                           HttpServletResponse response, 
                           Object handler) throws Exception {
        // 1. 获取token
        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("Bearer ")) {
            throw new UnauthorizedException("缺少认证token");
        }
        
        token = token.substring(7);
        
        // 2. 验证token
        if (!jwtUtils.validateToken(token)) {
            throw new UnauthorizedException("token无效或已过期");
        }
        
        // 3. 解析用户信息
        Claims claims = jwtUtils.parseToken(token);
        Long userId = claims.get("userId", Long.class);
        String username = claims.getSubject();
        List<String> roles = claims.get("roles", List.class);
        
        // 4. 设置请求属性
        request.setAttribute("userId", userId);
        request.setAttribute("username", username);
        request.setAttribute("roles", roles);
        
        return true;
    }
}
```

### 3.3 权限注解设计

```java
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequiresPermission {
    String value(); // 权限码，如 "customer:view"
    String[] logical() default "AND"; // 多个权限的逻辑关系
}
```

### 3.4 数据库表设计

```sql
-- 菜单表
CREATE TABLE menu (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL COMMENT '菜单名称',
    path VARCHAR(200) COMMENT '路由路径',
    icon VARCHAR(50) COMMENT '图标',
    parent_id BIGINT DEFAULT 0 COMMENT '父菜单ID',
    sort_order INT DEFAULT 0 COMMENT '排序',
    permission_code VARCHAR(100) COMMENT '权限码',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 角色表
CREATE TABLE role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL COMMENT '角色名称',
    description VARCHAR(200) COMMENT '角色描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 角色菜单关联表
CREATE TABLE role_menu (
    role_id BIGINT NOT NULL,
    menu_id BIGINT NOT NULL,
    PRIMARY KEY (role_id, menu_id)
);

-- 用户角色关联表
CREATE TABLE user_role (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id)
);
```

## 4. 接口设计

### 4.1 认证接口

**POST /api/auth/login**
```json
// 请求
{
    "username": "admin",
    "password": "123456"
}

// 响应
{
    "code": 200,
    "message": "登录成功",
    "data": {
        "accessToken": "eyJhbGciOiJIUzUxMiJ9...",
        "refreshToken": null, // 预留字段
        "expiresIn": 86400,
        "userInfo": {
            "id": 1,
            "username": "admin",
            "roles": ["admin"]
        }
    }
}
```

### 4.2 权限验证接口

**GET /api/user/permissions**
```json
// 响应
{
    "code": 200,
    "data": {
        "permissions": ["customer:view", "customer:edit", "order:view"],
        "menus": [
            {
                "id": 1,
                "name": "客户管理",
                "path": "/customer",
                "icon": "user",
                "children": []
            }
        ]
    }
}
```

## 5. 安全性考虑

1. **Token安全：**
   - 使用HS512签名算法
   - 密钥配置在环境变量中
   - Token包含最小必要信息

2. **请求安全：**
   - HTTPS强制使用
   - CORS配置限制
   - 请求频率限制

3. **数据安全：**
   - 密码加密存储（BCrypt）
   - 敏感信息脱敏
   - 日志记录关键操作

## 6. 测试策略

1. **单元测试：**
   - JWT工具类测试
   - 拦截器测试
   - 权限注解测试

2. **集成测试：**
   - 登录流程测试
   - 权限验证测试
   - 接口权限测试

3. **安全测试：**
   - Token篡改测试
   - 过期Token测试
   - 权限绕过测试

## 7. 部署配置

**application.yml:**
```yaml
jwt:
  secret: ${JWT_SECRET:your-secret-key-here}
  expiration: 86400000 # 24小时
  refresh-expiration: 604800000 # 7天
  
security:
  cors:
    allowed-origins: http://localhost:3000
    allowed-methods: GET,POST,PUT,DELETE
    allowed-headers: "*"
```

## 8. 监控和日志

1. **日志记录：**
   - 登录成功/失败日志
   - 权限验证失败日志
   - 异常日志

2. **监控指标：**
   - 登录成功率
   - 权限验证耗时
   - Token刷新频率

## 9. 后期扩展

1. **双token机制：**
   - 实现Access Token + Refresh Token
   - 前端自动刷新逻辑
   - Token黑名单机制

2. **OAuth2.0集成：**
   - 第三方登录支持
   - 单点登录（SSO）

3. **权限缓存：**
   - Redis缓存权限数据
   - 权限变更实时生效