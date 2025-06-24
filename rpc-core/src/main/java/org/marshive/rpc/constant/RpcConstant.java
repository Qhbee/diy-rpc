package org.marshive.rpc.constant;

import java.nio.charset.StandardCharsets;

/**
 * RPC 常量（默认值）
 *
 * @author Qhbee
 **/
public class RpcConstant {
    // TODO: 应该写一个配置文件，从配置文件中读取？
    // TODO: 或者考虑用一个全局的 Map 来存储 ip, port 和其他配置信息
    // 默认服务器端口（目前无法满足一台机器开两个服务）
    public static final int DEFAULT_SERVER_PORT = 8888;

    // 默认 ZooKeeper 相关常量
    public static final String DEFAULT_ZK_IP = "127.0.0.1";
    public static final int DEFAULT_ZK_PORT = 2181;
    public static final String ZK_RPC_ROOT_PATH = "/diy-rpc";

    // Netty 实现 RPC 相关常量
    public static final String NETTY_RPC_KEY = "NettyRpcResp";
    // 注意：magic code 必须是 4 个字节
    public static final byte[] RPC_MSG_MAGIC_CODE = "bRPC".getBytes(StandardCharsets.US_ASCII);
    public static final int RPC_MSG_HEADER_LEN = 16;
    public static final int RPC_MSG_MAX_TOTAL_LEN = 8 * 1024 * 1024;

}
