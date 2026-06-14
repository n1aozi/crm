#!/bin/bash

# CRM系统一键启动脚本

echo "=== CRM系统启动脚本 ==="
echo ""

# 检查Nacos是否运行
check_nacos() {
    curl -s http://localhost:8848/nacos/v1/console/health/liveness > /dev/null 2>&1
    return $?
}

# 等待服务启动
wait_for_service() {
    local port=$1
    local name=$2
    local max_wait=60
    local count=0

    echo "等待 $name 启动..."
    while ! curl -s http://localhost:$port/actuator/health > /dev/null 2>&1; do
        sleep 2
        count=$((count + 2))
        if [ $count -ge $max_wait ]; then
            echo "警告: $name 启动超时"
            return 1
        fi
    done
    echo "$name 启动成功"
    return 0
}

# 检查Nacos
echo "检查Nacos服务..."
if ! check_nacos; then
    echo "错误: Nacos未运行，请先启动Nacos"
    echo "启动命令: sh startup.sh -m standalone"
    exit 1
fi
echo "Nacos已运行"
echo ""

# 编译项目
echo "编译项目..."
cd /Users/hellowolrd/javaworkspace/crm
mvn clean package -DskipTests -q
if [ $? -ne 0 ]; then
    echo "编译失败"
    exit 1
fi
echo "编译完成"
echo ""

# 启动crm-auth
echo "启动 crm-auth..."
nohup java -jar crm-auth/target/*.jar > /dev/null 2>&1 &
echo $! > logs/crm-auth.pid
wait_for_service 8081 "crm-auth"

# 启动crm-system
echo "启动 crm-system..."
nohup java -jar crm-system/target/*.jar > /dev/null 2>&1 &
echo $! > logs/crm-system.pid
wait_for_service 8083 "crm-system"

# 启动crm-customer
echo "启动 crm-customer..."
nohup java -jar crm-customer/target/*.jar > /dev/null 2>&1 &
echo $! > logs/crm-customer.pid
wait_for_service 8084 "crm-customer"

# 启动crm-gateway
echo "启动 crm-gateway..."
nohup java -jar crm-gateway/target/*.jar > /dev/null 2>&1 &
echo $! > logs/crm-gateway.pid
wait_for_service 8080 "crm-gateway"

echo ""
echo "=== 所有服务启动完成 ==="
echo "Gateway: http://localhost:8080"
echo "Swagger: http://localhost:8080/swagger-ui.html"
echo ""
echo "日志目录: logs/"
echo "停止脚本: ./stop.sh"
