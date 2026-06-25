# Tasks

## 阶段 0：基础设施补强（所有场景的前置依赖）

- [x] Task 0.1: 补强 RabbitMQConfig 的 ConfirmCallback 和 ReturnsCallback
  - [x] SubTask 0.1.1: 在 RabbitTemplate Bean 中设置 ConfirmCallback，记录 ack 和 cause
  - [x] SubTask 0.1.2: 在 RabbitTemplate Bean 中设置 ReturnsCallback，记录 replyCode 和 message
  - [x] SubTask 0.1.3: 验证 publisher-confirm 和 publisher-returns 生效

- [x] Task 0.2: 设计并声明死信队列(DLX)基础设施
  - [x] SubTask 0.2.1: 在 MqConstants 新增 DLX Exchange 常量（如 `DLX_EXCHANGE = "crm.dlx"`）
  - [x] SubTask 0.2.2: 在 RabbitMQConfig 声明 DLX TopicExchange
  - [x] SubTask 0.2.3: 为每个业务队列添加 `x-dead-letter-exchange` 参数（修改 QueueBuilder）
  - [x] SubTask 0.2.4: 声明各业务队列对应的死信队列（如 `crm.audit.log.dlq`）
  - [x] SubTask 0.2.5: 绑定死信队列到 DLX Exchange

- [x] Task 0.3: 在 CustomerApplication 添加 @EnableScheduling
  - [x] SubTask 0.3.1: 在 CustomerApplication.java 添加 @EnableScheduling 注解

- [x] Task 0.4: 补充 RedisConfig 的 StringRedisTemplate Bean
  - [x] SubTask 0.4.1: 在 RedisConfig 新增 StringRedisTemplate Bean

## 阶段 1：事务边界修复（消息发送的前置依赖）

- [x] Task 1.1: 为 CustomerServiceImpl 增删改方法补充 @Transactional
  - [x] SubTask 1.1.1: 为 save、updateById、removeById、assignOwner、transferCustomer、toPool、claimCustomer 添加 @Transactional(rollbackFor = Exception.class)

- [x] Task 1.2: 为 FollowRecordServiceImpl 增删改方法补充 @Transactional
  - [x] SubTask 1.2.1: 为 save、updateById、removeById 添加 @Transactional(rollbackFor = Exception.class)

- [x] Task 1.3: 为 UserServiceImpl 增删改方法补充 @Transactional
  - [x] SubTask 1.3.1: 为 saveWithAvatar、updateWithAvatar、removeById 添加 @Transactional(rollbackFor = Exception.class)

- [x] Task 1.4: 为 PoolRuleServiceImpl 补充 @Transactional
  - [x] SubTask 1.4.1: 为 executeRecycle 添加 @Transactional(rollbackFor = Exception.class)

## 阶段 2：消息契约定义

- [x] Task 2.1: 定义所有消息 DTO
  - [x] SubTask 2.1.1: 新增 AnalyticsEventDto（entityType、entityId、action、operatorId）
  - [x] SubTask 2.1.2: 新增 AuditLogDto（userId、username、action、module、method、params、ip、result、costTime、errorMsg、createTime）
  - [x] SubTask 2.1.3: 新增 NotificationDto（type、userId、username、email、phone、content、template）
  - [x] SubTask 2.1.4: 新增 PermissionChangeEventDto（userId、roleId、changeType、operatorId）
  - [x] SubTask 2.1.5: 新增 UserChangeEventDto（userId、username、nickname、avatar、phone、email、action）
  - [x] SubTask 2.1.6: 新增 PoolRecycleTaskDto（ruleId、customerIds、batchNo、totalBatch、deadline、noFollowDays）
  - [x] SubTask 2.1.7: 新增 AvatarUploadTaskDto（userId、tempFilePath、fileName、contentType）

