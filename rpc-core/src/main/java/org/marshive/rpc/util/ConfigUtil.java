package org.marshive.rpc.util;

import cn.hutool.core.io.resource.ResourceUtil;
import cn.hutool.setting.dialect.Props;
import org.marshive.rpc.config.RpcConfig;

/**
 * @author Qhbee
 **/
public class ConfigUtil {
    private static final String CONFIG_FILE_NAME = "rpc-config.properties";
    private static RpcConfig rpcConfig;

    public static RpcConfig getRpcConfig() {
        if (rpcConfig == null) {
            loadRpcConfig();
        }

        return rpcConfig;
    }

    private static void loadRpcConfig() {
        if (ResourceUtil.getResource(CONFIG_FILE_NAME) == null) {
            rpcConfig = new RpcConfig();
            return;
        }

        Props props = new Props(CONFIG_FILE_NAME);
        if (props.isEmpty()) {
            rpcConfig = new RpcConfig();
            return;
        }

        rpcConfig = props.toBean(RpcConfig.class);
    }

    // TODO: 支持热更新
}
