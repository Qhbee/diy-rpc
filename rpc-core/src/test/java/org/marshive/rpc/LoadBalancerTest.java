package org.marshive.rpc;

import cn.hutool.core.util.StrUtil;
import org.marshive.rpc.loadbalancer.LoadBalancer;
import org.marshive.rpc.loadbalancer.impl.RandomLoadBalancer;
import org.marshive.rpc.loadbalancer.impl.RoundRobinLoadBalancer;

import java.util.Arrays;
import java.util.List;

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
}    