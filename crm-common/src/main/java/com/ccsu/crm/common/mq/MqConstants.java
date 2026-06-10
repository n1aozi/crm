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
     * 通知队列（预留）
     * crm-business 发送通知事件
     */
    public static final String NOTIFICATION_QUEUE = "crm.notification";

    /**
     * AI 结果队列
     * crm-ai 发送处理结果，crm-business 消费
     */
    public static final String AI_RESULT_QUEUE = "crm.ai.result";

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
}