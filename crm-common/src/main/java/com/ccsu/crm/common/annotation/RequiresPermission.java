package com.ccsu.crm.common.annotation;

import java.lang.annotation.*;

/**
 * @author hellowolrd  2026/06/16 10:30
 * @description: 权限注解，用于方法级别权限控制
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequiresPermission {
    /**
     * 权限码，格式：module:action（如 customer:view, customer:edit）
     */
    String value();

    /**
     * 权限描述，用于日志和错误信息
     */
    String description() default "";
}
