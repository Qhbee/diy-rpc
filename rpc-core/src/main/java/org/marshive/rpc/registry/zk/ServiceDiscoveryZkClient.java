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
import org.marshive.rpc.constant.RpcConstant;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * ZooKeeper客户端，用于 RPC 客户端的服务发现
 * clientZkClient / serviceDiscoveryZkClient
 *
 * @author Qhbee
 */
@Slf4j
public class ServiceDiscoveryZkClient {
    // 重试之间等待的初始时间
    private static final int BASE_SLEEP_TIME = 1000;
    // 最大重试次数
    private static final int MAX_RETRIES = 3;
    private final CuratorFramework client;

    // 客户端对目前可用服务端点的缓存（避免自己反复查找，减少通信成本） /diy-rpc/rpcServiceName -> 所有子节点列表 [ip:port]
    private final Map<String, List<String>> serviceEndpointsCache = new ConcurrentHashMap<>();

    // 注意不能删除，默认无参构造，供单例工厂通过反射使用
    public ServiceDiscoveryZkClient() {
        this(RpcConstant.DEFAULT_ZK_IP, RpcConstant.DEFAULT_ZK_PORT);
    }

    public ServiceDiscoveryZkClient(String hostname, int port) {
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
     * 获取某节点的全部子节点，用于客户端的服务发现（并增加了监听）
     * @param path /diy-rpc/rpcServiceName
     * @return 子节点列表 [ip:port]
     */
    @SneakyThrows
    public List<String> getChildrenNode(String path) {
        if (StrUtil.isBlank(path)) {
            throw new IllegalArgumentException("path为空");
        }

        if (serviceEndpointsCache.containsKey(path)) {
            return serviceEndpointsCache.get(path);
        }

        List<String> children = client.getChildren().forPath(path);
        log.debug("zk获取 {} 子节点： {}", path, children);
        serviceEndpointsCache.put(path, children);

        log.debug("zk尝试监听 {} 子节点", path);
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
            serviceEndpointsCache.put(path, children);
        };

        pathChildrenCache.getListenable().addListener(pathChildrenCacheListener);
        // 启动pathChildrenCache
        pathChildrenCache.start();
        log.debug("zk开始监听 {} 子节点", path);
    }
}
