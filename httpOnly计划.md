# HttpOnly Cookie + Redis Token管理方案

## 一、方案概述

将当前的localStorage token存储方案改造为HttpOnly Cookie + Redis方案，提升安全性并实现真正的登出功能。

### 核心优势
- ✅ 防XSS攻击：JavaScript无法读取HttpOnly Cookie
- ✅ 真正的登出：Redis黑名单机制
- ✅ 自动刷新：服务端统一管理token生命周期
- ✅ 跨标签页同步：Cookie自动共享

## 二、存储方案详解

### 2.1 双Token机制
当前系统使用双token机制：
- **accessToken**：有效期1小时，用于API访问认证
- **refreshToken**：有效期7天，用于刷新accessToken

### 2.2 存储位置与作用

| 组件 | 存储位置 | 存储内容 | 作用 |
|------|---------|---------|------|
| **HttpOnly Cookie** | 浏览器 | accessToken + refreshToken | 自动携带token，防XSS攻击 |
| **Redis黑名单** | Redis服务端 | accessToken | 使登出的token立即失效 |
| **Redis RefreshToken** | Redis服务端 | refreshToken映射 | 管理刷新token，支持撤销 |

### 2.3 为什么需要Redis？

**JWT的本质问题**：JWT是无状态的，一旦签发，在过期前一直有效。

**Redis解决的问题**：
```
场景1：用户登出
不使用Redis：登出后token仍然有效，可以继续访问 ❌
使用Redis：登出后token加入黑名单，立即失效 ✅

场景2：强制下线
不使用Redis：无法强制用户下线 ❌
使用Redis：删除refreshToken，用户刷新token失败 ✅

场景3：Token泄露
不使用Redis：泄露的token在过期前一直可用 ❌
使用Redis：加入黑名单，立即失效 ✅

场景4：修改密码
不使用Redis：旧token仍然有效 ❌
使用Redis：删除所有refreshToken，强制重新登录 ✅
```

### 2.4 Redis存储结构

#### 2.4.1 Token黑名单
```redis
# 用户登出时添加
SET token:blacklist:{accessToken} 1
EXPIRE token:blacklist:{accessToken} {accessToken剩余有效期}

# 示例
SET token:blacklist:eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9... 1
EXPIRE token:blacklist:eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9... 3600

# Gateway验证时检查
EXISTS token:blacklist:{accessToken}
# 返回1表示在黑名单中，拒绝访问
```

#### 2.4.2 RefreshToken管理
```redis
# 登录时存储（一个用户只有一个有效的refreshToken）
SET refresh:token:{userId} {refreshToken}
EXPIRE refresh:token:{userId} 604800  # 7天

# 示例
SET refresh:token:1 "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
EXPIRE refresh:token:1 604800

# 刷新时验证
GET refresh:token:{userId}
# 返回存储的refreshToken，与请求中的对比

# 登出或撤销时删除
DEL refresh:token:{userId}
```

### 2.5 完整流程

#### 登录流程
```
1. 用户提交用户名和密码
2. 后端验证成功，生成accessToken和refreshToken
3. 设置两个HttpOnly Cookie：
   - Cookie: access_token=xxx; HttpOnly; Secure; SameSite=Strict
   - Cookie: refresh_token=xxx; HttpOnly; Secure; SameSite=Strict
4. 将refreshToken存入Redis：
   - SET refresh:token:{userId} {refreshToken}
5. 返回登录成功响应
```

#### 请求流程
```
1. 浏览器自动携带Cookie（access_token和refresh_token）
2. Gateway从Cookie中提取access_token
3. 验证JWT签名
4. 检查Redis黑名单：
   - EXISTS token:blacklist:{access_token}
   - 如果存在，返回401 Unauthorized
5. 解析用户信息，放入请求头
6. 转发请求到下游服务
```

#### 刷新Token流程
```
1. 前端调用 /auth/refresh 接口
2. 浏览器自动携带Cookie（refresh_token）
3. 后端从Cookie中提取refresh_token
4. 验证JWT签名
5. 从Redis获取存储的refreshToken：
   - GET refresh:token:{userId}
6. 对比请求中的refreshToken和Redis中的是否一致
7. 如果一致，生成新的accessToken和refreshToken
8. 更新Cookie和Redis
9. 返回新的token
```

