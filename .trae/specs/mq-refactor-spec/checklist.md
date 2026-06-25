# Checklist

## 阶段 0：基础设施补强
- [x] RabbitTemplate 配置了 ConfirmCallback，能记录 ack=true/false 和 cause
- [x] RabbitTemplate 配置了 ReturnsCallback，能记录 replyCode 和 message
- [x] DLX Exchange（crm.dlx）已声明
- [x] 每个业务队列都配置了 x-dead-letter-exchange 参数
- [x] 每个业务队列都有对应的死信队列（.dlq 后缀）
- [x] 死信队列绑定到 DLX Exchange
- [x] CustomerApplication 已添加 @EnableScheduling
- [x] RedisConfig 已新增 StringRedisTemplate Bean

## 阶段 1：事务边界修复
- [x] CustomerServiceImpl 的 save/updateById/removeById/assignOwner/transferCustomer/toPool/claimCustomer 均有 @Transactional
- [x] FollowRecordServiceImpl 的 save/updateById/removeById 均有 @Transactional
- [x] UserServiceImpl 的 saveWithAvatar/updateWithAvatar/removeById 均有 @Transactional
- [x] PoolRuleServiceImpl 的 executeRecycle 有 @Transactional

## 阶段 2：消息契约定义
- [x] AnalyticsEventDto 已定义（entityType、entityId、action、operatorId）
- [x] AuditLogDto 已定义（userId、username、action、module、method、params、ip、result、costTime、errorMsg、createTime）
- [x] NotificationDto 已定义（type、userId、username、email、phone、content、template）
- [x] PermissionChangeEventDto 已定义（userId、roleId、changeType、operatorId）
- [x] UserChangeEventDto 已定义（userId、username、nickname、avatar、phone、email、action）
- [x] PoolRecycleTaskDto 已定义（ruleId、customerIds、batchNo、totalBatch、deadline、noFollowDays）
- [x] AvatarUploadTaskDto 已定义（userId、tempFilePath、fileName、contentType）—— 不含 fileBase64
- [x] MqConstants 新增了 AUDIT_LOG_QUEUE、PERMISSION_SYNC_QUEUE、USER_SYNC_QUEUE、POOL_RECYCLE_QUEUE、AVATAR_UPLOAD_QUEUE
- [x] RabbitMQConfig 声明了新增队列和绑定

## 阶段 3：场景1 - 客户统计报表异步生成
- [x] CustomerServiceImpl 增删改方法后通过 @TransactionalEventListener 发送 AnalyticsEventDto
- [x] FollowRecordServiceImpl 增删改方法后发送 AnalyticsEventDto
- [x] AnalyticsConsumer 监听 ANALYTICS_SYNC_QUEUE 并清除 Redis 缓存
- [x] CustomerStatisticsServiceImpl.getCustomerOverview() 优先读 Redis（key: statistics:customer:overview，TTL 30 分钟）
- [x] 缓存未命中时查 DB 并回填
- [x] 消费者手动 ACK，失败时 basicNack 转死信

## 阶段 4：场景2 - 用户操作审计日志
- [x] sys_audit_log 表 DDL 已创建（含索引 idx_user_id、idx_create_time、idx_module_action）
- [x] SysAuditLog 实体类、Mapper、Service 已创建
- [x] PermissionAspect 已从 @Before 改为 @Around
- [x] 切面能捕获方法执行结果、异常、耗时
- [x] 切面构建 AuditLogDto 并发送到 AUDIT_LOG_QUEUE
- [x] 切面从 HttpServletRequest 获取 IP（考虑 X-Forwarded-For）
- [x] AuditLogConsumer 监听 AUDIT_LOG_QUEUE 并写入 sys_audit_log 表
- [x] 消费者幂等设计（基于 messageId 去重）
- [x] AuthController.login/logout/register 手动发送审计消息

## 阶段 5：场景3 - 用户注册通知
- [x] AuthServiceImpl.register() 成功后发送 NotificationDto 到 NOTIFICATION_QUEUE
- [x] NotificationConsumer 监听 NOTIFICATION_QUEUE
- [x] 消费者根据通知类型分发（站内信 DB 存储，邮件/短信预留接口）

