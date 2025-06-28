package org.marshive.rpc;

import cn.hutool.core.util.StrUtil;
import org.marshive.rpc.loadbalancer.LoadBalancer;
import org.marshive.rpc.loadbalancer.impl.ConsistentHashLoadBalancer;
import org.marshive.rpc.loadbalancer.impl.RandomLoadBalancer;
import org.marshive.rpc.loadbalancer.impl.RoundRobinLoadBalancer;
import org.marshive.rpc.loadbalancer.impl.WeightedRandomLoadBalancer;
import org.marshive.rpc.loadbalancer.impl.WeightedRoundRobinLoadBalancer;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LoadBalancerTest {
    static final int n = 30;
    static final List<String> servers = Arrays.asList("1", "2", "3");

    public static void main(String[] args) {

        // 测试随机
        LoadBalancer random = new RandomLoadBalancer();
        System.out.println("Random:");
        testLoadBalancer(random);

        // 测试轮询
        LoadBalancer roundRobin = new RoundRobinLoadBalancer();
        System.out.println("Round Robin:");
        testLoadBalancer(roundRobin);

        // 测试一致性哈希（带key）
        LoadBalancer consistentHash = new ConsistentHashLoadBalancer();
        System.out.println("Consistent Hash (with key):");
        testConsistentHashLoadBalancer(consistentHash);
        
        // 测试一致性哈希（无key，自动生成）
        System.out.println("Consistent Hash (auto-generated key):");
        testConsistentHashAutoKey(consistentHash);
        
        // 测试一致性哈希（空key，自动生成）
        System.out.println("Consistent Hash (empty key):");
        testConsistentHashEmptyKey(consistentHash);
        
        // 测试权重随机负载均衡器
        System.out.println("Weighted Random:");
        testWeightedRandomLoadBalancer();
        
        // 测试加权轮询负载均衡器
        System.out.println("Weighted Round Robin:");
        testWeightedRoundRobinLoadBalancer();
    }

    private static void testLoadBalancer(LoadBalancer loadBalancer) {
        int[] counts = new int[servers.size()];
        for (int i = 0; i < n; i++) {
            String selected = loadBalancer.select(servers);
            counts[servers.indexOf(selected)]++;
            System.out.print(selected + StrUtil.SPACE);
        }
        System.out.println();
        // 统计次数
        for (int i = 0; i < counts.length; i++) {
            System.out.println("server" + servers.get(i) + ": " + counts[i]);
        }
    }

    private static void testConsistentHashLoadBalancer(LoadBalancer loadBalancer) {
        int[] counts = new int[servers.size()];
        for (int i = 0; i < n; i++) {
            // 使用服务名作为key
            String key = "testService" + (i & 1);
            String selected = loadBalancer.select(servers, key);
            counts[servers.indexOf(selected)]++;
            System.out.print(selected + StrUtil.SPACE);
        }
        System.out.println();
        // 统计次数
        for (int i = 0; i < counts.length; i++) {
            System.out.println("server" + servers.get(i) + ": " + counts[i]);
        }
    }
    
    private static void testConsistentHashAutoKey(LoadBalancer loadBalancer) {
        int[] counts = new int[servers.size()];
        for (int i = 0; i < n; i++) {
            // 不提供key，让负载均衡器自动生成
            String selected = loadBalancer.select(servers);
            counts[servers.indexOf(selected)]++;
            System.out.print(selected + StrUtil.SPACE);
        }
        System.out.println();
        // 统计次数
        for (int i = 0; i < counts.length; i++) {
            System.out.println("server" + servers.get(i) + ": " + counts[i]);
        }
    }
    
    private static void testConsistentHashEmptyKey(LoadBalancer loadBalancer) {
        int[] counts = new int[servers.size()];
        for (int i = 0; i < n; i++) {
            // 提供空key，让负载均衡器自动生成
            String selected = loadBalancer.select(servers, "");
            counts[servers.indexOf(selected)]++;
            System.out.print(selected + StrUtil.SPACE);
        }
        System.out.println();
        // 统计次数
        for (int i = 0; i < counts.length; i++) {
            System.out.println("server" + servers.get(i) + ": " + counts[i]);
        }
    }
    
    private static void testWeightedRandomLoadBalancer() {
        // 设置权重：server1权重2，server2权重3，server3权重1
        Map<String, Integer> weights = new HashMap<>();
        weights.put("1", 2);
        weights.put("2", 3);
        weights.put("3", 1);
        
        WeightedRandomLoadBalancer weightedRandom = new WeightedRandomLoadBalancer(weights);
        
        int[] counts = new int[servers.size()];
        for (int i = 0; i < n; i++) {
            String selected = weightedRandom.select(servers);
            counts[servers.indexOf(selected)]++;
            System.out.print(selected + StrUtil.SPACE);
        }
        System.out.println();
        // 统计次数
        for (int i = 0; i < counts.length; i++) {
            System.out.println("server" + servers.get(i) + ": " + counts[i]);
        }
    }
    
    private static void testWeightedRoundRobinLoadBalancer() {
        // 设置权重：server1权重2，server2权重3，server3权重1
        Map<String, Integer> weights = new HashMap<>();
        weights.put("1", 2);
        weights.put("2", 3);
        weights.put("3", 1);
        
        WeightedRoundRobinLoadBalancer weightedRoundRobin = new WeightedRoundRobinLoadBalancer(weights);
        
        int[] counts = new int[servers.size()];
        for (int i = 0; i < n; i++) {
            String selected = weightedRoundRobin.select(servers);
            counts[servers.indexOf(selected)]++;
            System.out.print(selected + StrUtil.SPACE);
        }
        System.out.println();
        // 统计次数
        for (int i = 0; i < counts.length; i++) {
            System.out.println("server" + servers.get(i) + ": " + counts[i]);
        }
    }
}