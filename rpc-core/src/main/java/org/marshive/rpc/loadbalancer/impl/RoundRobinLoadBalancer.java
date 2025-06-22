package org.marshive.rpc.loadbalancer.impl;

import cn.hutool.core.collection.CollUtil;
import org.marshive.rpc.loadbalancer.LoadBalancer;

import java.util.List;

/**
 * 轮询负载均衡
 *
 * @author Qhbee
 **/
public class RoundRobinLoadBalancer implements LoadBalancer {
    private int last = -1;

    @Override
    public String select(List<String> list) {
        if (CollUtil.isEmpty(list)) {
            throw new IllegalStateException(LoadBalancer.EMPTY_LIST_EXCEPTION_MESSAGE);
        }

        last++;
        last = last % list.size();

        return list.get(last);
    }
}
