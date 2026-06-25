package com.ccsu.crm.common.mq;

/**
 * RabbitMQ 常量定义
 * 统一管理 Exchange、Queue、Routing Key
 */
public class MqConstants {

    // ==================== Exchange ====================
    /**
     * 业务事件交换机（Topic 类型）
     * 用于 crm-business 发布业务事件
     */
    public static final String BUSINESS_EXCHANGE = "crm.business.event";

    /**
     * AI 结果交换机（Direct 类型）
     * 用于 crm-ai 发布 AI 处理结果
     */
    public static final String AI_RESULT_EXCHANGE = "crm.ai.result";

    /**
     * 死信交换机（Topic 类型）
     * 用于接收所有业务队列的死信消息
     */
    public static final String DLX_EXCHANGE = "crm.dlx";

    // ==================== Queue ====================
    /**
     * AI 任务队列
     * crm-business 发送 AI 异步任务，crm-ai 消费
     */
    public static final String AI_TASK_QUEUE = "crm.ai.task";

    /**
     * 数据分析同步队列
     * crm-business 发送业务事件，crm-analytics 消费更新统计
     */
    public static final String ANALYTICS_SYNC_QUEUE = "crm.analytics.sync";

    /**
     * 数据分析同步死信队列
     */
    public static final String ANALYTICS_SYNC_DLQ = "crm.analytics.sync.dlq";

    /**
     * 通知队列（预留）
     * crm-business 发送通知事件
     */
    public static final String NOTIFICATION_QUEUE = "crm.notification";

    /**
     * 通知死信队列
     */
    public static final String NOTIFICATION_DLQ = "crm.notification.dlq";

    /**
     * AI 结果队列
     * crm-ai 发送处理结果，crm-business 消费
     */
    public static final String AI_RESULT_QUEUE = "crm.ai.result";

    /**
     * 审计日志队列
     */
    public static final String AUDIT_LOG_QUEUE = "crm.audit.log";

    /**
     * 审计日志死信队列
     */
    public static final String AUDIT_LOG_DLQ = "crm.audit.log.dlq";

    /**
     * 权限同步队列
     */
    public static final String PERMISSION_SYNC_QUEUE = "crm.permission.sync";

    /**
     * 权限同步死信队列
     */
    public static final String PERMISSION_SYNC_DLQ = "crm.permission.sync.dlq";

    /**
     * 用户同步队列
     */
    public static final String USER_SYNC_QUEUE = "crm.user.sync";

    /**
     * 用户同步死信队列
     */
    public static final String USER_SYNC_DLQ = "crm.user.sync.dlq";

    /**
     * 公海池回收队列
     */
    public static final String POOL_RECYCLE_QUEUE = "crm.pool.recycle";

    /**
     * 公海池回收死信队列
     */
    public static final String POOL_RECYCLE_DLQ = "crm.pool.recycle.dlq";

    /**
     * 头像上传队列
     */
    public static final String AVATAR_UPLOAD_QUEUE = "crm.avatar.upload";

    /**
     * 头像上传死信队列
     */
    public static final String AVATAR_UPLOAD_DLQ = "crm.avatar.upload.dlq";

    // ==================== Routing Key ====================
    /**
     * AI 任务路由键
     * 匹配模式: ai.task.*
     */
    public static final String AI_TASK_ROUTING_KEY = "ai.task.#";

    /**
     * 数据分析路由键
     * 匹配模式: analytics.*
     */
    public static final String ANALYTICS_ROUTING_KEY = "analytics.#";

    /**
     * 通知路由键
     * 匹配模式: notification.*
     */
    public static final String NOTIFICATION_ROUTING_KEY = "notification.#";

    /**
     * AI 结果路由键
     */
    public static final String AI_RESULT_ROUTING_KEY = "ai.result";

    /**
     * 审计日志路由键
     * 匹配模式: audit.*
     */
    public static final String AUDIT_ROUTING_KEY = "audit.#";

    /**
     * 权限同步路由键
     * 匹配模式: permission.*
     */
    public static final String PERMISSION_ROUTING_KEY = "permission.#";

    /**
     * 用户同步路由键
     * 匹配模式: user.*
     */
    public static final String USER_ROUTING_KEY = "user.#";

    /**
     * 公海池回收路由键
     * 匹配模式: pool.recycle.*
     */
    public static final String POOL_RECYCLE_ROUTING_KEY = "pool.recycle.#";

    /**
     * 头像上传路由键
     * 匹配模式: avatar.*
     */
    public static final String AVATAR_ROUTING_KEY = "avatar.#";

    /**
     * 死信队列路由键
     * 匹配模式: dlq.*
     * 用于死信队列绑定到 DLX 交换机
     */
    public static final String DLQ_ROUTING_KEY = "dlq.#";
}