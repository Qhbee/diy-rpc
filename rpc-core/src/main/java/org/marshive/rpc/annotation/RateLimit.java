package org.marshive.rpc.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * @author Qhbee
 **/
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RateLimit {
    /**
     * 每秒支持多少请求访问
     */
    double permitsPerSecond();

    /**
     * 拿不到令牌的等待时间
     */
    long timeout() default 0;
}
