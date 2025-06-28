package org.marshive.rpc.breaker;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * 熔断器类，管理三种状态转换逻辑。
 * 使用synchronized保证线程安全，建议后续优化为CAS机制提升并发性能
 *
 * @author Qhbee
 */
@Slf4j
public class CircuitBreaker {
    
    /**
     * 熔断器状态枚举
     */
    @Getter
    @AllArgsConstructor
    enum State {
        CLOSED("关闭状态：正常处理请求"),
        OPEN("开启状态：拒绝请求，熔断中"),
        HALF_OPEN("半开状态：允许少量请求试探");
        
        private final String description;
    }

    private State state = State.CLOSED;
    private final AtomicInteger failCount = new AtomicInteger(0);
    private final AtomicInteger successCount = new AtomicInteger(0);
    private final AtomicInteger totalCount = new AtomicInteger(0);

    // 失败次数阈值（关闭状态）
    private final int failThreshold;
    // 成功次数阈值（半开状态）
    private final double successThreshold;
    // 熔断时间窗口（关闭状态）
    private final long windowTime;

    private long lastFailTime = 0;

    public CircuitBreaker(int failThreshold, int successThreshold, long windowTime) {
        this.failThreshold = failThreshold;
        this.successThreshold = successThreshold;
        this.windowTime = windowTime;
    }

    /**
     * 检查是否允许请求通过
     * @return true表示允许，false表示熔断中
     */
    public synchronized boolean isAllowed() {
        switch (state) {
            case CLOSED:
                return true;
            case OPEN:
                if (System.currentTimeMillis() - lastFailTime <= windowTime) {
                    return false;
                }
                log.info("熔断器从 OPEN 转为 HALF_OPEN 状态（熔断时间窗口已过）");
                state = State.HALF_OPEN;
                resetCount();
                return true;
            case HALF_OPEN:
                totalCount.incrementAndGet();
                return true;
            default:
                throw new IllegalStateException("熔断器状态异常: " + state);
        }
    }

    /**
     * 记录成功调用，用于半开状态的连续成功次数判断
     * 注意：只有在 HALF_OPEN 状态下才会真正增加成功计数
     */
    public synchronized void success() {
        switch (state) {
            case CLOSED:
                resetCount();
                break;
            case OPEN:
                // 不可能出现
                break;
            case HALF_OPEN:
                // 状态为 HALF_OPEN，增加成功计数，并判断是否达到连续成功阈值
                if (successCount.incrementAndGet() >= successThreshold) {
                    log.info("熔断器从 HALF_OPEN 转为 CLOSED 状态（达到连续成功次数阈值: {} ）", successThreshold);
                    state = State.CLOSED;
                    resetCount();
                }
                break;
            default:
                throw new IllegalStateException("熔断器状态异常: " + state);
        }
    }

    /**
     * 记录失败调用，更新失败次数和最后失败时间
     */
    public synchronized void fail() {
        failCount.incrementAndGet();
        lastFailTime = System.currentTimeMillis();

        switch (state) {
            case CLOSED:
                if (failCount.get() >= failThreshold) {
                    log.info("熔断器从 CLOSED 转为 OPEN 状态（达到连续失败次数阈值: {} ）", failThreshold);
                    state = State.OPEN;
                }
                break;
            case OPEN:
                // 不可能出现
                break;
            case HALF_OPEN:
                log.info("熔断器从 HALF_OPEN 转为 OPEN 状态（尝试不到 {} 次又出现失败）", successThreshold);
                state = State.OPEN;
                resetCount();
                break;
            default:
                throw new IllegalStateException("熔断器状态异常: " + state);
        }
    }

    /**
     * 重置计数器
     */
    private void resetCount() {
        failCount.set(0);
        successCount.set(0);
        totalCount.set(0);
    }
}