#### 登出流程
```
1. 前端调用 /auth/logout 接口
2. 浏览器自动携带Cookie（access_token）
3. 后端从Cookie中提取access_token
4. 将access_token加入Redis黑名单：
   - SET token:blacklist:{access_token} 1
   - EXPIRE token:blacklist:{access_token} {剩余有效期}
5. 删除Redis中的refreshToken：
   - DEL refresh:token:{userId}
6. 清除浏览器Cookie：
   - Set-Cookie: access_token=; Max-Age=0
   - Set-Cookie: refresh_token=; Max-Age=0
7. 返回登出成功
```

## 三、技术架构

```
┌─────────────┐
│   前端      │
│  Vue + TS   │
└─────────────┘
      │
      │ HTTP请求（自动携带Cookie）
      ↓
┌─────────────┐
│ crm-gateway │
│   8848      │
└─────────────┘
      │
      ├─→ 从Cookie提取token
      │
      └─→ 验证Redis黑名单
           │
           ↓
     ┌─────────────┐
     │    Redis    │
     │   6379      │
     └─────────────┘
           │
           ↓
     ┌─────────────┐
     │  crm-auth   │
     │   8081      │
     └─────────────┘
```

## 三、改造计划（TDD方式）

### 阶段一：Redis Token管理（后端）

#### 3.1.1 创建Token管理服务

**测试用例（RED）：**
```java
// AuthServiceTest.java
@Test
void shouldStoreRefreshTokenInRedis() {
    // Given
    Long userId = 1L;
    String refreshToken = "refresh-token-123";

    // When
    tokenService.storeRefreshToken(userId, refreshToken);

    // Then
    String stored = redisTemplate.opsForValue().get("refresh:token:" + userId);
    assertThat(stored).isEqualTo(refreshToken);
}

@Test
void shouldValidateRefreshTokenFromRedis() {
    // Given
    Long userId = 1L;
    String refreshToken = "refresh-token-123";
    tokenService.storeRefreshToken(userId, refreshToken);

    // When
    boolean valid = tokenService.validateRefreshToken(userId, refreshToken);

    // Then
    assertThat(valid).isTrue();
}

@Test
void shouldAddTokenToBlacklist() {
    // Given
    String accessToken = "access-token-123";
    long expireSeconds = 3600L;

    // When
    tokenService.addToBlacklist(accessToken, expireSeconds);

    // Then
    Boolean isBlacklisted = redisTemplate.hasKey("token:blacklist:" + accessToken);
    assertThat(isBlacklisted).isTrue();
}
```

**实现代码（GREEN）：**
- 创建 `TokenService` 接口和实现类
- 实现Redis存储逻辑
- 实现黑名单管理

**重构（REFACTOR）：**
- 提取Redis Key常量
- 添加过期时间配置

#### 3.1.2 改造AuthServiceImpl

**测试用例（RED）：**
```java
@Test
void shouldStoreRefreshTokenWhenLogin() {
    // Given
    LoginRequest request = new LoginRequest("admin", "password");

    // When
    LoginResponse response = authService.login(request);

    // Then
    Boolean exists = redisTemplate.hasKey("refresh:token:" + response.getUserId());
    assertThat(exists).isTrue();
}

@Test
void shouldAddTokenToBlacklistWhenLogout() {
    // Given
    Long userId = 1L;
    String accessToken = "access-token-123";

    // When
    authService.logout(userId, accessToken);

    // Then
    Boolean isBlacklisted = redisTemplate.hasKey("token:blacklist:" + accessToken);
    assertThat(isBlacklisted).isTrue();
}
```

**实现代码（GREEN）：**
- 登录时调用 `tokenService.storeRefreshToken()`
- 登出时调用 `tokenService.addToBlacklist()`
- 刷新token时验证Redis中的refreshToken

### 阶段二：HttpOnly Cookie支持（后端）

#### 3.2.1 创建Cookie工具类

**测试用例（RED）：**
```java
// CookieUtilTest.java
@Test
void shouldCreateHttpOnlyCookie() {
    // Given
    String name = "access_token";
    String value = "token-123";
    int maxAge = 3600;

    // When
    Cookie cookie = CookieUtil.createHttpOnlyCookie(name, value, maxAge);

    // Then
    assertThat(cookie.isHttpOnly()).isTrue();
    assertThat(cookie.getSecure()).isTrue();
    assertThat(cookie.getName()).isEqualTo(name);
    assertThat(cookie.getValue()).isEqualTo(value);
    assertThat(cookie.getMaxAge()).isEqualTo(maxAge);
}
```

