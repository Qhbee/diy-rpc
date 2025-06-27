package org.marshive.rpc.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * @author Qhbee
 **/
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Retry {
    // 最大尝试次数（ ≥ 1 ）
    int maxAttempts() default 3;
    // 重试间隔时间（单位毫秒）
    int delay() default 0;
    // 重试生效的异常类型
    Class<? extends Throwable> value() default Exception.class;

}
