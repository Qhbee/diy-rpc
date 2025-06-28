package org.marshive.rpc.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 异步执行注解，用于RPC方法级别配置
 * 
 * @author Qhbee
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Async {
    /**
     * 线程池名称，默认使用"default"线程池
     */
    String executor() default "default";
}