**实现代码（GREEN）：**
```java
public class CookieUtil {
    public static Cookie createHttpOnlyCookie(String name, String value, int maxAge) {
        Cookie cookie = new Cookie(name, value);
        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        cookie.setPath("/");
        cookie.setMaxAge(maxAge);
        cookie.setAttribute("SameSite", "Strict");
        return cookie;
    }
}
```

#### 3.2.2 改造AuthController

**测试用例（RED）：**
```java
// AuthControllerTest.java
@Test
void shouldSetDoubleHttpOnlyCookieWhenLogin() throws Exception {
    // Given
    LoginRequest request = new LoginRequest("admin", "password");

    // When
    mockMvc.perform(post("/api/v1/auth/login")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
    // Then
        .andExpect(status().isOk())
        // 验证accessToken Cookie
        .andExpect(cookie().exists("access_token"))
        .andExpect(cookie().httpOnly("access_token", true))
        .andExpect(cookie().secure("access_token", true))
        // 验证refreshToken Cookie
        .andExpect(cookie().exists("refresh_token"))
        .andExpect(cookie().httpOnly("refresh_token", true))
        .andExpect(cookie().secure("refresh_token", true));
}

@Test
void shouldClearDoubleCookieWhenLogout() throws Exception {
    // When
    mockMvc.perform(post("/api/v1/auth/logout")
            .header("X-User-Id", "1")
            .cookie(new Cookie("access_token", "token-123"))
            .cookie(new Cookie("refresh_token", "refresh-123")))
    // Then
        .andExpect(status().isOk())
        // 验证两个Cookie都被清除
        .andExpect(cookie().maxAge("access_token", 0))
        .andExpect(cookie().maxAge("refresh_token", 0));
}

@Test
void shouldRefreshTokenWithCookie() throws Exception {
    // Given
    String refreshToken = "valid-refresh-token";

    // When
    mockMvc.perform(post("/api/v1/auth/refresh")
            .cookie(new Cookie("refresh_token", refreshToken)))
    // Then
        .andExpect(status().isOk())
        // 验证返回新的双Cookie
        .andExpect(cookie().exists("access_token"))
        .andExpect(cookie().exists("refresh_token"));
}
```

**实现代码（GREEN）：**
```java
@PostMapping("/login")
public Result<LoginResponse> login(@RequestBody LoginRequest request,
                                    HttpServletResponse response) {
    LoginResponse loginResponse = authService.login(request);

    // 设置accessToken Cookie
    Cookie accessTokenCookie = CookieUtil.createHttpOnlyCookie(
        "access_token",
        loginResponse.getAccessToken(),
        jwtUtil.getAccessTokenExpireSeconds()
    );
    response.addCookie(accessTokenCookie);

    // 设置refreshToken Cookie
    Cookie refreshTokenCookie = CookieUtil.createHttpOnlyCookie(
        "refresh_token",
        loginResponse.getRefreshToken(),
        jwtUtil.getRefreshTokenExpireSeconds()
    );
    response.addCookie(refreshTokenCookie);

    return Result.success("登录成功", loginResponse);
}

@PostMapping("/refresh")
public Result<LoginResponse> refreshToken(
        @CookieValue("refresh_token") String refreshToken,
        HttpServletResponse response) {

    LoginResponse loginResponse = authService.refreshToken(refreshToken);

    // 更新双Cookie
    Cookie accessTokenCookie = CookieUtil.createHttpOnlyCookie(
        "access_token",
        loginResponse.getAccessToken(),
        jwtUtil.getAccessTokenExpireSeconds()
    );
    Cookie refreshTokenCookie = CookieUtil.createHttpOnlyCookie(
        "refresh_token",
        loginResponse.getRefreshToken(),
        jwtUtil.getRefreshTokenExpireSeconds()
    );
    response.addCookie(accessTokenCookie);
    response.addCookie(refreshTokenCookie);

    return Result.success("刷新成功", loginResponse);
}

@PostMapping("/logout")
public Result<Void> logout(
        @CookieValue("access_token") String accessToken,
        @RequestHeader("X-User-Id") Long userId,
        HttpServletResponse response) {

    authService.logout(userId, accessToken);

    // 清除双Cookie
    Cookie accessTokenCookie = new Cookie("access_token", null);
    accessTokenCookie.setMaxAge(0);
    accessTokenCookie.setPath("/");
    accessTokenCookie.setHttpOnly(true);
    accessTokenCookie.setSecure(true);

    Cookie refreshTokenCookie = new Cookie("refresh_token", null);
    refreshTokenCookie.setMaxAge(0);
    refreshTokenCookie.setPath("/");
    refreshTokenCookie.setHttpOnly(true);
    refreshTokenCookie.setSecure(true);

    response.addCookie(accessTokenCookie);
    response.addCookie(refreshTokenCookie);

    return Result.success("登出成功", null);
}
```