- [x] Task 2.2: 在 MqConstants 新增队列和路由键常量
  - [x] SubTask 2.2.1: 新增 AUDIT_LOG_QUEUE、PERMISSION_SYNC_QUEUE、USER_SYNC_QUEUE、POOL_RECYCLE_QUEUE、AVATAR_UPLOAD_QUEUE 常量
  - [x] SubTask 2.2.2: 新增对应路由键常量（audit.#、permission.#、user.#、pool.recycle.#、avatar.#）
  - [x] SubTask 2.2.3: 在 RabbitMQConfig 声明新增队列和绑定

## 阶段 3：场景1 - 客户统计报表异步生成（P0）

- [x] Task 3.1: 实现统计事件生产者
  - [x] SubTask 3.1.1: 在 CustomerServiceImpl 增删改方法后用 @TransactionalEventListener 发送 AnalyticsEventDto
  - [x] SubTask 3.1.2: 在 FollowRecordServiceImpl 增删改方法后发送 AnalyticsEventDto
  - [x] SubTask 3.1.3: 新增 AnalyticsEventPublisher 封装发送逻辑

- [x] Task 3.2: 实现统计消费者
  - [x] SubTask 3.2.1: 新增 AnalyticsConsumer 监听 ANALYTICS_SYNC_QUEUE
  - [x] SubTask 3.2.2: 消费者清除 Redis key `statistics:customer:overview`
  - [x] SubTask 3.2.3: 消费者手动 ACK，失败时 basicNack 转死信

- [x] Task 3.3: 改造统计查询接口
  - [x] SubTask 3.3.1: 改造 CustomerStatisticsServiceImpl.getCustomerOverview() 优先读 Redis 缓存
  - [x] SubTask 3.3.2: 缓存未命中时查 DB 并回填，TTL 30 分钟

## 阶段 4：场景2 - 用户操作审计日志（P0）

- [x] Task 4.1: 创建 sys_audit_log 表
  - [x] SubTask 4.1.1: 编写 sys_audit_log DDL 脚本（按 spec.md 中的定义）
  - [x] SubTask 4.1.2: 新增 SysAuditLog 实体类、Mapper、Service

- [x] Task 4.2: 重构 PermissionAspect 为 @Around
  - [x] SubTask 4.2.1: 将 @Before 改为 @Around
  - [x] SubTask 4.2.2: 在切面中捕获方法执行结果、异常、耗时
  - [x] SubTask 4.2.3: 构建 AuditLogDto 并发送到 AUDIT_LOG_QUEUE
  - [x] SubTask 4.2.4: 从 HttpServletRequest 获取 IP（考虑 X-Forwarded-For）

- [x] Task 4.3: 实现审计消费者
  - [x] SubTask 4.3.1: 新增 AuditLogConsumer 监听 AUDIT_LOG_QUEUE
  - [x] SubTask 4.3.2: 消费者将 AuditLogDto 写入 sys_audit_log 表
  - [x] SubTask 4.3.3: 消费者幂等设计（基于 messageId 去重）

- [x] Task 4.4: 登录/登出/注册手动审计
  - [x] SubTask 4.4.1: 在 AuthController.login/logout/register 方法后手动发送 AuditLogDto

## 阶段 5：场景3 - 用户注册通知（P1）

- [x] Task 5.1: 实现注册通知生产者
  - [x] SubTask 5.1.1: 在 AuthServiceImpl.register() 成功后发送 NotificationDto 到 NOTIFICATION_QUEUE

- [x] Task 5.2: 实现通知消费者
  - [x] SubTask 5.2.1: 新增 NotificationConsumer 监听 NOTIFICATION_QUEUE
  - [x] SubTask 5.2.2: 根据通知类型分发（先实现站内信 DB 存储，邮件/短信预留接口）

## 阶段 6：场景4 - 角色权限变更缓存同步（P1）

- [x] Task 6.1: 实现权限缓存方案
  - [x] SubTask 6.1.1: 新增 PermissionCacheService，实现 Redis 读写（key: `permission:user:{userId}`，TTL 2h）
  - [x] SubTask 6.1.2: 改造权限查询逻辑优先读缓存

