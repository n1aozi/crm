# 智能CRM办公系统接口文档

**文档版本**：v1\.0
**开发框架**：Spring Boot 3\.5\.15
**接口规范**：RESTful API
**数据格式**：JSON
**认证方式**：JWT Token
**更新时间**：2026\-06\-09
**适用范围**：后端开发、前端开发、测试人员

---

## 一、统一接口规范

### 1\.1 请求基础路径

系统统一基础访问地址：**http://localhost:8080**

全局接口完整路径规则：**http://localhost:8080/api/v1/模块名/资源名**，严格遵循RESTful设计风格

### 1\.2 HTTP 方法语义

|方法|操作类型|说明|
|---|---|---|
|GET|查询|获取资源列表或单个资源详情|
|POST|创建|新增资源|
|PUT|全量更新|完整更新资源所有字段|
|PATCH|部分更新|仅更新指定字段|
|DELETE|删除|删除资源|

### 1\.3 统一响应格式

所有接口返回标准 JSON 结构：

```json
{
  "code": 200,
  "message": "success",
  "data": {},
  "timestamp": 1717920000000
}
```

|字段|类型|说明|
|---|---|---|
|code|Integer|业务状态码：200 = 成功，4xx = 客户端错误，5xx = 服务端错误|
|message|String|响应描述，成功为 "success"，失败为具体错误信息|
|data|Object|业务数据，分页查询时包含`total`\(总条数\) 和`records`\(当前页数据列表\)|
|timestamp|Long|响应时间戳（毫秒）|

### 1\.4 认证机制

- 登录成功后后端签发`Access Token`和`Refresh Token`

- 所有需要认证的接口，请求头必须携带：`Authorization: Bearer {token}`

- Token 有效期：Access Token 2 小时，Refresh Token 7 天

- Token 过期后，使用 Refresh Token 调用刷新接口获取新 Token

### 1\.5 通用错误码

|错误码|说明|
|---|---|
|200|请求成功|
|400|请求参数错误|
|401|未认证或 Token 已过期|
|403|权限不足|
|404|请求资源不存在|
|405|请求方法不支持|
|500|服务器内部错误|
|4001|客户名称已存在|
|4002|商机状态不可变更|
|4003|订单已支付无法修改|
|4004|工单已关闭无法处理|

---

## 二、认证授权模块

### 2\.1 用户登录

- **接口名称**：用户账号密码登录

- **请求方式**：POST

- **接口地址**：`http://localhost:8080/``SysUser``/auth/login`

- **请求体**：

```json
{
  "username": "admin",
  "password": "123456"
}
```

- **响应示例**：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "expiresIn": 7200,
    "userInfo": {
      "id": 1,
      "username": "admin",
      "nickname": "系统管理员",
      "roles": ["admin"]
    }
  },
  "timestamp": 1717920000000
}
```

### 2\.2 刷新 Token

- **接口名称**：刷新访问令牌

- **请求方式**：POST

- **接口地址**：`http://localhost:8080/api/v1/auth/refresh`

- **请求体**：

```json
{
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

- **响应示例**：同登录接口（仅返回新的 accessToken 和 expiresIn）

### 2\.3 用户登出

- **接口名称**：用户登出

- **请求方式**：POST

- **接口地址**：`http://localhost:8080/api/v1/auth/logout`

- **请求头**：`Authorization: Bearer {token}`

- **响应示例**：

```json
{
  "code": 200,
  "message": "登出成功",
  "data": null,
  "timestamp": 1717920000000
}
```

---

## 三、客户管理模块

### 3\.1 获取客户列表

- **接口名称**：分页查询客户列表

- **请求方式**：GET

- **接口地址**：`http://localhost:8080/api/v1/customer/customers`

- **请求头**：`Authorization: Bearer {token}`

- **查询参数**：
\| 参数名   \| 类型    \| 必选 \| 说明                     \|
\|\-\-\-\-\-\-\-\-\-\-\|\-\-\-\-\-\-\-\-\-\|\-\-\-\-\-\-\|\-\-\-\-\-\-\-\-\-\-\-\-\-\-\-\-\-\-\-\-\-\-\-\-\-\-\|
\| page     \| Integer \| 是   \| 页码，默认 1              \|
\| size     \| Integer \| 是   \| 每页条数，默认 20         \|
\| name     \| String  \| 否   \| 客户名称（模糊查询）     \|
\| industry \| String  \| 否   \| 所属行业                 \|
\| level    \| Integer \| 否   \| 客户等级 \(1\-5\)            \|
\| status   \| Integer \| 否   \| 状态：0 = 无效，1 = 有效，2 = 公海 \|

