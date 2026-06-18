# Nacos Redis配置上传说明

## 配置文件位置
`/Users/hellowolrd/javaworkspace/crm/nacos-config/common-redis.yml`

## 上传步骤

### 1. 访问Nacos控制台
打开浏览器访问：http://localhost:8848/nacos

### 2. 切换命名空间
- 点击左侧菜单"命名空间"
- 找到命名空间ID：`2384cdb1-6655-4069-a469-2c21fd6eb8df`
- 点击"切换"按钮，切换到该命名空间

### 3. 创建配置
1. 点击左侧菜单"配置管理" → "配置列表"
2. 点击右上角"+"按钮创建配置
3. 填写配置信息：
   - **Data ID**: `common-redis.yml`
   - **Group**: `DEFAULT_GROUP`
   - **配置格式**: `YAML`
   - **配置内容**: 复制以下内容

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

4. 点击"发布"按钮

## 配置说明

### Redis连接参数
- `host`: Redis服务器地址（默认：localhost）
- `port`: Redis服务器端口（默认：6379）
- `password`: Redis密码（如果没有设置密码，留空即可）
- `database`: Redis数据库索引（默认：0）
- `timeout`: 连接超时时间（默认：3000ms）

### 连接池配置
- `max-active`: 连接池最大连接数（默认：8）
- `max-wait`: 连接池最大阻塞等待时间（默认：-1ms，表示无限制）
- `max-idle`: 连接池最大空闲连接数（默认：8）
- `min-idle`: 连接池最小空闲连接数（默认：0）

## 验证配置

### 1. 检查配置是否生效
启动任意服务（如crm-auth），查看日志是否有以下信息：
```
Located property source: [BootstrapPropertySource {name='bootstrapProperties-common-redis.yml,DEFAULT_GROUP'}]
```

### 2. 测试Redis连接
可以使用Redis客户端工具（如RedisInsight、Another Redis Desktop Manager）连接Redis服务器，验证连接是否正常。

## 注意事项

1. **确保Redis服务已启动**
   ```bash
   # 检查Redis是否运行
   redis-cli ping
   # 应该返回：PONG
   ```

2. **如果Redis设置了密码**
   需要在配置中添加密码：
   ```yaml
   spring:
     data:
       redis:
         password: your_redis_password
   ```

3. **如果Redis运行在Docker中**
   需要确保：
   - Redis容器已启动
   - 端口映射正确（6379:6379）
   - 防火墙允许访问

4. **生产环境配置**
   建议修改以下参数：
   - `host`: 生产环境Redis服务器地址
   - `password`: 设置强密码
   - `max-active`: 根据并发量调整
   - `timeout`: 根据网络情况调整

## 已更新的服务

以下服务的bootstrap.yml已添加common-redis.yml引用：
- ✅ crm-auth
- ✅ crm-gateway
- ✅ crm-system
- ✅ crm-customer

## 下一步

配置上传完成后，重启所有服务即可生效。
