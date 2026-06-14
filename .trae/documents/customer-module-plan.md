# CRM Customer 模块开发计划

## 一、Summary

为 `crm-customer` 模块实现完整的客户管理后端接口，涵盖 6 张数据表的基础 CRUD + 核心业务操作，并通过 OpenFeign 联动 `crm-system` 模块返回负责人详情。

---

## 二、Current State Analysis

- `crm-customer` 目前为空壳，仅包含 `CustomerApplication.java` 启动类。
- 数据库已设计 6 张表：`customer`、`customer_contact`、`follow_record`、`customer_tag`、`customer_profile`、`pool_rule`，且已填充示例数据。
- `crm-system` 已提供用户管理接口（`/sysUsers/**`），可作为 Feign 调用目标。
- `crm-gateway` 尚未配置 `crm-customer` 的路由。
- 项目统一使用：MyBatis-Plus + Swagger/OpenAPI 3 + Nacos +统一 Result 返回。

---

## 三、Proposed Changes

### 3.1 新增文件清单（crm-customer 模块）

#### 配置类
| 文件路径 | 说明 |
|---------|------|
| `crm-customer/src/main/resources/application.yml` | 端口 8084 |
| `crm-customer/src/main/java/.../config/MybatisPlusConfig.java` | 分页插件 + 自动填充 |
| `crm-customer/src/main/java/.../config/MyMetaObjectHandler.java` | create_time/update_time 自动填充 |

#### Feign 调用
| 文件路径 | 说明 |
|---------|------|
| `crm-customer/src/main/java/.../feign/SystemUserFeignClient.java` | 调用 `crm-system` 查询用户信息 |
| `crm-customer/src/main/java/.../feign/dto/SysUserDTO.java` | 用户信息的 DTO（脱敏，不含密码） |

#### 实体类（Entity）
| 文件路径 | 对应表 |
|---------|--------|
| `.../entity/Customer.java` | customer |
| `.../entity/CustomerContact.java` | customer_contact |
| `.../entity/FollowRecord.java` | follow_record |
| `.../entity/CustomerTag.java` | customer_tag |
| `.../entity/CustomerProfile.java` | customer_profile |
| `.../entity/PoolRule.java` | pool_rule |

#### Mapper
| 文件路径 | 说明 |
|---------|------|
| `.../mapper/CustomerMapper.java` | 继承 BaseMapper |
| `.../mapper/CustomerContactMapper.java` | 继承 BaseMapper |
| `.../mapper/FollowRecordMapper.java` | 继承 BaseMapper |
| `.../mapper/CustomerTagMapper.java` | 继承 BaseMapper |
| `.../mapper/CustomerProfileMapper.java` | 继承 BaseMapper |
| `.../mapper/PoolRuleMapper.java` | 继承 BaseMapper |

#### Service 接口 + 实现
| 接口 | 实现类 | 说明 |
|------|--------|------|
| `CustomerService` | `CustomerServiceImpl` | 客户核心业务 |
| `CustomerContactService` | `CustomerContactServiceImpl` | 联系人管理 |
| `FollowRecordService` | `FollowRecordServiceImpl` | 跟进记录 |
| `CustomerTagService` | `CustomerTagServiceImpl` | 客户标签 |
| `CustomerProfileService` | `CustomerProfileServiceImpl` | 客户画像 |
| `PoolRuleService` | `PoolRuleServiceImpl` | 公海池规则 |

#### Controller
| 文件路径 | 基础路径 | 说明 |
|---------|---------|------|
| `.../controller/CustomerController.java` | `/customers` | 客户主接口 |
| `.../controller/CustomerContactController.java` | `/contacts` | 联系人接口 |
| `.../controller/FollowRecordController.java` | `/follow-records` | 跟进记录接口 |
| `.../controller/CustomerTagController.java` | `/customer-tags` | 标签接口 |
| `.../controller/CustomerProfileController.java` | `/customer-profiles` | 画像接口 |
| `.../controller/PoolRuleController.java` | `/pool-rules` | 公海规则接口 |

### 3.2 修改文件清单

| 文件路径 | 修改内容 |
|---------|---------|
| `crm-gateway/src/main/resources/application.yml` | 增加 `crm-customer` 路由：`- Path=/api/customers/**, /api/contacts/**, /api/follow-records/**, /api/customer-tags/**, /api/customer-profiles/**, /api/pool-rules/**` |
| `crm-customer/src/main/java/.../CustomerApplication.java` | 添加 `@EnableFeignClients` 注解 |

---

## 四、接口详细设计

### 4.1 CustomerController (`/api/customers`)

> 前置说明：网关统一加 `/api` 前缀，模块内部 Controller 使用 `/customers` 作为根路径。

| 方法 | 路径 | 说明 | 请求参数/Body |
|------|------|------|--------------|
| GET | `/customers/page` | 分页查询客户列表 | `current`, `size`, `customerName`, `industry`, `source`, `level`, `region`, `status`, `ownerId` |
| GET | `/customers/{id}` | 查询客户详情 | Path: `id`；返回：客户信息 + 负责人详情 + 联系人列表 + 标签列表 |
| POST | `/customers` | 新增客户 | `@RequestBody Customer customer` |
| PUT | `/customers/{id}` | 更新客户 | Path: `id` + `@RequestBody Customer customer` |
| DELETE | `/customers/{id}` | 删除客户（逻辑删除） | Path: `id` |
| POST | `/customers/{id}/assign` | 分配负责人 | Path: `id` + Query: `ownerId` |
| POST | `/customers/{id}/transfer` | 转让客户 | Path: `id` + Query: `newOwnerId` |
| POST | `/customers/{id}/to-pool` | 放入公海池 | Path: `id`；自动清空 `owner_id`，设置 `status=2`，记录 `into_pool_time` |
| POST | `/customers/claim` | 领取公海客户 | Query: `customerId`, `ownerId`；设置 `status=1`，绑定负责人 |
| GET | `/customers/pool/page` | 分页查询公海池客户 | `current`, `size`, 其他筛选条件 |

