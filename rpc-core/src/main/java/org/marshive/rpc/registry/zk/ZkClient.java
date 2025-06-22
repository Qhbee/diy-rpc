package org.marshive.rpc.registry.zk;

import cn.hutool.core.util.StrUtil;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.curator.RetryPolicy;
import org.apache.curator.framework.CuratorFramework;
import org.apache.curator.framework.CuratorFrameworkFactory;
import org.apache.curator.framework.recipes.cache.PathChildrenCache;
import org.apache.curator.framework.recipes.cache.PathChildrenCacheListener;
import org.apache.curator.retry.ExponentialBackoffRetry;
import org.apache.zookeeper.CreateMode;
import org.marshive.rpc.constant.RpcConstant;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * ZooKeeper客户端，RPC 服务端和客户端都要用它和 ZooKeeper 通信
 * TODO: 是不是可以考虑把 RPC 服务端和 RPC 客户端的 ZooKeeper客户端区分开
 *       RPC 服务端：serverZkClient / serviceRegistrationZkClient
 *       RPC 客户端：clientZkClient / serviceDiscoveryZkClient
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

    // 客户端对目前可用服务端点的缓存（避免自己反复查找，减少通信成本） /diy-rpc/rpcServiceName -> 所有子节点列表 [ip:port]
    private static final Map<String, List<String>> SERVICE_ENDPOINTS_CACHE = new ConcurrentHashMap<>();
    // 服务端已经在Zk里注册的服务端点的路径集合（避免自己重复注册，也便于注销时删除） /diy-rpc/rpcServiceName/ip:port
    private static final Set<String> SERVICE_ENDPOINT_PATH_SET = ConcurrentHashMap.newKeySet();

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

        log.debug("开始连接zk...");

        this.client.start();
        log.debug("zk连接成功");
    }

    /**
     * 创建持久节点，用于服务端的服务注册
     * @param path 服务端点的路径 /diy-rpc/rpcServiceName/ip:port
     */
    @SneakyThrows
    public void createPersistentNode(String path) {
        if (StrUtil.isBlank(path)) {
            throw new IllegalArgumentException("path为空");
        }

        if (SERVICE_ENDPOINT_PATH_SET.contains(path)) {
            log.debug("该节点已存在: {}", path);
            return;
        }

        if (client.checkExists().forPath(path) != null) {
            log.debug("该节点已存在: {}", path);
            return;
        }

        log.debug("创建节点: {}", path);
        client.create()
            .creatingParentsIfNeeded()
            .withMode(CreateMode.PERSISTENT)
            .forPath(path);

        SERVICE_ENDPOINT_PATH_SET.add(path);
    }

    /**
     * 删除自己注册的所有节点，用于服务端的服务注销
     */
    public void clearAllNodes() {
        // 遍历集合每一个，删除在zk中的缓存 /pig-rpc/rpcServiceName/ip:port
        SERVICE_ENDPOINT_PATH_SET.forEach(path -> {
            try {
                client.delete().deletingChildrenIfNeeded().forPath(path);
                log.debug("zk删除节点, {}", path);
            } catch (Exception e) {
                log.error("zk删除节点失败, {}", path, e);
            }
        });
    }

    /**
     * 获取某节点的全部子节点，用于客户端的服务发现
     * @param path /diy-rpc/rpcServiceName
     * @return 子节点列表 [ip:port]
     */
    @SneakyThrows
    public List<String> getChildrenNode(String path) {
        if (StrUtil.isBlank(path)) {
            throw new IllegalArgumentException("path为空");
        }

        if (SERVICE_ENDPOINTS_CACHE.containsKey(path)) {
            return SERVICE_ENDPOINTS_CACHE.get(path);
        }

        List<String> children = client.getChildren().forPath(path);
        log.debug("zk获取 {} 子节点： {}", path, children);
        SERVICE_ENDPOINTS_CACHE.put(path, children);

        watchNode(path);

        return children;
    }

    /**
     * 监听节点的子节点变化，用于客户端的服务发现
     * @param path /diy-rpc/rpcServiceName
     */
    @SneakyThrows
    private void watchNode(String path) {
        PathChildrenCache pathChildrenCache = new PathChildrenCache(client, path, true);

        // 给某个节点注册子节点监听器
        PathChildrenCacheListener pathChildrenCacheListener = (curClient, event) -> {
            List<String> children = curClient.getChildren().forPath(path);
            // 更新子节点列表
            log.debug("zk更新 {} 子节点： {}", path, children);
            SERVICE_ENDPOINTS_CACHE.put(path, children);
        };

        pathChildrenCache.getListenable().addListener(pathChildrenCacheListener);
        // 启动pathChildrenCache
        pathChildrenCache.start();
        log.debug("zk开始监听 {} 子节点", path);
    }

}