## 阶段 6：场景4 - 角色权限变更缓存同步
- [x] PermissionCacheService 已实现（key: permission:user:{userId}，TTL 2h）
- [x] 权限查询逻辑已改造为优先读缓存
- [x] SysRoleService.configurePermissions() 事务后发送 PermissionChangeEventDto
  - 已修复：使用 PermissionChangeEvent + PermissionChangeEventPublisher（@TransactionalEventListener AFTER_COMMIT）
- [x] SysRoleService.assignRolesToUser() 事务后发送 PermissionChangeEventDto
  - 已修复：使用 PermissionChangeEvent + PermissionChangeEventPublisher（@TransactionalEventListener AFTER_COMMIT）
- [x] PermissionSyncConsumer 监听 PERMISSION_SYNC_QUEUE 并清除 Redis 权限缓存

## 阶段 7：场景5 - 跨服务数据同步
- [x] 数据库架构已澄清（共用 or 独立）
  - 结论：共用数据库。docker-compose.yml 中 MySQL 仅创建 crm_auth 一个库；common-db.yml 中 DB_NAME 默认值为 crm_auth，各服务 application.yml 未覆盖 DB_NAME，所有服务连接同一数据库。
- [x] 若共用数据库：场景5标记为"无需实现"
  - 已确认无需实现：代码中无 UserSyncConsumer、无 sys_user_cache 表、UserChangeEventDto 虽已定义但未使用。
- [x] 若独立数据库：sys_user_cache 表 DDL 已创建（N/A - 共用数据库，不适用）
- [x] 若独立数据库：UserServiceImpl 增删改后发送 UserChangeEventDto（N/A - 共用数据库，不适用）
- [x] 若独立数据库：UserSyncConsumer 更新本地缓存表（N/A - 共用数据库，不适用）
- [x] 若独立数据库：FollowRecordServiceImpl.enrichRecords() 从本地缓存查询（N/A - 共用数据库，不适用）

## 阶段 8：场景6 - 公海池回收异步化
- [x] PoolRuleServiceImpl.executeRecycle() 改造为分批发送 PoolRecycleTaskDto
- [x] PoolRecycleConsumer 监听 POOL_RECYCLE_QUEUE 分批处理
- [x] @Scheduled 定时任务已配置（每天凌晨 2 点）

## 阶段 9：场景7 - 头像 OSS 上传异步化
- [x] UserServiceImpl.saveWithAvatar() 改为先存临时文件再发消息
- [x] AvatarUploadTaskDto 携带 tempFilePath（非 fileBase64）
- [x] AvatarUploadConsumer 读取临时文件上传 OSS 并回写 avatar
- [x] 上传成功后删除临时文件
- [x] 死信队列处理上传失败的消息（重试 3 次）
  - 已修复：基于 x-retry-count 消息头，失败时若 retryCount < 3 重新投递，达到 3 次转死信

## 通用验证
- [x] 所有消费者使用手动 ACK
  - common-rabbitmq.yml 配置 acknowledge-mode: manual；6 个消费者均使用 channel.basicAck/basicNack。
- [x] 所有消费者幂等设计
  - 已修复：NotificationConsumer 和 AvatarUploadConsumer 添加 Redis messageId 去重（24h TTL）；AuditLogConsumer 已有；AnalyticsConsumer/PermissionSyncConsumer/PoolRecycleConsumer 靠操作本身幂等（删缓存/设状态）天然幂等。
- [x] 所有消息发送在事务提交后（@TransactionalEventListener AFTER_COMMIT）
  - 已修复：SysRoleService 使用 PermissionChangeEvent + Publisher；UserServiceImpl 使用 AvatarUploadEvent + Publisher；CustomerServiceImpl/FollowRecordServiceImpl 已有 AnalyticsEventPublisher。AuthController 在 Controller 层发送（无事务，可接受）。PoolRuleServiceImpl.executeRecycle 仅读数据无写操作（可接受）。
- [ ] RabbitMQ 管理界面可见所有队列和绑定
  - 需运行时验证，无法通过代码检查确认。
- [ ] 关键队列（审计、统计）深度监控告警
  - 需运维配置，无法通过代码检查确认。