**查询客户详情返回值示例（VO）**：
```json
{
  "code": 200,
  "data": {
    "id": 1,
    "customerName": "湖南优极限科技有限公司",
    "industry": "软件和信息技术服务业",
    ...,
    "owner": {
      "id": 2,
      "realName": "张三",
      "phone": "13800138000"
    },
    "contacts": [...],
    "tags": ["大客户", "高意向", "制造业"]
  }
}
```

### 4.2 CustomerContactController (`/api/contacts`)

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/contacts/customer/{customerId}` | 查询某客户的所有联系人 |
| POST | `/contacts` | 新增联系人 |
| PUT | `/contacts/{id}` | 更新联系人 |
| DELETE | `/contacts/{id}` | 删除联系人 |
| POST | `/contacts/{id}/set-primary` | 设为主联系人（需将同客户其他联系人 `is_primary` 置 0） |

### 4.3 FollowRecordController (`/api/follow-records`)

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/follow-records/customer/{customerId}` | 查询某客户的跟进记录（按时间倒序） |
| GET | `/follow-records/pending` | 查询当前登录用户的待跟进记录（`next_follow_time <= now`） |
| POST | `/follow-records` | 新增跟进记录 |
| PUT | `/follow-records/{id}` | 更新跟进记录 |
| DELETE | `/follow-records/{id}` | 删除跟进记录 |

### 4.4 CustomerTagController (`/api/customer-tags`)

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/customer-tags/customer/{customerId}` | 查询客户标签列表 |
| POST | `/customer-tags/batch` | 批量为客户打标签（Body: `customerId` + `tagNames[]`） |
| DELETE | `/customer-tags/batch` | 批量删除标签（Body: `customerId` + `tagNames[]`） |

### 4.5 CustomerProfileController (`/api/customer-profiles`)

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/customer-profiles/{customerId}` | 查询客户画像 |
| POST | `/customer-profiles` | 新增或更新画像（`customer_id` 唯一，存在则更新） |

### 4.6 PoolRuleController (`/api/pool-rules`)

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/pool-rules` | 查询所有规则 |
| GET | `/pool-rules/{id}` | 查询单个规则 |
| POST | `/pool-rules` | 新增规则 |
| PUT | `/pool-rules/{id}` | 更新规则 |
| DELETE | `/pool-rules/{id}` | 删除规则 |
| POST | `/pool-rules/execute` | 手动执行公海回收（根据启用规则扫描客户，未跟进超期则回收） |

---

## 五、Feign 联动设计

`SystemUserFeignClient` 调用 `crm-system` 的接口获取用户信息。

**需要确认 `crm-system` 提供的接口**：
- 目前 `crm-system` 有 `GET /sysUsers/get/{id}` 和 `GET /sysUsers`。
- 建议复用 `GET /sysUsers/get/{id}` 查询单个用户，或批量查询接口（如有）。

**实现方式**：
- FeignClient 定义 `getUserById(Long id)` 调用 `crm-system`。
- CustomerService 查询客户列表/详情时，循环调用 Feign 填充 `ownerName`、`ownerPhone`。
- 注意：查询列表时避免 N+1 问题，如需批量查询，可后续优化为批量接口。

---

## 六、技术实现要点

1. **逻辑删除**：所有实体表统一使用 `@TableLogic` 注解，字段名 `deleted`。
2. **自动填充**：`create_time` / `update_time` 通过 `MyMetaObjectHandler` 自动填充。
3. **分页**：统一使用 MyBatis-Plus 的 `Page` + `IPage`。
4. **Swagger**：所有 Controller 添加 `@Tag`、方法添加 `@Operation`、参数添加 `@Parameter`。
5. **文件头注释**：按项目规则，每个 Java 文件开头添加 `@author` + `@description` 注释。
6. **模块启动类**：`CustomerApplication` 添加 `@EnableFeignClients` 以启用 Feign。

---

## 七、Assumptions & Decisions

- 假设 `crm-system` 的 `GET /sysUsers/get/{id}` 接口可用，作为 Feign 调用目标。
- 客户列表查询暂不实现批量用户查询优化（如有性能需求后续迭代）。
- 公海回收规则的手动执行不绑定定时任务，仅提供手动触发接口。
- 权限控制（如只能看自己的客户）不在本次范围内，由后续认证完善后补充。

---

## 八、Verification Steps

1. 启动 Nacos，确认 `crm-customer` 服务注册成功。
2. 通过 Gateway 调用接口（如 `GET http://localhost:8080/api/customers/page`），验证路由转发正常。
3. 使用 Swagger UI（`http://localhost:8084/swagger-ui.html`）检查所有接口文档是否生成正确。
4. 测试客户详情接口，确认 Feign 调用 `crm-system` 后负责人姓名正常返回。
5. 测试分配/转让/放入公海/领取等核心业务流程，确认状态流转正确。
