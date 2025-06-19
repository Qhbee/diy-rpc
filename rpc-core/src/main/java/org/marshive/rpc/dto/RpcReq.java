package org.marshive.rpc.dto;

import cn.hutool.core.util.StrUtil;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;


/**
 * @author Qhbee
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RpcReq implements Serializable {
    private static final long serialVersionUID = 1L;

    private String reqId;
    private String interfaceName;
    private String methodName;
    private Object[] params;
    private Class<?>[] paramTypes;

    // Vip、Admin
    private String group;
    // Impl1、Impl2
    private String version;

    public String rpcServiceName() {
        return getInterfaceName()
                + StrUtil.blankToDefault(getGroup(), StrUtil.EMPTY)
                + StrUtil.blankToDefault(getVersion(), StrUtil.EMPTY);
    }

    // UserService -> VipUserServiceImpl1.getUser()
    //             -> VipUserServiceImpl2.getUser()
    //             -> AdminUserServiceImpl1.getUser()
    //             -> AdminUserServiceImpl2.getUser()
}
