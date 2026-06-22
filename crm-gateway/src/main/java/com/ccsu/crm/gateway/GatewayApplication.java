package com.ccsu.crm.gateway;

import com.ccsu.crm.common.exception.GlobalExceptionHandler;
import com.ccsu.crm.common.mq.RabbitMQConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;

/**
 * @author hellowolrd  2026/06/10 10:30
 * @description: CRM网关服务启动类
 */
@SpringBootApplication
@EnableDiscoveryClient
@ComponentScan(
        basePackages = {"com.ccsu.crm.gateway", "com.ccsu.crm.common"},
        excludeFilters = {
                @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = GlobalExceptionHandler.class),
                @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = RabbitMQConfig.class)
        }
)
public class GatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }
}