- **响应示例**：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "total": 120,
    "records": [
      {
        "id": 1,
        "customerName": "湖南优极限科技有限公司",
        "industry": "软件和信息技术服务业",
        "source": "官网咨询",
        "level": 5,
        "region": "湖南省长沙市",
        "ownerName": "张三",
        "status": 1,
        "score": 95,
        "createdAt": "2026-05-01 10:00:00"
      }
    ]
  },
  "timestamp": 1717920000000
}
```

### 3\.2 新增客户

- **接口名称**：创建新客户

- **请求方式**：POST

- **接口地址**：`http://localhost:8080/api/v1/customer/customers`

- **请求头**：`Authorization: Bearer {token}`

- **请求体**：

```json
{
  "customerName": "长沙学院",
  "industry": "教育",
  "source": "校企合作",
  "level": 4,
  "region": "湖南省长沙市开福区",
  "contactName": "李四",
  "phone": "13800138000",
  "email": "lisi@ccsu.edu.cn"
}
```

- **响应示例**：返回创建成功的客户 ID

### 3\.3 获取客户详情

- **接口名称**：根据 ID 查询客户详情

- **请求方式**：GET

- **接口地址**：`http://localhost:8080/api/v1http://localhost:8080/api/v1``/customer/customers/{id}`

- **路径参数**：id = 客户 ID

- **响应示例**：返回客户完整信息及关联联系人、跟进记录

### 3\.4 公海池客户认领

- **接口名称**：认领公海池客户

- **请求方式**：POST

- **接口地址**：`http://localhost:8080/api/v1``/customer/public/{id}/claim`

- **路径参数**：id = 公海客户 ID

- **权限要求**：销售角色

---

## 四、商机管理模块

### 4\.1 创建商机

- **接口名称**：基于客户创建商机

- **请求方式**：POST

- **接口地址**：`http://localhost:8080/api/v1``/opportunity/opportunities`

- **请求体**：

```json
{
  "customerId": 1,
  "opportunityName": "智能办公系统采购项目",
  "amount": 50000.00,
  "stage": 1,
  "probability": 30,
  "expectedDate": "2026-07-15",
  "remark": "客户初步意向明确"
}
```

- **商机阶段说明**：1 = 初步接触，2 = 需求确认，3 = 方案报价，4 = 商务谈判，5 = 赢单，6 = 输单

### 4\.2 更新商机阶段

- **接口名称**：推进商机阶段

- **请求方式**：PATCH

- **接口地址**：`http://localhost:8080/api/v1http://localhost:8080/api/v1``/opportunity/opportunities/{id}/stage`

- **请求体**：

```json
{
  "stage": 3,
  "probability": 70,
  "remark": "已提交方案，客户反馈良好"
}
```

### 4\.3 商机赢单

- **接口名称**：标记商机赢单

- **请求方式**：POST

- **接口地址**：`http://localhost:8080/api/v1http://localhost:8080/api/v1``/opportunity/opportunities/{id}/win`

- **请求体**：

```json
{
  "dealAmount": 48000.00,
  "remark": "最终成交价4.8万，签订合同"
}
```

---

## 五、订单管理模块

### 5\.1 创建订单

- **接口名称**：基于合同创建订单

- **请求方式**：POST

- **接口地址**：`http://localhost:8080/api/v1/order/orders`

- **请求体**：

```json
{
  "customerId": 1,
  "contractId": 1,
  "orderNo": "ORD20260609001",
  "amount": 48000.00,
  "paymentMethod": "银行转账",
  "remark": "分两期支付"
}
```

### 5\.2 更新订单状态

- **接口名称**：更新订单支付 / 发货状态

- **请求方式**：PATCH

- **接口地址**：`http://localhost:8080/api/v1http://localhost:8080/api/v1``/order/orders/{id}/status`

- **请求体**：

```json
{
  "status": 1,
  "payTime": "2026-06-09 15:00:00",
  "remark": "已收到首付款"
}
```

- **订单状态说明**：0 = 待支付，1 = 已支付，2 = 已发货，3 = 已完成，4 = 已取消

---

## 六、AI 助手模块（核心特色）

