package org.marshive.rpc.config;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * RPC 配置类
 * @author Qhbee
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RpcConfig {
    private String serialization = "kryo";
    private String compression = "gzip";

    // TODO: 后续可以完善的功能
    /*
    private String loadBalance = "roundRobin";

    private RegistryConfig registry;

    private String protocol = "netty";
    private ProtocolConfig protocolConfig;


    // ... 其他全局配置
    @Data
    public class RegistryConfig {
        private String type = "zookeeper";
        private String address;
        private String loadBalancer = "random"; // 针对该注册中心
        // ... 其他注册中心参数
    }

    @Data
    public class ProtocolConfig {
        // 通用协议参数
        // 可选：协议专属参数
        private NettyConfig netty;
        private Http2Config http2;
        // ...
    }

    @Data
    public class NettyConfig {
        private byte version;
        private int port;
        private int bossThreads;
        // ...
    }

    @Data
    public class Http2Config {
        private byte version;
        private int port;
        private int maxFrameSize;
        // ...
    }*/
}
