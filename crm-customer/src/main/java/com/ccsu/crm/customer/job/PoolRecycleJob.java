/**
 * @author hellowolrd  2026/06/25 09:04
 * @description: 公海池回收定时任务，每天凌晨2点触发分批发送回收消息
 */
package com.ccsu.crm.customer.job;

import com.ccsu.crm.customer.service.PoolRuleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 公海池回收定时任务
 * 每天凌晨2点触发，调用 PoolRuleService.executeRecycle() 分批发送 PoolRecycleTaskDto 到 RabbitMQ
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PoolRecycleJob {

    private final PoolRuleService poolRuleService;

    /**
     * 每天凌晨2点执行公海回收任务
     * 触发分批发送 PoolRecycleTaskDto 到 RabbitMQ，由消费者异步处理回收
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void executePoolRecycle() {
        log.info("公海池回收定时任务开始执行");
        long startTime = System.currentTimeMillis();
        try {
            boolean result = poolRuleService.executeRecycle();
            long costTime = System.currentTimeMillis() - startTime;
            log.info("公海池回收定时任务执行结束, result={}, 耗时={}ms", result, costTime);
        } catch (Exception e) {
            long costTime = System.currentTimeMillis() - startTime;
            log.error("公海池回收定时任务执行异常, 耗时={}ms", costTime, e);
        }
    }
}
