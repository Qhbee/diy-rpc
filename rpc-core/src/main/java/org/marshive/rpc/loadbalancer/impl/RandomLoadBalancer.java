package org.marshive.rpc.loadbalancer.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.RandomUtil;
import org.marshive.rpc.loadbalancer.LoadBalancer;

import java.util.List;

/**
 * 随机负载均衡
 *
 * @author Qhbee
 **/
public class RandomLoadBalancer implements LoadBalancer {
    @Override
    public String select(List<String> list) {
        if (CollUtil.isEmpty(list)) {
            throw new IllegalStateException(EMPTY_LIST_EXCEPTION_MESSAGE);
        }
        return RandomUtil.randomEle(list);
    }
}
