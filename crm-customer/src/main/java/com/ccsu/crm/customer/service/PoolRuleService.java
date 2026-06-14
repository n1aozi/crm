/**
 * @author hellowolrd  2026-06-12 11:30:00
 * @description: 公海池回收规则服务接口
 */
package com.ccsu.crm.customer.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ccsu.crm.customer.entity.PoolRule;

public interface PoolRuleService extends IService<PoolRule> {

    /**
     * 手动执行公海回收
     */
    boolean executeRecycle();
}