### 阶段三：Gateway改造

#### 3.3.1 改造JwtAuthenticationFilter

**测试用例（RED）：**
```java
// JwtAuthenticationFilterTest.java
@Test
void shouldExtractTokenFromCookie() {
    // Given
    String token = "valid-token-123";
    MockServerHttpRequest request = MockServerHttpRequest.get("/api/test")
            .cookie(new HttpCookie("access_token", token))
            .build();

    // When
    String extractedToken = filter.getToken(request);

    // Then
    assertThat(extractedToken).isEqualTo(token);
}

@Test
void shouldRejectBlacklistedToken() {
    // Given
    String token = "blacklisted-token";
    redisTemplate.opsForValue().set("token:blacklist:" + token, "1");

    MockServerHttpRequest request = MockServerHttpRequest.get("/api/test")
            .cookie(new HttpCookie("access_token", token))
            .build();
    MockServerWebExchange exchange = MockServerWebExchange.from(request);

    // When
    Mono<Void> result = filter.filter(exchange, chain);

    // Then
    StepVerifier.create(result)
        .expectComplete()
        .verify();
    assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
}
```

**实现代码（GREEN）：**
- 优先从Cookie提取token
- 兼容Authorization头
- 验证Redis黑名单

### 阶段四：前端改造

#### 3.4.1 移除localStorage token存储

**测试用例（RED）：**
```typescript
// user.store.test.ts
describe('UserStore', () => {
  it('should not store token in localStorage', () => {
    const store = useUserStore()
    store.setToken('test-token')

    expect(localStorage.getItem('access_token')).toBeNull()
  })

  it('should clear cookie on logout', async () => {
    const store = useUserStore()
    await store.logout()

    // Cookie should be cleared by backend, frontend just clears state
    expect(store.token).toBe('')
    expect(store.userInfo).toBeNull()
  })
})
```

**实现代码（GREEN）：**
```typescript
// stores/user.ts
export const useUserStore = defineStore('user', {
  state: () => ({
    userInfo: null as UserInfo | null,
    // 移除 token 和 refreshToken 状态
  }),

  actions: {
    // 移除 setToken 和 setRefreshToken 方法

    logout() {
      this.userInfo = null
      // 调用后端登出接口，后端会清除Cookie
      // 不需要手动清除localStorage
    }
  }
})
```

#### 3.4.2 配置axios自动携带Cookie

**测试用例（RED）：**
```typescript
// api/client.test.ts
describe('API Client', () => {
  it('should send credentials (cookies) with requests', async () => {
    const client = createApiClient()

    // Mock response
    mockAxios.onGet('/api/test').reply(200)

    await client.get('/api/test')

    expect(mockAxios.history.get[0].withCredentials).toBe(true)
  })
})
```

**实现代码（GREEN）：**
```typescript
// api/client.ts
const client = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL,
  withCredentials: true, // 自动携带Cookie
  timeout: 10000
})
```

#### 3.4.3 移除手动添加Authorization头

**测试用例（RED）：**
```typescript
// api/client.test.ts
it('should not manually add Authorization header', async () => {
  const client = createApiClient()

  mockAxios.onGet('/api/test').reply(200)

  await client.get('/api/test')

  const request = mockAxios.history.get[0]
  expect(request.headers.Authorization).toBeUndefined()
})
```

**实现代码（GREEN）：**
```typescript
// 移除请求拦截器中手动添加Authorization头的逻辑
client.interceptors.request.use(config => {
  // Cookie会自动携带，无需手动添加Authorization头
  return config
})
```

### 阶段五：集成测试

#### 3.5.1 端到端登录流程测试

