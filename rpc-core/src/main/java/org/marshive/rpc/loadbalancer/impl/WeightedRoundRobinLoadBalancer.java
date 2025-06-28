package org.marshive.rpc.loadbalancer.impl;

import cn.hutool.core.collection.CollUtil;
import org.marshive.rpc.loadbalancer.LoadBalancer;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 加权轮询负载均衡
 * 使用平滑加权轮询算法，确保权重分配更加均匀
 *
 * @author Qhbee
 **/
public class WeightedRoundRobinLoadBalancer implements LoadBalancer {
    
    // 权重配置，key为选项名，value为权重
    private final Map<String, Integer> weightMap = new ConcurrentHashMap<>();
    
    // 当前权重，用于平滑加权轮询算法
    private final Map<String, AtomicInteger> currentWeightMap = new ConcurrentHashMap<>();
    
    // 最大权重，用于平滑加权轮询算法
    private final Map<String, Integer> maxWeightMap = new ConcurrentHashMap<>();
    
    // 简单轮询计数器
    private static final AtomicInteger simpleCounter = new AtomicInteger(0);
    
    public WeightedRoundRobinLoadBalancer() {}
    
    public WeightedRoundRobinLoadBalancer(Map<String, Integer> weights) {
        if (weights != null) {
            this.weightMap.putAll(weights);
            // 初始化当前权重和最大权重
            for (Map.Entry<String, Integer> entry : weights.entrySet()) {
                String option = entry.getKey();
                Integer weight = entry.getValue();
                currentWeightMap.put(option, new AtomicInteger(0));
                maxWeightMap.put(option, weight);
            }
        }
    }
    
    /**
     * 设置权重
     * @param option 选项名
     * @param weight 权重
     */
    public void setWeight(String option, Integer weight) {
        weightMap.put(option, weight);
        maxWeightMap.put(option, weight);
        currentWeightMap.putIfAbsent(option, new AtomicInteger(0));
    }
    
    /**
     * 批量设置权重
     * @param weights 权重映射
     */
    public void setWeights(Map<String, Integer> weights) {
        if (weights != null) {
            weightMap.putAll(weights);
            for (Map.Entry<String, Integer> entry : weights.entrySet()) {
                String option = entry.getKey();
                Integer weight = entry.getValue();
                maxWeightMap.put(option, weight);
                currentWeightMap.putIfAbsent(option, new AtomicInteger(0));
            }
        }
    }
    
    @Override
    public String select(List<String> list) {
        if (CollUtil.isEmpty(list)) {
            throw new IllegalStateException(EMPTY_LIST_EXCEPTION_MESSAGE);
        }
        
        // 如果没有配置权重，使用普通轮询
        if (weightMap.isEmpty()) {
            return selectSimpleRoundRobin(list);
        }
        
        // 使用平滑加权轮询算法
        return selectWeightedRoundRobin(list);
    }
    
    /**
     * 简单轮询选择
     */
    private String selectSimpleRoundRobin(List<String> list) {
        int index = simpleCounter.getAndUpdate(last -> {
            int curr = last + 1;
            return curr >= list.size() ? 0 : curr;
        });
        return list.get(index);
    }
    
    /**
     * 平滑加权轮询选择
     */
    private String selectWeightedRoundRobin(List<String> list) {
        String selectedOption = null;
        int maxCurrentWeight = Integer.MIN_VALUE;
        
        // 第一步：找到当前权重最大的选项
        for (String option : list) {
            AtomicInteger currentWeight = currentWeightMap.get(option);
            if (currentWeight == null) {
                // 如果选项没有配置权重，初始化为0
                currentWeight = new AtomicInteger(0);
                currentWeightMap.put(option, currentWeight);
            }
            
            int weight = currentWeight.get();
            if (weight > maxCurrentWeight) {
                maxCurrentWeight = weight;
                selectedOption = option;
            }
        }
        
        if (selectedOption == null) {
            return list.get(0);
        }
        
        // 第二步：更新选中选项的当前权重
        AtomicInteger selectedCurrentWeight = currentWeightMap.get(selectedOption);
        Integer selectedMaxWeight = maxWeightMap.get(selectedOption);
        
        if (selectedMaxWeight != null) {
            // 当前权重 = 当前权重 - 总权重
            int totalWeight = weightMap.values().stream().mapToInt(Integer::intValue).sum();
            selectedCurrentWeight.addAndGet(-totalWeight);
        }
        
        // 第三步：所有选项的当前权重加上其最大权重
        for (String option : list) {
            AtomicInteger currentWeight = currentWeightMap.get(option);
            Integer maxWeight = maxWeightMap.get(option);
            if (currentWeight != null && maxWeight != null) {
                currentWeight.addAndGet(maxWeight);
            }
        }
        
        return selectedOption;
    }
}
