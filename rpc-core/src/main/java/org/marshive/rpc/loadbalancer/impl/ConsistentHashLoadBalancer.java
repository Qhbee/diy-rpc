package org.marshive.rpc.loadbalancer.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import com.google.common.hash.Hashing;
import org.marshive.rpc.loadbalancer.LoadBalancer;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 一致性哈希负载均衡
 *
 * @author Qhbee
 **/
public class ConsistentHashLoadBalancer implements LoadBalancer {
    
    // 使用ThreadLocal确保每个线程只打印一次警告
    // 分别跟踪两种不同的警告情况
    private static final ThreadLocal<AtomicBoolean> NO_KEY_WARNING_SHOWN = ThreadLocal.withInitial(AtomicBoolean::new);
    private static final ThreadLocal<AtomicBoolean> EMPTY_KEY_WARNING_SHOWN = ThreadLocal.withInitial(AtomicBoolean::new);
    
    @Override
    public String select(List<String> list) {
        if (CollUtil.isEmpty(list)) {
            throw new IllegalStateException(EMPTY_LIST_EXCEPTION_MESSAGE);
        }
        // 没有key时自动生成UUID作为key，并给出警告（每个线程只警告一次）
        String autoKey = IdUtil.fastSimpleUUID();
        if (NO_KEY_WARNING_SHOWN.get().compareAndSet(false, true)) {
            System.err.println("警告: 一致性哈希负载均衡器没有提供key，自动使用UUID: " + autoKey);
        }
        return select(list, autoKey);
    }
    
    @Override
    public String select(List<String> list, String key) {
        if (CollUtil.isEmpty(list)) {
            throw new IllegalStateException(EMPTY_LIST_EXCEPTION_MESSAGE);
        }
        
        if (key == null || key.isEmpty()) {
            // key为空时自动生成UUID作为key，并给出警告（每个线程只警告一次）
            key = IdUtil.fastSimpleUUID();
            if (EMPTY_KEY_WARNING_SHOWN.get().compareAndSet(false, true)) {
                System.err.println("警告: 一致性哈希负载均衡器的key为空，自动使用UUID: " + key);
            }
        }
        
        long hashCode = Hashing.murmur3_128().hashString(key, StandardCharsets.UTF_8).asLong();
        int index = Hashing.consistentHash(hashCode, list.size());
        
        return list.get(index);
    }
}
