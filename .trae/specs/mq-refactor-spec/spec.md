# MQ 改造方案执行细节补充 Spec

## Why

当前 `mq改造.md` 方案框架完整（8 个场景、优先级、涉及文件），但深入代码分析后发现存在 7 个高优先级阻塞问题和多处与实际代码不符的情况，无法直接获取执行信心。本 Spec 旨在补充执行所需的具体技术细节，使方案达到"可直接编码实现"的程度。

## What Changes

### 基础设施补强
- **补充 RabbitTemplate 的 ConfirmCallback 和 ReturnsCallback**，使 publisher-confirm 配置真正生效
- **设计并声明死信队列(DLX)基础设施**，所有新增业务队列统一配置 DLX
- **在 CustomerApplication 添加 `@EnableScheduling`**，支持定时任务

### 事务边界修复
- **为所有触发消息发送的增删改方法补充 `@Transactional` 注解**，使 `@TransactionalEventListener` 可生效
- 涉及：CustomerServiceImpl、FollowRecordServiceImpl、UserServiceImpl、PoolRuleServiceImpl

### 审计日志切面重构
- **将 PermissionAspect 从 `@Before` 改为 `@Around`**，以捕获方法执行结果、异常、耗时
- **登录/登出/注册接口不走 PermissionAspect**，需在 Controller/Service 中手动发送审计消息
- **提供 sys_audit_log 表完整 DDL**

### 消息契约定义
- **定义 7 个消息 DTO 的完整字段**：AnalyticsEventDto、AuditLogDto、NotificationDto、PermissionChangeEventDto、UserChangeEventDto、PoolRecycleTaskDto、AvatarUploadTaskDto
- **修正头像上传消息传递方式**：fileBase64 改为临时文件路径传递（与"消息体避免大对象"规范一致）

### Redis 缓存设计
- **定义 Redis key 命名规范**：统一前缀风格、TTL 策略、缓存失效策略
- **设计统计缓存 key**：`statistics:customer:overview`，TTL 30 分钟 + 事件驱动失效
- **设计权限缓存方案**：当前权限不在 Redis 中，需先设计缓存 key 和读取逻辑

### 数据库架构澄清
- **澄清数据库架构**：确认各服务是共用数据库还是独立数据库，决定场景5是否需要 sys_user_cache 表

### 场景1范围修正
- **SalesOrder 无增删改端点**，场景1的"订单增删改触发统计更新"调整为"仅客户和跟进记录触发统计更新"，或补充 SalesOrder CRUD 端点

## Impact

- **Affected specs**: `mq改造.md`（原方案文档）
- **Affected code**:
  - `crm-common/src/main/java/com/ccsu/crm/common/mq/RabbitMQConfig.java`（补强 ConfirmCallback、DLX）
  - `crm-common/src/main/java/com/ccsu/crm/common/mq/MqConstants.java`（新增 DLX 常量、路由键）
  - `crm-common/src/main/java/com/ccsu/crm/common/mq/MessageDto.java`（无改动，已满足）
  - `crm-common/src/main/java/com/ccsu/crm/common/aspect/PermissionAspect.java`（@Before → @Around）
  - `crm-common/src/main/java/com/ccsu/crm/common/config/RedisConfig.java`（补充 StringRedisTemplate）
  - `crm-customer/.../CustomerServiceImpl.java`（补 @Transactional）
  - `crm-customer/.../FollowRecordServiceImpl.java`（补 @Transactional）
  - `crm-customer/.../CustomerStatisticsServiceImpl.java`（改造为读缓存）
  - `crm-customer/.../PoolRuleServiceImpl.java`（补 @Transactional、分批化）
  - `crm-customer/.../CustomerApplication.java`（补 @EnableScheduling）
  - `crm-system/.../UserServiceImpl.java`（补 @Transactional、头像上传改造）
  - `crm-auth/.../AuthController.java`（手动发送审计消息）
  - `crm-auth/.../SysRoleService.java`（事务后发权限变更消息）

## ADDED Requirements

### Requirement: RabbitMQ 基础设施补强

系统 SHALL 为 RabbitTemplate 配置 ConfirmCallback 和 ReturnsCallback，使 publisher-confirm 和 publisher-returns 配置真正生效。

#### Scenario: 消息发送确认
- **WHEN** 生产者发送消息到 Exchange
- **THEN** ConfirmCallback 被调用，记录 ack=true（成功）或 ack=false（失败，含原因）
- **AND** 若消息无法路由到队列，ReturnsCallback 被调用，记录消息体和 replyCode

#### Scenario: 死信队列处理
- **WHEN** 消费者处理失败且重试次数耗尽
- **THEN** 消息被路由到对应死信队列
- **AND** 死信队列消息保留 7 天后自动过期

### Requirement: 事务边界与消息发送协调

系统 SHALL 为所有触发消息发送的增删改方法添加 `@Transactional(rollbackFor = Exception.class)` 注解，并使用 `@TransactionalEventListener(phase = AFTER_COMMIT)` 在事务提交后发送消息。

#### Scenario: 事务提交后发送消息
- **WHEN** 业务方法执行成功且事务提交
- **THEN** AFTER_COMMIT 阶段触发消息发送
- **AND** 若事务回滚，消息不发送

#### Scenario: 事务回滚不发送消息
- **WHEN** 业务方法抛出异常导致事务回滚
- **THEN** 消息不发送，避免脏消息

### Requirement: 审计日志切面重构

系统 SHALL 将 PermissionAspect 从 `@Before` 改为 `@Around`，以捕获方法执行结果、异常、耗时，并支持记录审计日志。

