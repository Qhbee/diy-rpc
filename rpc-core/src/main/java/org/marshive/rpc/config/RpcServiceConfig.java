package org.marshive.rpc.config;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

// TODO: 感觉客户端可能也需要有自己的服务配置类
/**
 * Rpc服务配置类，只在服务端使用。
 * 一个具体服务实体类对应一个配置。
 *
 * @author Qhbee
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RpcServiceConfig {
    // 具体的服务实现类的一个对象
    private Object service;
    private String group = "";
    private String version = "";

    public RpcServiceConfig(Object service) {
        this.service = service;
    }

    /**
     * 获取该服务实现类对应的 RPC 服务名称列表
     * （RPC 服务名称 = 接口名称 + 组名 + 版本号）
     * @return  RPC 服务名称列表
     */
    public List<String> rpcServiceNames() {
        return interfaceNames().stream()
            .map(interfaceName -> interfaceName + getGroup() + getVersion())
            .collect(Collectors.toList());
    }

    /**
     * 获取该服务实现类实现的服务接口名称列表
     * （一个服务实现类可能实现多个服务接口）
     * @return 接口名称列表
     */
    private List<String> interfaceNames() {
        return Arrays.stream(service.getClass().getInterfaces())
            .map(Class::getCanonicalName)
            .collect(Collectors.toList());
    }
}
