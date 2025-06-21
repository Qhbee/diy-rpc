package org.marshive.rpc.registry.zk;

import cn.hutool.core.util.StrUtil;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.curator.RetryPolicy;
import org.apache.curator.framework.CuratorFramework;
import org.apache.curator.framework.CuratorFrameworkFactory;
import org.apache.curator.retry.ExponentialBackoffRetry;
import org.apache.zookeeper.CreateMode;
import org.marshive.rpc.constant.RpcConstant;

import java.util.List;

/**
 * ZooKeeper客户端，RPC 服务端和客户端都要用它和 ZooKeeper 通信
 *
 * @author Qhbee
 */
@Slf4j
public class ZkClient {
    // 重试之间等待的初始时间
    private static final int BASE_SLEEP_TIME = 1000;
    // 最大重试次数
    private static final int MAX_RETRIES = 3;
    private final CuratorFramework client;

    // 注意不能删除，默认无参构造，供单例工厂通过反射使用
    public ZkClient() {
        this(RpcConstant.DEFAULT_ZK_IP, RpcConstant.DEFAULT_ZK_PORT);
    }

    public ZkClient(String hostname, int port) {
        RetryPolicy retryPolicy = new ExponentialBackoffRetry(BASE_SLEEP_TIME, MAX_RETRIES);

        this.client = CuratorFrameworkFactory.builder()
            // 要连接的服务器列表
            .connectString(hostname + StrUtil.COLON + port)
            .retryPolicy(retryPolicy)
            .build();

        log.info("开始连接zk...");

        this.client.start();
        log.info("zk连接成功");
    }

    @SneakyThrows
    public void createPersistentNode(String path) {
        if (StrUtil.isBlank(path)) {
            throw new IllegalArgumentException("path为空");
        }

        if (client.checkExists().forPath(path) != null) {
            log.info("该节点已存在: {}", path);
            return;
        }

        log.info("创建节点: {}", path);
        client.create()
            .creatingParentsIfNeeded()
            .withMode(CreateMode.PERSISTENT)
            .forPath(path);
    }

    @SneakyThrows
    public List<String> getChildrenNode(String path) {
        if (StrUtil.isBlank(path)) {
            throw new IllegalArgumentException("path为空");
        }

        return client.getChildren().forPath(path);
    }
}
