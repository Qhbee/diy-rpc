package org.marshive.rpc.loadbalancer.impl;

import cn.hutool.core.collection.CollUtil;
import org.marshive.rpc.loadbalancer.LoadBalancer;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 轮询负载均衡
 *
 * @author Qhbee
 **/
public class RoundRobinLoadBalancer implements LoadBalancer {
    private final AtomicInteger counter = new AtomicInteger(0);

    @Override
    public String select(List<String> list) {
        if (CollUtil.isEmpty(list)) {
            throw new IllegalStateException(LoadBalancer.EMPTY_LIST_EXCEPTION_MESSAGE);
        }

        int index = counter.getAndUpdate(last -> {
            int curr = last + 1;
            // 手动重置，避免溢出
            return curr >= list.size() ? 0 : curr;
        });
        return list.get(index);

        // return list.get(counter.getAndUpdate(last -> ++last >= list.size() ? 0 : last));
    }
}
