---
name: "spring-cloud-nacos-debug"
description: "Diagnoses and fixes Spring Cloud + Nacos microservice startup failures (timeout, config missing, dependency conflict). Invoke when Spring Cloud service fails to start or times out with Nacos."
---

# Spring Cloud Nacos Startup Debug

This skill provides a systematic approach to diagnose and fix Spring Cloud microservice startup failures related to Nacos.

## Diagnosis Flowchart

When a Spring Cloud service fails to start or times out, follow these steps **in order**:

### Step 1: Check Nacos Connectivity (gRPC Port)

**Symptom**: Service startup timeout, log shows `Server check fail, please check server localhost, port 9848 is available`

**Root Cause**: Nacos 2.x uses gRPC for client communication. Besides HTTP port 8848, it also requires:
- **9848**: Client gRPC port (config center + service discovery)
- **9849**: Server internal gRPC port

**Diagnosis**:
```bash
# Check if gRPC port is reachable
nc -z localhost 9848 && echo "reachable" || echo "NOT reachable"
```

**Fix**:
- If Nacos runs in Docker, ensure port mapping includes `-p 9848:9848 -p 9849:9849`
- If Nacos runs directly, check firewall and startup logs for gRPC binding errors
- Health check scripts should verify BOTH 8848 (HTTP) and 9848 (gRPC), not just 8848

### Step 2: Check Nacos Config Loading

**Symptom**: `Failed to configure a DataSource: 'url' attribute is not specified` or `Could not resolve placeholder 'xxx'`

**Root Cause**: Service bootstrap.yml missing shared-config references, or Nacos config incomplete

**Diagnosis**:
1. Check bootstrap.yml has `shared-configs` for shared configs (e.g., common-db.yml, common-rabbitmq.yml)
2. Verify Nacos config content via API:
```bash
curl -s "http://localhost:8848/nacos/v1/cs/configs?dataId=common-db.yml&group=DEFAULT_GROUP&tenant=<namespace-id>"
```
3. Ensure config has ALL required fields (e.g., datasource needs url, username, password, driver-class-name)

**Common Mistakes**:
- bootstrap.yml missing `shared-configs` section
- Nacos config only has `url` but missing `username`/`password`
- namespace field must use **ID (UUID)**, not display name

### Step 3: Check Dependency Conflicts (Gateway + MVC)

**Symptom**: `Spring MVC found on classpath, which is incompatible with Spring Cloud Gateway`

**Root Cause**: Gateway is based on WebFlux (reactive), having Spring MVC on classpath causes conflict. Usually caused by:
1. Parent pom `<dependencies>` directly declaring `spring-boot-starter-web` (all children inherit)
2. Common module depending on `spring-boot-starter-web`, Gateway depends on common module

**Diagnosis**:
```bash
# Check which dependency brings in spring-boot-starter-web
mvn dependency:tree -pl <module> -Dincludes=org.springframework.boot:spring-boot-starter-web
```

**Fix**:
1. Move business-specific dependencies from parent pom `<dependencies>` to `<dependencyManagement>`
2. In Gateway pom, exclude web-related dependencies from common module:
```xml
<dependency>
    <groupId>com.ccsu</groupId>
    <artifactId>crm-common</artifactId>
    <exclusions>
        <exclusion>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </exclusion>
        <exclusion>
            <groupId>com.baomidou</groupId>
            <artifactId>mybatis-plus-spring-boot3-starter</artifactId>
        </exclusion>
        <exclusion>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-amqp</artifactId>
        </exclusion>
        <exclusion>
            <groupId>org.springdoc</groupId>
            <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
        </exclusion>
    </exclusions>
</dependency>
```

### Step 4: Verify After Fix

After fixing, rebuild and test each module individually:
```bash
mvn clean package -DskipTests
java -jar <module>/target/*.jar > logs/<module>-test.log 2>&1
```

Check log for `Started XxxApplication in X.XXX seconds` to confirm success.

## Key Principles

1. **Nacos 2.x requires 3 ports**: 8848 (HTTP), 9848 (client gRPC), 9849 (server gRPC)
2. **namespace uses ID not name**: Nacos namespace field requires UUID, not display name like "crm-dev"
3. **Parent pom best practice**: Put shared dependencies in `<dependencyManagement>`, let children declare what they need
4. **Gateway must not have MVC**: Exclude all web/servlet dependencies from Gateway's classpath
5. **Each module's failure is independent**: Fixing one module's issue doesn't fix others; diagnose each separately
