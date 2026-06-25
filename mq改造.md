# RabbitMQ 改造计划

> 本文档列出 CRM 项目中所有可引入 RabbitMQ 的业务场景，按优先级排序，并给出具体实施方案。
> 当前状态：MQ 基础设施（Exchange/Queue/Binding/依赖/配置）已全部就绪，但无任何生产者/消费者代码。

---

## 一、现状分析

### 1.1 已有基础设施

| 资源 | 名称 | 状态 |
|------|------|------|
| TopicExchange | `crm.business.event` | 已声明 |
| DirectExchange | `crm.ai.result` | 已声明 |
| Queue | `crm.ai.task` | 已声明（对应服务未实现） |
| Queue | `crm.analytics.sync` | 已声明（可复用） |
| Queue | `crm.notification` | 已声明（标注"预留"，可复用） |
| Queue | `crm.ai.result` | 已声明（对应服务未实现） |
| MessageConverter | Jackson2JsonMessageConverter | 已声明 |
| RabbitTemplate | - | 已声明 |
| 共享配置 | `common-rabbitmq.yml` | 已在 Nacos |

### 1.2 存在的问题

1. **基础设施闲置**：全代码库无任何 `@RabbitListener` 或 `convertAndSend` 调用
2. **设计错位**：`AI_TASK_QUEUE` / `AI_RESULT_QUEUE` 为规划中未实现的 crm-ai 服务设计，实际架构无此服务
3. **全同步实现**：所有业务均为同步处理，统计聚合、公海回收、N+1 Feign 调用存在性能瓶颈
4. **容错粗糙**：跨服务 Feign 调用失败时 `catch (Exception e) {}` 静默忽略

---

## 二、改造场景清单（按优先级）

### P0 - 强烈推荐

#### 场景 1：客户统计报表异步生成

| 项目 | 内容 |
|------|------|
| **现状** | `CustomerStatisticsServiceImpl.getCustomerOverview()` 单次请求串行执行 7 类聚合查询（总数/活跃/本月新增/转化率/行业分布/等级分布/12 月趋势） |
| **问题** | 接口响应慢；数据量大时易超时；每次请求实时计算无缓存 |
| **方案** | 客户/跟进/订单增删改时发送 `analytics.customer.changed` 事件到 `ANALYTICS_SYNC_QUEUE`，消费者异步预计算统计结果并写入 Redis 缓存，接口直接读缓存 |
| **复用资源** | 复用已声明的 `ANALYTICS_SYNC_QUEUE` 和 `BUSINESS_EXCHANGE` |
| **涉及文件** | `CustomerStatisticsServiceImpl`、`CustomerServiceImpl`、`FollowRecordServiceImpl`、`SalesOrderServiceImpl` |
| **预期收益** | 统计接口从 O(N 次查询) 降为 O(1 缓存读取)；写操作触发统计更新 |

**实施步骤**：
1. 在 `MqConstants` 新增路由键 `ANALYTICS_CUSTOMER_KEY = "analytics.customer.#"`
2. 新增 `AnalyticsEventDto`（包含 entityType、entityId、action）
3. 在客户/跟进/订单的增删改方法后发送消息
4. 在 crm-customer 新增 `AnalyticsConsumer`，监听队列异步更新 Redis 统计缓存
5. 改造 `getCustomerOverview()` 优先读缓存，缓存未命中再查 DB 并回填

---

#### 场景 2：用户操作审计日志

| 项目 | 内容 |
|------|------|
| **现状** | 全项目仅用 `log.info/warn` 打印日志，无独立审计表，敏感操作（登录/权限配置/客户分配）无结构化留痕 |
| **问题** | 审计日志与业务逻辑耦合同一线程；无法结构化查询历史操作；权限变更、客户分配等无独立审计记录 |
| **方案** | 新增审计队列，关键操作后发送审计事件消息，消费者异步写入审计日志表 |
| **新增资源** | 新增 `AUDIT_LOG_QUEUE` 队列 + 绑定到 `BUSINESS_EXCHANGE` |
| **涉及文件** | `PermissionAspect`、`AuthController`、`SysRoleService`、`CustomerController`、新增 `AuditLogConsumer` |
| **预期收益** | 业务接口不阻塞；审计日志结构化存储可查询；审计逻辑独立演进 |

