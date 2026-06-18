#!/bin/bash

# CRM系统一键停止脚本

echo "=== CRM系统停止脚本 ==="
echo ""

# 停止服务
stop_service() {
    local name=$1
    local pid_file="logs/$name.pid"
    local pid=""

    # 优先使用 PID 文件
    if [ -f "$pid_file" ]; then
        pid=$(cat "$pid_file")
    fi

    # PID 文件失效时，通过 jar 路径查找孤儿进程
    if [ -z "$pid" ] || ! ps -p $pid > /dev/null 2>&1; then
        pid=$(pgrep -f "$name/target/$name-.*\.jar" | head -n 1)
    fi

    if [ -n "$pid" ] && ps -p $pid > /dev/null 2>&1; then
        echo "停止 $name (PID: $pid)..."
        kill $pid
        # 等待进程退出，最多等10秒
        local count=0
        while ps -p $pid > /dev/null 2>&1; do
            sleep 1
            count=$((count + 1))
            if [ $count -ge 10 ]; then
                echo "$name 未响应，强制终止..."
                kill -9 $pid
                sleep 1
                break
            fi
        done
        echo "$name 已停止"
    else
        echo "$name 未运行"
    fi

    rm -f "$pid_file"
}

stop_service "crm-gateway"
stop_service "crm-customer"
stop_service "crm-system"
stop_service "crm-auth"

echo ""
echo "=== 所有服务已停止 ==="
