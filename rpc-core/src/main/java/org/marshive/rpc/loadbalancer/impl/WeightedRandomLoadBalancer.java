package org.marshive.rpc.loadbalancer.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.RandomUtil;
import org.marshive.rpc.loadbalancer.LoadBalancer;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 权重随机负载均衡
 *
 * @author Qhbee
 **/
public class WeightedRandomLoadBalancer implements LoadBalancer {
    
    // 权重配置，key为选项名，value为权重
    private final Map<String, Integer> weightMap = new ConcurrentHashMap<>();
    
    public WeightedRandomLoadBalancer() {}
    
    public WeightedRandomLoadBalancer(Map<String, Integer> weights) {
        if (weights != null) {
            this.weightMap.putAll(weights);
        }
    }
    
    /**
     * 设置权重
     * @param option 选项名
     * @param weight 权重
     */
    public void setWeight(String option, Integer weight) {
        weightMap.put(option, weight);
    }
    
    /**
     * 批量设置权重
     * @param weights 权重映射
     */
    public void setWeights(Map<String, Integer> weights) {
        if (weights != null) {
            weightMap.putAll(weights);
        }
    }
    
    @Override
    public String select(List<String> list) {
        if (CollUtil.isEmpty(list)) {
            throw new IllegalStateException(EMPTY_LIST_EXCEPTION_MESSAGE);
        }
        
        // 如果没有配置权重，使用普通随机
        if (weightMap.isEmpty()) {
            return RandomUtil.randomEle(list);
        }
        
        // 计算总权重
        int totalWeight = 0;
        for (String option : list) {
            totalWeight += weightMap.getOrDefault(option, 1);
        }
        
        if (totalWeight <= 0) {
            return RandomUtil.randomEle(list);
        }
        
        // 根据权重随机选择
        int randomWeight = RandomUtil.randomInt(1, totalWeight + 1);
        int currentWeight = 0;
        
        for (String option : list) {
            currentWeight += weightMap.getOrDefault(option, 1);
            if (randomWeight <= currentWeight) {
                return option;
            }
        }
        
        // 由于randomWeight的范围是[1, totalWeight]，而currentWeight最终会等于totalWeight
        // 所以循环中一定会找到匹配的选项，这里理论上不会执行到
        throw new IllegalStateException("权重随机选择失败，这不应该发生");
    }
}
