/**
 * @author hellowolrd  2026-06-12 11:30:00
 * @description: 公海池回收规则服务接口
 */
package com.ccsu.crm.customer.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ccsu.crm.customer.entity.PoolRule;

public interface PoolRuleService extends IService<PoolRule> {

    /**
     * 执行公海回收（异步分批发送消息）
     * 查询符合回收条件的客户，分批（每批100个）构建 PoolRecycleTaskDto 发送到 RabbitMQ
     * 消息发送失败不影响业务逻辑
     */
    boolean executeRecycle();

    /**
     * 同步执行公海回收（保留原有同步逻辑，作为可选的即时回收方法）
     */
    boolean executeRecycleSync();
}