### 6\.1 客户信息智能录入

- **接口名称**：上传文件自动提取客户信息

- **请求方式**：POST

- **接口地址**：`http://localhost:8080/api/v1/ai/customer/extract`

- **请求头**：`Content-Type: multipart/form-data`

- **请求参数**：
\| 参数名 \| 类型 \| 必选 \| 说明 \|
\|\-\-\-\-\-\-\-\-\|\-\-\-\-\-\-\|\-\-\-\-\-\-\|\-\-\-\-\-\-\|
\| file \| File \| 是 \| 支持图片 \(PDF/JPG/PNG\)，如名片、营业执照、合同 \|

- **响应示例**：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "customerName": "湖南大汉集团",
    "industry": "钢铁贸易",
    "contactName": "王五",
    "phone": "13900139000",
    "email": "wangwu@dahan.com",
    "address": "湖南省长沙市芙蓉区",
    "tags": ["制造业", "大客户", "高意向"]
  },
  "timestamp": 1717920000000
}
```

### 6\.2 生成销售跟进话术

- **接口名称**：根据客户信息生成跟进话术

- **请求方式**：POST

- **接口地址**：`http://localhost:8080/api/v1/ai/sales/script`

- **请求体**：

```json
{
  "customerId": 1,
  "stage": 2,
  "history": "客户表示需要了解系统的数据分析功能",
  "channel": "wechat"
}
```

- **channel 说明**：wechat = 微信，phone = 电话，email = 邮件

### 6\.3 智能客服问答

- **接口名称**：AI 智能客服回复

- **请求方式**：POST

- **接口地址**：`http://localhost:8080/api/v1/ai/service/chat`

- **请求体**：

```json
{
  "question": "我的订单什么时候发货？",
  "customerId": 1,
  "orderNo": "ORD20260609001"
}
```

---

## 七、数据分析模块

### 7\.1 销售漏斗统计

- **接口名称**：获取销售漏斗数据

- **请求方式**：GET

- **接口地址**：`http://localhost:8080/api/v1/analytics/funnel`

- **查询参数**：
\| 参数名 \| 类型 \| 必选 \| 说明 \|
\|\-\-\-\-\-\-\-\-\|\-\-\-\-\-\-\|\-\-\-\-\-\-\|\-\-\-\-\-\-\|
\| startTime \| String \| 是 \| 开始时间，格式：yyyy\-MM\-dd \|
\| endTime \| String \| 是 \| 结束时间，格式：yyyy\-MM\-dd \|

- **响应示例**：

```json
{
  "code": 200,
  "message": "success",
  "data": [
    {"stage": "线索", "count": 200, "rate": 100},
    {"stage": "有效线索", "count": 120, "rate": 60},
    {"stage": "商机", "count": 60, "rate": 30},
    {"stage": "成交", "count": 24, "rate": 12}
  ],
  "timestamp": 1717920000000
}
```

---

## 八、系统管理模块

### 8\.1 用户列表查询

- **接口名称**：分页查询系统用户

- **请求方式**：GET

- **接口地址**：`http://localhost:8080/api/v1/system/users`

- **权限要求**：管理员角色

### 8\.2 角色权限分配

- **接口名称**：为用户分配角色

- **请求方式**：POST

- **接口地址**：`http://localhost:8080/api/v1http://localhost:8080/api/v1``/system/users/{id}/roles`

- **请求体**：

```json
{
  "roleIds": [2, 3]
}
```

---

## 九、文件管理模块

### 9\.1 文件上传

- **接口名称**：通用文件上传

- **请求方式**：POST

- **接口地址**：`http://localhost:8080/api/v1/file/upload`

- **请求头**：`Content-Type: multipart/form-data`

- **响应示例**：返回文件 URL 和文件 ID

---

## 十、接口调用说明

1. 所有接口请求参数必须进行合法性校验，必填参数缺失将返回 400 错误

2. 分页查询接口默认最大每页条数为 100，超过将自动限制为 100

3. 涉及数据修改的接口均开启事务，操作失败将自动回滚

4. 接口响应时间超过 3 秒视为超时，前端需进行超时处理

5. 生产环境所有接口必须通过 HTTPS 协议访问

需要我补充**工单管理**和**营销管理**模块的完整接口，或者为每个接口添加**错误场景说明**和**测试用例**吗？

> （注：文档部分内容可能由 AI 生成）
