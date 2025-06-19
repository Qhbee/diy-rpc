package org.marshive.rpc.dto;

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
    private String version;
    private String group;

    // UserService -> CommonUserServiceImpl1.getUser()
    //             -> CommonUserServiceImpl2.getUser()
    //             -> AdminUserServiceImpl1.getUser()
    //             -> AdminUserServiceImpl2.getUser()
}