**实施步骤**：
1. 新建 `sys_audit_log` 表（id、user_id、username、action、module、method、params、ip、result、cost_time、create_time）
2. 在 `MqConstants` 新增 `AUDIT_LOG_QUEUE = "crm.audit.log"` 和路由键 `AUDIT_ROUTING_KEY = "audit.#"`
3. 在 `RabbitMQConfig` 新增队列和绑定
4. 新增 `AuditLogDto` 和 `AuditLogService`
5. 在 `PermissionAspect` 切面中发送审计消息（成功/失败都记录）
6. 在关键 Controller（登录/登出/权限配置/客户分配）方法后发送审计消息
7. 新增 `AuditLogConsumer` 消费者异步写入 DB
8. 提供审计日志查询接口

---

### P1 - 推荐

#### 场景 3：用户注册通知

| 项目 | 内容 |
|------|------|
| **现状** | `AuthServiceImpl.register()` 注册成功后直接返回，无任何欢迎邮件/短信/站内信通知 |
| **问题** | 注册流程无法扩展通知能力；若未来加邮件/短信，同步调用会拖慢注册响应 |
| **方案** | 注册成功后发送 `notification.register` 消息到 `NOTIFICATION_QUEUE`，消费者异步发送通知 |
| **复用资源** | 复用已声明的 `NOTIFICATION_QUEUE`（标注"预留"，正好启用） |
| **涉及文件** | `AuthServiceImpl`、新增 `NotificationConsumer` |
| **预期收益** | 注册接口快速返回；通知失败不影响注册成功；可扩展多种通知渠道 |

**实施步骤**：
1. 新增 `NotificationDto`（type、userId、username、email、phone、content、template）
2. 在 `AuthServiceImpl.register()` 用户创建成功后发送通知消息
3. 在 crm-auth 或 crm-system 新增 `NotificationConsumer` 监听 `NOTIFICATION_QUEUE`
4. 消费者根据通知类型分发：邮件（SMTP）、短信（阿里云）、站内信（DB）
5. 后续可扩展：密码修改通知、客户分配通知、公海回收通知等

---

#### 场景 4：角色权限变更缓存同步

| 项目 | 内容 |
|------|------|
| **现状** | `SysRoleService.configurePermissions()` 和 `assignRolesToUser()` 修改权限后，已签发 JWT 仍携带旧权限，对在线用户不生效，需等 Token 过期或刷新 |
| **问题** | 权限变更实时性差；若后续引入权限缓存，多实例间缓存无法同步 |
| **方案** | 权限配置/角色分配变更后发送 `permission.changed` 事件，各服务监听清除本地权限缓存或通知用户重新登录 |
| **新增资源** | 新增 `PERMISSION_SYNC_QUEUE` 队列 |
| **涉及文件** | `SysRoleService`、新增 `PermissionSyncConsumer` |
| **预期收益** | 权限变更实时生效；多实例缓存一致性；可扩展为强制下线 |

**实施步骤**：
1. 在 `MqConstants` 新增 `PERMISSION_SYNC_QUEUE = "crm.permission.sync"` 和路由键 `PERMISSION_ROUTING_KEY = "permission.#"`
2. 新增 `PermissionChangeEventDto`（userId、roleId、changeType、operatorId）
3. 在 `SysRoleService.configurePermissions()` 和 `assignRolesToUser()` 事务提交后发送消息
4. 各服务新增 `PermissionSyncConsumer` 监听队列
5. 消费者逻辑：
   - 清除 Redis 中该用户/角色的权限缓存
   - 将该用户 accessToken 加入黑名单（强制重新登录）
   - 或推送 WebSocket 通知前端刷新权限

---

### P2 - 可选

#### 场景 5：跨服务数据同步解耦（解决 N+1 Feign 调用）

| 项目 | 内容 |
|------|------|
| **现状** | `FollowRecordServiceImpl.enrichRecords()` 对每个 followerId 单独 Feign 调用查姓名，N 个跟进人 = N 次 HTTP 调用；`CustomerServiceImpl.getCustomerDetail()` Feign 查负责人；失败时 `catch (Exception e) {}` 静默忽略 |
| **问题** | N+1 Feign 调用性能差；Feign 失败静默忽略导致数据不一致无感知 |
| **方案** | 用户信息变更时（crm-system 的 update/delete）发送 `user.changed` 事件，crm-customer 消费后更新本地用户信息缓存 |
| **新增资源** | 新增 `USER_SYNC_QUEUE` 队列 |
| **涉及文件** | `UserServiceImpl`、`FollowRecordServiceImpl`、`CustomerServiceImpl`、新增 `UserSyncConsumer` |
| **预期收益** | 消除跨服务同步调用延迟；解决 N+1 问题；Feign 失败容错转为最终一致性 |

