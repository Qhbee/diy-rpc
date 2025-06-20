package org.marshive.rpc;

import lombok.SneakyThrows;
import org.apache.curator.RetryPolicy;
import org.apache.curator.framework.CuratorFramework;
import org.apache.curator.framework.CuratorFrameworkFactory;
import org.apache.curator.framework.recipes.cache.*;
import org.apache.curator.retry.ExponentialBackoffRetry;
import org.apache.zookeeper.CreateMode;
import org.apache.zookeeper.data.Stat;

import java.util.List;

/**
 * Unit test for ZooKeeper.
 */
public class ZooKeeperTest {
    // 重试之间等待的初始时间
    private static final int BASE_SLEEP_TIME = 1000;
    // 最大重试次数
    private static final int MAX_RETRIES = 3;
    // zk服务器IP地址+端口号
    private static final String ZK_ENDPOINT = "127.0.0.1:2181";
    // 重试策略
    private static final RetryPolicy retryPolicy = new ExponentialBackoffRetry(BASE_SLEEP_TIME, MAX_RETRIES);
    // zk客户端
    private static final CuratorFramework zkClient = CuratorFrameworkFactory.builder()
            .connectString(ZK_ENDPOINT)
            .retryPolicy(retryPolicy)
            .build();

    public static void main(String[] args) throws Exception {
        connectZk();
        resetState();
        // 增删改查
        createNode();
        createEphemeralNode();
        checkNode();
        getAndUpdateData();
        getChildren();
        deleteNode();
        // 监听器
        watchNodeData();
        watchNodeStatus();
        watchChildren();
        // 模拟程序运行一段时间，保证监听器能看到效果
        // System.in.read();
        Thread.sleep(60 * 1000);
        // resetState() 里删除 /node1 后，监听器线程还在后台运行，但此时 zkClient 可能已关闭或节点已不存在。
        // 监听线程操作 zkClient 时就会抛出 IllegalStateException: Expected state [STARTED] was [STOPPED]。
        resetState();
        zkClient.close();
        /* 解决方法
        // 在类中定义
        private static NodeCache nodeCache;
        private static TreeCache treeCache;
        private static PathChildrenCache pathChildrenCache;

        // 在各自的watch方法里赋值
        nodeCache = new NodeCache(zkClient, "/node1/00001");
        ...
        treeCache = new TreeCache(zkClient, "/node1");
        ...
        pathChildrenCache = new PathChildrenCache(zkClient, "/node1", true);
        ...

        // 在main最后
        if (nodeCache != null) nodeCache.close();
        if (treeCache != null) treeCache.close();
        if (pathChildrenCache != null) pathChildrenCache.close();
        resetState();
        zkClient.close();
         */
    }

