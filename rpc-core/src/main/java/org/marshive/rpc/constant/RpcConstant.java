package org.marshive.rpc.constant;

/**
 * RPC 常量（默认值）
 *
 * @author Qhbee
 **/
public class RpcConstant {
    // TODO: 应该写一个配置文件，从配置文件中读取？
    // 默认服务器端口
    public static final int DEFAULT_SERVER_PORT = 8888;

    // 默认 ZooKeeper 相关常量
    public static final String DEFAULT_ZK_IP = "127.0.0.1";
    public static final int DEFAULT_ZK_PORT = 2181;
    public static final String ZK_RPC_ROOT_PATH = "/diy-rpc";
}