**实施步骤**：
1. 在 crm-customer 新建 `sys_user_cache` 表（id、username、nickname、avatar、phone、email、update_time）
2. 在 `MqConstants` 新增 `USER_SYNC_QUEUE = "crm.user.sync"` 和路由键 `USER_ROUTING_KEY = "user.#"`
3. 新增 `UserChangeEventDto`（userId、username、nickname、avatar、phone、email、action）
4. 在 `UserServiceImpl` 的 save/update/delete 方法后发送用户变更消息
5. 在 crm-customer 新增 `UserSyncConsumer` 消费者更新本地缓存表
6. 改造 `FollowRecordServiceImpl.enrichRecords()` 和 `CustomerServiceImpl` 从本地缓存表查询用户信息
7. 定时任务兜底：每天凌晨全量同步一次用户信息

---

#### 场景 6：公海池回收任务异步化

| 项目 | 内容 |
|------|------|
| **现状** | `PoolRuleServiceImpl.executeRecycle()` 同步遍历规则 → 查询符合条件客户 → 逐个查最后跟进 → 逐个更新，客户量大时接口长时间阻塞 |
| **问题** | 手动触发同步执行，数据量大时响应慢甚至超时；无定时自动执行机制 |
| **方案** | 通过定时任务触发，分批发送回收任务消息，消费者分批处理 |
| **新增资源** | 新增 `POOL_RECYCLE_QUEUE` 队列 |
| **涉及文件** | `PoolRuleServiceImpl`、新增 `PoolRecycleConsumer` |
| **预期收益** | 回收操作异步化不阻塞调用方；可分片并行处理；可扩展为定时自动回收 |

**实施步骤**：
1. 在 `MqConstants` 新增 `POOL_RECYCLE_QUEUE = "crm.pool.recycle"` 和路由键 `POOL_ROUTING_KEY = "pool.recycle.#"`
2. 新增 `PoolRecycleTaskDto`（ruleId、customerIds、batchNo、totalBatch）
3. 改造 `PoolRuleServiceImpl.executeRecycle()`：查询符合条件客户后分批发送消息
4. 新增 `PoolRecycleConsumer` 消费者分批处理客户回收
5. 新增 `@Scheduled` 定时任务（如每天凌晨 2 点执行）自动触发回收
6. 记录回收日志到独立表，支持查询回收历史

---

#### 场景 7：用户头像 OSS 上传异步化

| 项目 | 内容 |
|------|------|
| **现状** | `UserServiceImpl.saveWithAvatar()` / `updateWithAvatar()` 同步上传 OSS 后才保存 DB，OSS 上传失败时返回 null（静默忽略，头像丢失） |
| **问题** | OSS 上传耗时影响接口响应；上传失败无重试机制 |
| **方案** | 先保存用户基本信息（avatar 字段暂空），发送头像上传任务消息，消费者异步上传 OSS 后回写 avatar 字段 |
| **新增资源** | 新增 `AVATAR_UPLOAD_QUEUE` 队列 |
| **涉及文件** | `UserServiceImpl`、新增 `AvatarUploadConsumer` |
| **预期收益** | 用户创建/更新接口快速响应；上传失败可重试 |

**实施步骤**：
1. 在 `MqConstants` 新增 `AVATAR_UPLOAD_QUEUE = "crm.avatar.upload"` 和路由键 `AVATAR_ROUTING_KEY = "avatar.#"`
2. 新增 `AvatarUploadTaskDto`（userId、fileBase64、fileName、contentType）
3. 改造 `UserServiceImpl.saveWithAvatar()`：先保存用户信息（avatar 为空），发送上传任务消息
4. 新增 `AvatarUploadConsumer` 消费者异步上传 OSS 并回写 avatar 字段
5. 配置死信队列处理上传失败的消息，支持重试 3 次

---

### P3 - 不推荐

#### 场景 8：Token 黑名单处理（不推荐引入 MQ）