#### Scenario: 审计日志记录成功操作
- **WHEN** 带 `@RequiresPermission` 注解的方法执行成功
- **THEN** 切面记录 userId、username、action、module、method、params、ip、result=success、cost_time
- **AND** 异步发送审计消息到 `AUDIT_LOG_QUEUE`

#### Scenario: 审计日志记录失败操作
- **WHEN** 带 `@RequiresPermission` 注解的方法抛出异常
- **THEN** 切面记录 result=failure、exception message、cost_time
- **AND** 异常继续向上抛出，不影响原有逻辑

#### Scenario: 登录/登出/注册审计
- **WHEN** 用户调用登录/登出/注册接口
- **THEN** 在 Controller/Service 中手动发送审计消息（因这些接口无 @RequiresPermission）

### Requirement: 消息 DTO 契约定义

系统 SHALL 为每个场景定义完整的消息 DTO，字段类型明确，使用 Lombok 注解。

#### Scenario: AnalyticsEventDto
- **字段**: entityType(String, "customer"/"follow_record"/"sales_order")、entityId(Long)、action(String, "create"/"update"/"delete")、operatorId(Long)

#### Scenario: AuditLogDto
- **字段**: userId(Long)、username(String)、action(String)、module(String)、method(String)、params(String, JSON)、ip(String)、result(String, "success"/"failure")、costTime(Long, ms)、errorMsg(String)、createTime(LocalDateTime)

#### Scenario: NotificationDto
- **字段**: type(String, "email"/"sms"/"inbox")、userId(Long)、username(String)、email(String)、phone(String)、content(String)、template(String)

#### Scenario: PermissionChangeEventDto
- **字段**: userId(Long, 可空)、roleId(Long, 可空)、changeType(String, "role_permission"/"user_role")、operatorId(Long)

#### Scenario: UserChangeEventDto
- **字段**: userId(Long)、username(String)、nickname(String)、avatar(String)、phone(String)、email(String)、action(String, "create"/"update"/"delete")

#### Scenario: PoolRecycleTaskDto
- **字段**: ruleId(Long)、customerIds(List<Long>)、batchNo(Integer)、totalBatch(Integer)、deadline(LocalDateTime)、noFollowDays(Integer)

#### Scenario: AvatarUploadTaskDto
- **字段**: userId(Long)、tempFilePath(String, 临时文件路径)、fileName(String)、contentType(String)
- **说明**: 不使用 fileBase64，改为先存临时文件，消息传递路径

### Requirement: Redis 缓存设计

系统 SHALL 定义统一的 Redis key 命名规范，并设计统计缓存和权限缓存方案。

#### Scenario: Redis key 命名规范
- **格式**: `{业务域}:{实体}:{标识}`，使用冒号分隔
- **示例**: `statistics:customer:overview`、`permission:user:{userId}`、`permission:role:{roleId}`、`user:cache:{userId}`

#### Scenario: 统计缓存策略
- **WHEN** 客户/跟进记录增删改
- **THEN** 发送 analytics 事件，消费者清除 `statistics:customer:overview` 缓存
- **AND** 下次查询时重新计算并回填缓存，TTL 30 分钟

#### Scenario: 权限缓存策略
- **WHEN** 用户登录或权限查询
- **THEN** 从 Redis 读取权限，key 为 `permission:user:{userId}`，TTL 2 小时
- **AND** 缓存未命中时从 DB 查询并回填

### Requirement: 数据库 DDL 规范

系统 SHALL 为新增表提供符合数据库规范的完整 DDL（字段类型、注释、索引、ENGINE=InnoDB、CHARSET=utf8mb4）。

#### Scenario: sys_audit_log 表
```sql
CREATE TABLE sys_audit_log (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  user_id BIGINT COMMENT '操作用户ID',
  username VARCHAR(64) COMMENT '操作用户名',
  action VARCHAR(64) NOT NULL COMMENT '操作动作',
  module VARCHAR(64) COMMENT '功能模块',
  method VARCHAR(128) COMMENT '请求方法',
  params TEXT COMMENT '请求参数(JSON)',
  ip VARCHAR(64) COMMENT '客户端IP',
  result VARCHAR(16) NOT NULL COMMENT '操作结果(success/failure)',
  cost_time BIGINT COMMENT '耗时(ms)',
  error_msg TEXT COMMENT '错误信息',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (id),
  KEY idx_user_id (user_id),
  KEY idx_create_time (create_time),
  KEY idx_module_action (module, action)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审计日志表';
```

### Requirement: 头像上传消息传递方式修正

系统 SHALL 修正头像上传的消息传递方式，不使用 fileBase64，改为临时文件路径传递。

#### Scenario: 头像上传异步化
- **WHEN** 用户上传头像
- **THEN** 先将 MultipartFile 保存为临时文件（如 `/tmp/avatar/{uuid}.{suffix}`）
- **AND** 保存用户信息（avatar 字段暂空）
- **AND** 发送消息携带 tempFilePath、fileName、contentType
- **AND** 消费者读取临时文件上传 OSS，回写 avatar 字段，删除临时文件

## MODIFIED Requirements

### Requirement: 场景1统计触发范围修正

原方案：客户/跟进/订单增删改时发送 analytics 事件
修正为：客户/跟进记录增删改时发送 analytics 事件（SalesOrder 无增删改端点，暂不纳入）

### Requirement: 场景5数据库架构依赖

原方案：在 crm-customer 新建 sys_user_cache 表
修正为：需先澄清数据库架构
- 若各服务共用数据库：场景5无必要，可直接跨表查询
- 若各服务独立数据库：按原方案建 sys_user_cache 表

## REMOVED Requirements

### Requirement: Token 黑名单引入 MQ
**Reason**: 现有 Redis 方案已足够高效，引入 MQ 增加复杂度无收益
**Migration**: 保持现有 Redis 黑名单方案不变