    // 1. 连接zk
    private static void connectZk() {
        /*// 重试策略
        RetryPolicy retryPolicy = new ExponentialBackoffRetry(BASE_SLEEP_TIME, MAX_RETRIES);
        // zk客户端
        CuratorFramework zkClient = CuratorFrameworkFactory.builder()
                .connectString(ZK_ENDPOINT)
                .retryPolicy(retryPolicy)
                .build();*/
        zkClient.start();
        try {
            // 等待最多5秒，直到连接成功
            if (zkClient.blockUntilConnected(5, java.util.concurrent.TimeUnit.SECONDS)) {
                System.out.println("连接zk成功");
            } else {
                System.err.println("连接zk失败，请检查网络是否通畅，服务端是否启动！");
                System.exit(1); // 退出程序
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("等待zk连接时被中断");
        }
    }

    // 2. 创建持久化节点（默认）
    @SneakyThrows
    private static void createNode() {
        try {
            // 创建node1父节点（Curator 在创建父节点时，可能会自动带上客户端的IP作为节点数据）
            zkClient.create().forPath("/node1");
        } catch (Exception ignored) {}
        // 创建持久化节点（默认就是持久化的），父节点不存在时报错
        // zkClient.create().forPath("/node1/00001");
        // zkClient.create().withMode(CreateMode.PERSISTENT).forPath("/node1/00002");

        // 当父节点不存在时, 会自动创建父节点 更推荐使用
        zkClient.create().creatingParentsIfNeeded().withMode(CreateMode.PERSISTENT).forPath("/node1/00001");
        System.out.println("创建持久化节点完成");
    }

    // 3. 创建临时节点
    @SneakyThrows
    private static void createEphemeralNode() {
        zkClient.create().creatingParentsIfNeeded().withMode(CreateMode.EPHEMERAL).forPath("/node1/ephemeral","临时数据".getBytes());
        System.out.println("创建临时节点完成");
    }

    // 4. 检查节点是否存在
    @SneakyThrows
    private static void checkNode() {
        // 不为null的话，说明节点创建成功
        Stat stat = zkClient.checkExists().forPath("/node1/00001");
        System.out.println("/node1/00001 是否存在: " + (stat != null));
    }

    // 5. 获取/更新节点数据
    @SneakyThrows
    private static void getAndUpdateData() {
        // 获取节点的数据内容，获取到的是 byte数组
        byte[] bytes = zkClient.getData().forPath("/node1/00001");
        System.out.println("获取到的数据: " + new String(bytes));

        // 更新节点数据
        zkClient.setData().forPath("/node1/00001", "新数据".getBytes());
        System.out.println("更新数据完成");
    }

    // 6. 获取子节点
    @SneakyThrows
    private static void getChildren() {
        // 获取某个节点的所有子节点路径
        List<String> children = zkClient.getChildren().forPath("/node1");
        System.out.println("/node1 的子节点: " + children);
    }

    // 7. 删除节点
    private static void deleteNode() {
        try {
            zkClient.delete().forPath("/node1/ephemeral");
        } catch (Exception ignored) {}
        // 删除节点及其所有子节点
        // zkClient.delete().deletingChildrenIfNeeded().forPath("/node1");
        System.out.println("删除节点完成");
    }

    // 8. 监听节点数据变化
    @SneakyThrows
    private static void watchNodeData() {
        String path = "/node1/00001";
        // 创建 NodeCache 实例
        NodeCache nodeCache = new NodeCache(zkClient, path);
        // 注册监听器
        NodeCacheListener listener = () -> {
            if (nodeCache.getCurrentData() != null) {
                String data = new String(nodeCache.getCurrentData().getData());
                System.out.println("节点数据变化: " + data);
            } else {
                System.out.println("节点被删除");
            }
        };
        nodeCache.getListenable().addListener(listener);
        // 启动 NodeCache
        nodeCache.start();
        System.out.println("已监听节点数据变化");
    }

    // 9. 监听节点状态变化
    @SneakyThrows
    private static void watchNodeStatus() {
        String path = "/node1";
        TreeCache treeCache = new TreeCache(zkClient, path);
        TreeCacheListener listener = (curatorFramework, treeCacheEvent) -> {
            if (treeCacheEvent.getData() == null) return;
            switch (treeCacheEvent.getType()) {
                case NODE_ADDED:
                    System.out.println("Node added: " + treeCacheEvent.getData().getPath());
                    break;
                case NODE_REMOVED:
                    System.out.println("Node removed: " + treeCacheEvent.getData().getPath());
                    break;
                case NODE_UPDATED:
                    System.out.println("Node updated: " + treeCacheEvent.getData().getPath());
                    break;
            }
        };
        treeCache.getListenable().addListener(listener);
        treeCache.start();
        System.out.println("已监听节点状态变化");
    }

    // 10. 监听子节点变化
    @SneakyThrows
    private static void watchChildren() {
        String path = "/node1";
        PathChildrenCache pathChildrenCache = new PathChildrenCache(zkClient, path, true);
        // 给某个节点注册子节点监听器
        PathChildrenCacheListener pathChildrenCacheListener = (curatorFramework, pathChildrenCacheEvent) -> {
            switch (pathChildrenCacheEvent.getType()) {
                case CHILD_REMOVED:
                    System.out.println("子节点删除");
                    break;
                case CHILD_ADDED:
                    System.out.println("子节点新增");
                    break;
                case CHILD_UPDATED:
                    System.out.println("子节点修改");
                    break;
            }
        };
        pathChildrenCache.getListenable().addListener(pathChildrenCacheListener);
        // 启动pathChildrenCache
        pathChildrenCache.start();
        System.out.println("已监听子节点变化");
    }

    // 还原状态，删除/node1及其所有子节点，保证测试可反复运行
    private static void resetState() {
        try {
            // zkClient.start(); // 确保连接
            Stat stat = zkClient.checkExists().forPath("/node1");
            if (stat != null) {
                zkClient.delete().deletingChildrenIfNeeded().forPath("/node1");
                System.out.println("还原状态：/node1 及其子节点已删除");
            } else {
                System.out.println("还原状态：/node1 不存在，无需删除");
            }
        } catch (Exception e) {
            System.out.println("还原状态时出错：" + e.getMessage());
        } /*finally {
            zkClient.close();
        }*/
    }
}