| 项目 | 内容 |
|------|------|
| **现状** | 登出时 `TokenServiceImpl.addToBlacklist()` 同步写 Redis，Gateway 每次请求 `GatewayTokenService.isBlacklisted()` 同步查 Redis |
| **分析** | 当前 Redis 方案已足够高效，**不建议**为 Token 黑名单引入 MQ |
| **可选扩展** | 若未来需要"强制下线通知"（管理员踢人下线），可通过 MQ 广播 `user.force.logout` 事件，各服务实例监听后主动清除该用户相关会话/缓存 |

---

## 三、新增队列汇总

| 队列名 | Exchange | Routing Key | 用途 | 优先级 |
|--------|----------|-------------|------|--------|
| `crm.analytics.sync`（复用） | `crm.business.event` | `analytics.#` | 统计报表异步生成 | P0 |
| `crm.audit.log`（新增） | `crm.business.event` | `audit.#` | 用户操作审计日志 | P0 |
| `crm.notification`（复用） | `crm.business.event` | `notification.#` | 注册/通知 | P1 |
| `crm.permission.sync`（新增） | `crm.business.event` | `permission.#` | 权限变更缓存同步 | P1 |
| `crm.user.sync`（新增） | `crm.business.event` | `user.#` | 跨服务用户数据同步 | P2 |
| `crm.pool.recycle`（新增） | `crm.business.event` | `pool.recycle.#` | 公海池回收异步化 | P2 |
| `crm.avatar.upload`（新增） | `crm.business.event` | `avatar.#` | 头像 OSS 上传异步化 | P2 |

---

## 四、实施路线图

### 第一阶段（P0）：统计异步化 + 审计日志
- 完成场景 1、场景 2
- 复用 `ANALYTICS_SYNC_QUEUE`，新增 `AUDIT_LOG_QUEUE`
- 预期收益：解决统计接口性能瓶颈，建立审计能力

### 第二阶段（P1）：通知 + 权限同步
- 完成场景 3、场景 4
- 复用 `NOTIFICATION_QUEUE`，新增 `PERMISSION_SYNC_QUEUE`
- 预期收益：注册通知能力，权限变更实时生效

### 第三阶段（P2）：数据同步 + 异步任务
- 完成场景 5、场景 6、场景 7
- 新增 `USER_SYNC_QUEUE`、`POOL_RECYCLE_QUEUE`、`AVATAR_UPLOAD_QUEUE`
- 预期收益：解决 N+1 调用，公海回收异步化，头像上传异步化

---

## 五、通用规范

### 5.1 消息生产规范
- 所有消息使用 `MessageDto<T>` 包装，填充 messageId（UUID）、eventType、timestamp、source
- 消息发送放在事务提交后（使用 `@TransactionalEventListener` 或 `TransactionSynchronizationManager`）
- 关键业务消息开启确认回调（publisher-confirm）
- 消息体避免大对象，超过 1MB 改用文件存储 + 传递路径

### 5.2 消息消费规范
- 消费者使用手动 ACK（`acknowledge-mode: manual`）
- 消费失败时根据异常类型决定：重试 / 死信队列 / 丢弃
- 消费者需保证幂等性（基于 messageId 或业务唯一键去重）
- 消费逻辑避免长事务，批量操作分批提交

### 5.3 死信队列规范
- 每个业务队列配置对应死信队列（DLX）
- 死信队列消息保留 7 天
- 提供死信消息查询和重发接口

### 5.4 监控规范
- 监控队列深度、消费速率、失败率
- 关键队列（审计、统计）深度超过阈值告警
- 消费失败日志单独收集

---

## 六、风险与应对

| 风险 | 应对 |
|------|------|
| MQ 宕机导致业务不可用 | 生产者发送失败降级为同步处理或本地缓存重试 |
| 消息丢失 | 开启 publisher-confirm + 消费者手动 ACK + 持久化 |
| 消息重复消费 | 消费者幂等设计（Redis 去重 + DB 唯一索引） |
| 消息积压 | 监控告警 + 临时扩容消费者 + 消息过期策略 |
| 消费顺序问题 | 同一业务 key 路由到同一队列保证顺序 |

---

## 七、验收标准

每个场景完成后需满足：
1. 生产者发送消息可查（日志 + RabbitMQ 管理界面）
2. 消费者正确处理消息（ACK + 业务结果验证）
3. 消费失败有重试或死信处理
4. 幂等性验证（重复消费不产生脏数据）
5. 性能对比（改造前后接口响应时间对比）