**测试用例（RED）：**
```java
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class LoginFlowIntegrationTest {

    @Test
    void shouldLoginWithDoubleHttpOnlyCookie() {
        // Given
        LoginRequest request = new LoginRequest("admin", "password");

        // When
        ResponseEntity<LoginResponse> response = restTemplate.postForEntity(
            "/api/v1/auth/login",
            request,
            LoginResponse.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);

        // 验证双Cookie
        List<String> cookies = response.getHeaders().get(HttpHeaders.SET_COOKIE);
        assertThat(cookies).isNotEmpty();

        // 验证accessToken Cookie
        assertThat(cookies).anyMatch(c -> c.contains("access_token"));
        assertThat(cookies).anyMatch(c -> c.contains("HttpOnly"));
        assertThat(cookies).anyMatch(c -> c.contains("Secure"));

        // 验证refreshToken Cookie
        assertThat(cookies).anyMatch(c -> c.contains("refresh_token"));
    }

    @Test
    void shouldAccessProtectedApiWithCookie() {
        // Given - 先登录获取Cookie
        LoginRequest loginRequest = new LoginRequest("admin", "password");
        ResponseEntity<LoginResponse> loginResponse = restTemplate.postForEntity(
            "/api/v1/auth/login",
            loginRequest,
            LoginResponse.class
        );
        List<String> cookies = loginResponse.getHeaders().get(HttpHeaders.SET_COOKIE);

        // When - 使用Cookie访问受保护API
        HttpHeaders headers = new HttpHeaders();
        headers.put(HttpHeaders.COOKIE, cookies);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<String> apiResponse = restTemplate.exchange(
            "/api/v1/auth/me",
            HttpMethod.GET,
            entity,
            String.class
        );

        // Then
        assertThat(apiResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void shouldRejectRequestAfterLogout() {
        // Given - 登录
        LoginRequest loginRequest = new LoginRequest("admin", "password");
        ResponseEntity<LoginResponse> loginResponse = restTemplate.postForEntity(
            "/api/v1/auth/login",
            loginRequest,
            LoginResponse.class
        );
        List<String> cookies = loginResponse.getHeaders().get(HttpHeaders.SET_COOKIE);

        // When - 登出
        HttpHeaders headers = new HttpHeaders();
        headers.put(HttpHeaders.COOKIE, cookies);
        headers.add("X-User-Id", "1");
        HttpEntity<Void> logoutEntity = new HttpEntity<>(headers);
        restTemplate.postForEntity("/api/v1/auth/logout", logoutEntity, Void.class);

        // Then - 再次访问应被拒绝（token在黑名单中）
        HttpEntity<Void> accessEntity = new HttpEntity<>(headers);
        ResponseEntity<String> accessResponse = restTemplate.exchange(
            "/api/v1/auth/me",
            HttpMethod.GET,
            accessEntity,
            String.class
        );
        assertThat(accessResponse.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void shouldRefreshTokenWithCookie() {
        // Given - 登录
        LoginRequest loginRequest = new LoginRequest("admin", "password");
        ResponseEntity<LoginResponse> loginResponse = restTemplate.postForEntity(
            "/api/v1/auth/login",
            loginRequest,
            LoginResponse.class
        );
        List<String> cookies = loginResponse.getHeaders().get(HttpHeaders.SET_COOKIE);

        // When - 刷新token
        HttpHeaders headers = new HttpHeaders();
        headers.put(HttpHeaders.COOKIE, cookies);
        HttpEntity<Void> refreshEntity = new HttpEntity<>(headers);

        ResponseEntity<LoginResponse> refreshResponse = restTemplate.exchange(
            "/api/v1/auth/refresh",
            HttpMethod.POST,
            refreshEntity,
            LoginResponse.class
        );

        // Then
        assertThat(refreshResponse.getStatusCode()).isEqualTo(HttpStatus.OK);

        // 验证返回新的双Cookie
        List<String> newCookies = refreshResponse.getHeaders().get(HttpHeaders.SET_COOKIE);
        assertThat(newCookies).isNotEmpty();
        assertThat(newCookies).anyMatch(c -> c.contains("access_token"));
        assertThat(newCookies).anyMatch(c -> c.contains("refresh_token"));
    }
}
```

## 四、配置文件修改

### 4.1 Nacos配置

**common-redis.yml:**
```yaml
spring:
  data:
    redis:
      host: localhost
      port: 6379
      password:
      database: 0
      timeout: 3000ms
      lettuce:
        pool:
          max-active: 8
          max-wait: -1ms
          max-idle: 8
          min-idle: 0
```

**crm-auth.yml:**
```yaml
jwt:
  secret: crm-system-secret-key-must-be-at-least-256-bits
  expiration: 3600000 # 1小时
  refresh-expiration: 604800000 # 7天

cookie:
  domain: localhost
  path: /
  http-only: true
  secure: true
  same-site: Strict
```

### 4.2 前端配置

**vite.config.ts:**
```typescript
export default defineConfig({
  server: {
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        // 不重写路径，保留/api前缀
      }
    }
  }
})
```

