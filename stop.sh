#!/bin/bash

# CRM系统一键停止脚本

echo "=== CRM系统停止脚本 ==="
echo ""

# 停止服务
stop_service() {
    local name=$1
    local pid_file="logs/$name.pid"

    if [ -f "$pid_file" ]; then
        local pid=$(cat "$pid_file")
        if ps -p $pid > /dev/null 2>&1; then
            echo "停止 $name (PID: $pid)..."
            kill $pid
            rm "$pid_file"
        else
            echo "$name 未运行"
            rm "$pid_file"
        fi
    else
        echo "$name 未运行"
    fi
}

stop_service "crm-gateway"
stop_service "crm-customer"
stop_service "crm-system"
stop_service "crm-auth"

echo ""
echo "=== 所有服务已停止 ==="