- [x] Task 6.2: 实现权限变更生产者
  - [x] SubTask 6.2.1: 在 SysRoleService.configurePermissions() 事务后发送 PermissionChangeEventDto
  - [x] SubTask 6.2.2: 在 SysRoleService.assignRolesToUser() 事务后发送 PermissionChangeEventDto

- [x] Task 6.3: 实现权限同步消费者
  - [x] SubTask 6.3.1: 新增 PermissionSyncConsumer 监听 PERMISSION_SYNC_QUEUE
  - [x] SubTask 6.3.2: 消费者清除 Redis 中对应 user/role 的权限缓存

## 阶段 7：场景5 - 跨服务数据同步（P2，依赖数据库架构澄清）

- [x] Task 7.1: 澄清数据库架构
  - [x] SubTask 7.1.1: 确认各服务是共用数据库还是独立数据库
  - [x] SubTask 7.1.2: 若共用数据库，场景5标记为"无需实现"；若独立数据库，继续后续任务

> **结论：各服务共用同一个数据库（情况 A），场景5无需实现。**
> - 依据 `sqls/数据库规范.md` 第1行："所有模块共用一个数据库 `crm`"
> - 三个服务（crm-auth、crm-customer、crm-system）的 `bootstrap.yml` 均引用 Nacos 共享配置 `common-db.yml`，且均未覆盖 `DB_NAME` 环境变量
> - `common-db.yml` 中 `url: jdbc:mysql://localhost:3306/${DB_NAME:crm_auth}` 默认数据库名一致
> - 各服务 `application.yml` 仅含端口与 mybatis 配置，无独立数据库配置
> - 跨服务可直接跨表查询（如 crm-customer 可直接 JOIN sys_user 表），无需 MQ 同步用户数据

- ~~Task 7.2: 实现用户变更生产者（仅独立数据库时）~~ **无需实现（共用数据库）**
  - ~~SubTask 7.2.1: 在 UserServiceImpl 增删改方法后发送 UserChangeEventDto~~

- ~~Task 7.3: 实现用户同步消费者（仅独立数据库时）~~ **无需实现（共用数据库）**
  - ~~SubTask 7.3.1: 新增 sys_user_cache 表 DDL~~
  - ~~SubTask 7.3.2: 新增 UserSyncConsumer 更新本地缓存表~~
  - ~~SubTask 7.3.3: 改造 FollowRecordServiceImpl.enrichRecords() 从本地缓存查询~~

## 阶段 8：场景6 - 公海池回收异步化（P2）

- [x] Task 8.1: 改造公海回收为分批异步
  - [x] SubTask 8.1.1: 改造 PoolRuleServiceImpl.executeRecycle() 查询后分批发送 PoolRecycleTaskDto
  - [x] SubTask 8.1.2: 新增 PoolRecycleConsumer 监听 POOL_RECYCLE_QUEUE 分批处理
  - [x] SubTask 8.1.3: 新增 @Scheduled 定时任务（每天凌晨 2 点触发）

## 阶段 9：场景7 - 头像 OSS 上传异步化（P2）

- [x] Task 9.1: 改造头像上传为临时文件 + 异步
  - [x] SubTask 9.1.1: 改造 UserServiceImpl.saveWithAvatar() 先存临时文件再发消息
  - [x] SubTask 9.1.2: 新增 AvatarUploadConsumer 读取临时文件上传 OSS 并回写 avatar
  - [x] SubTask 9.1.3: 上传成功后删除临时文件

## Task Dependencies

- Task 0.1, 0.2, 0.3, 0.4 是所有后续任务的前置依赖
- Task 1.x（事务修复）是 Task 3.x、5.x、6.x、7.x、8.x 的前置依赖
- Task 2.x（消息契约）是所有场景实现的前置依赖
- Task 7.1（数据库架构澄清）是 Task 7.2、7.3 的前置依赖
- Task 3.x、4.x 可并行（P0 场景）
- Task 5.x、6.x 可并行（P1 场景）
- Task 8.x、9.x 可并行（P2 场景）