## 五、实施步骤

### Step 1: 后端基础设施（1天）
1. ✅ 添加Redis依赖到crm-common
2. ✅ 创建RedisConfig配置类
3. ⬜ 创建TokenService接口和实现
4. ⬜ 编写TokenService单元测试
5. ⬜ 实现Redis token存储逻辑

### Step 2: 后端Cookie支持（1天）
1. ⬜ 创建CookieUtil工具类
2. ⬜ 编写CookieUtil单元测试
3. ⬜ 改造AuthController设置Cookie
4. ⬜ 编写AuthController集成测试
5. ⬜ 改造AuthServiceImpl使用Redis

### Step 3: Gateway改造（0.5天）
1. ⬜ 改造JwtAuthenticationFilter
2. ⬜ 编写Filter单元测试
3. ⬜ 添加Redis黑名单验证
4. ⬜ 编写黑名单验证测试

### Step 4: 前端改造（1天）
1. ⬜ 配置axios withCredentials
2. ⬜ 移除localStorage token存储
3. ⬜ 移除手动Authorization头
4. ⬜ 编写前端单元测试
5. ⬜ 更新路由守卫逻辑

### Step 5: 集成测试（0.5天）
1. ⬜ 编写端到端登录流程测试
2. ⬜ 测试跨域Cookie传递
3. ⬜ 测试登出黑名单生效
4. ⬜ 测试token刷新机制

### Step 6: 部署验证（0.5天）
1. ⬜ 配置生产环境HTTPS
2. ⬜ 配置生产环境Cookie域名
3. ⬜ 配置Redis连接
4. ⬜ 验证生产环境功能

## 六、注意事项

### 6.1 安全配置
- ✅ **必须使用HTTPS**：Secure Cookie要求HTTPS
- ✅ **配置SameSite**：防止CSRF攻击
- ✅ **设置合理的过期时间**：accessToken 1小时，refreshToken 7天

### 6.2 跨域配置
```java
@Configuration
public class CorsConfig {
    @Bean
    public CorsWebFilter corsWebFilter() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowCredentials(true); // 允许携带Cookie
        config.addAllowedOrigin("http://localhost:5173"); // 前端地址
        config.addAllowedHeader("*");
        config.addAllowedMethod("*");

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return new CorsWebFilter(source);
    }
}
```

### 6.3 兼容性考虑
- Gateway同时支持Cookie和Authorization头
- 前端同时支持新旧登录方式（过渡期）
- 保留refreshToken接口兼容性

## 七、测试清单

### 后端测试
- [ ] TokenService单元测试
- [ ] CookieUtil单元测试
- [ ] AuthServiceImpl集成测试
- [ ] AuthController集成测试
- [ ] JwtAuthenticationFilter单元测试
- [ ] 端到端登录流程测试

### 前端测试
- [ ] UserStore单元测试
- [ ] API Client单元测试
- [ ] 路由守卫测试
- [ ] 登录组件测试

### 集成测试
- [ ] 登录流程测试
- [ ] 登出黑名单测试
- [ ] Token刷新测试
- [ ] 跨域Cookie测试

## 八、回滚方案

如果新方案出现问题，可以快速回滚：

1. **后端回滚**：
   - Gateway恢复只从Authorization头提取token
   - AuthController恢复返回token到响应体
   - AuthServiceImpl移除Redis存储逻辑

2. **前端回滚**：
   - 恢复localStorage存储token
   - 恢复手动添加Authorization头
   - 移除withCredentials配置

3. **数据清理**：
   - 清理Redis中的token数据
   - 清理用户浏览器的Cookie

## 九、性能优化

### 9.1 Redis优化
- 使用Pipeline批量操作
- 合理设置过期时间
- 监控Redis内存使用

### 9.2 Cookie优化
- Cookie大小控制在4KB以内
- 只存储必要的token信息
- 使用压缩算法（如果需要）

## 十、监控与日志

### 10.1 关键指标
- Token生成/刷新次数
- 黑名单命中率
- Redis响应时间
- 登录成功率

### 10.2 日志记录
```java
log.info("用户登录成功，设置HttpOnly Cookie，userId={}", userId);
log.info("Token加入黑名单，userId={}, token={}", userId, tokenPrefix);
log.warn("检测到黑名单Token访问，userId={}, ip={}", userId, ip);
```

---

**预计总工时：4.5天**

**风险等级：中等**

**优先级：高（安全问题）**
