package org.marshive.rpc.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 熔断策略注解，用于服务方法级别配置
 * 默认配置：
 * - 关闭状态连续失败 10 次开始熔断
 * - 半开状态连续成功 5 次关闭熔断
 * - 关闭状态熔断时间窗口 10 秒后半开熔断
 *
 * @author Qhbee
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Breaker {
    // 关闭状态-连续失败次数阈值，默认 10 次
    int failThreshold() default 10;
    // 半开状态-连续成功次数阈值，默认 5 次
    int successThreshold() default 5;
    // 打开状态-熔断时间窗口，默认 10000ms
    long windowTime() default 10000;
}
