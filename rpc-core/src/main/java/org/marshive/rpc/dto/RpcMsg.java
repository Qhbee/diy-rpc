package org.marshive.rpc.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.marshive.rpc.enums.CompressionType;
import org.marshive.rpc.enums.MsgType;
import org.marshive.rpc.enums.SerializationType;
import org.marshive.rpc.enums.VersionType;

import java.io.Serializable;

/**
 * RPC 报文类
 * <p>DIY-RPC 协议格式如下：消息头 16 字节（元数据） + 消息体 N 字节（数据）。<p/>
 * <p>消息头 = 魔数 + 版本号 + 消息总长度 + 消息类型 + 序列化方式 + 压缩方式 + 消息ID。<p/>
 * <p>魔数：4 字节，用于识别消息头，防止数据包错误。<p/>
 * <p>版本号：1 字节，标识RPC协议的版本，以备兼容升级。<p/>
 * <p>消息总长度：4 字节，标识消息的长度，32 位整型，最大支持 4G。<p/>
 * <p>消息类型：1 字节，标识消息类型，区分请求消息, 还是心跳消息。<p/>
 * <p>序列化方式：1 字节，标识序列化方式，比如是 Java 自带序列化，还是 json、kyro 等其他序列化方式。<p/>
 * <p>压缩方式：1 字节，标识压缩方式，标识数据压缩的类型, 比如使用gzip压缩, 还是其他压缩方式。<p/>
 * <p>消息ID：4 字节，标识消息ID，32 位整型。<p/>
 *
 * @author Qhbee
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RpcMsg implements Serializable {
    private static final long serialVersionUID = 1L;
    // 遵循定义的 RPC 协议
    // header
    private Integer msgId;
    private VersionType version;
    private MsgType msgType;
    private SerializationType serializationType;
    private CompressionType compressionType;
    // body
    private Object data;
}
