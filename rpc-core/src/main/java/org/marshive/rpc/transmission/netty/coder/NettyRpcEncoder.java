package org.marshive.rpc.transmission.netty.coder;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;
import lombok.extern.slf4j.Slf4j;
import org.marshive.rpc.compressor.Compressor;
import org.marshive.rpc.constant.RpcConstant;
import org.marshive.rpc.dto.RpcMsg;
import org.marshive.rpc.serializer.Serializer;
import org.marshive.rpc.spi.ExtensionLoaderManager;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

/**
 *  RPC 编码器，负责按自定义 RPC 协议格式组装数据，变成二进制字节流。
 *  <p>DIY-RPC 协议格式如下：消息头 16 字节（元数据） + 消息体 N 字节（数据）。<p/>
 *  <p>消息头(16) = 魔数(4) + 版本号(1) + 消息总长度(4) + 消息类型(1) + 序列化方式(1) + 压缩方式(1) + 消息ID(4)。<p/>
 *
 * @see RpcMsg
 * @author Qhbee
 */
@Slf4j
public class NettyRpcEncoder extends MessageToByteEncoder<RpcMsg> {
    // 定义消息总长度字段的长度（以字节为单位）
    public static final int MSG_TOTAL_LEN_FIELD_LEN = 4;
    // 消息总长度字段的索引位置：魔数(4) + 版本号(1)
    public static final int MSG_TOTAL_LEN_FIELD_OFFSET = 5;
    private static final AtomicInteger ID_GEN = new AtomicInteger(0);

    /**
     * 编码方法：
     * 保持 protected，既能被 Netty 框架调用，也不会暴露给外部，符合设计初衷。
     * protected 只允许子类重写，本包和子类访问，防止外部误用，保证框架的封装性和安全性。
     * 只需继承并实现（重写）这两个方法即可，外部代码不应该直接调用，所以不需要 public。
     * 只要把自定义的 Handler/Encoder/Decoder 加入 pipeline，Netty 会自动调用 encode/decode，无需关心调用细节。
     * 
     * @param ctx Channel 上下文，包含 Channel 相关信息
     * @param rpcMsg 要编码的 RPC 消息对象
     * @param out 输出缓冲区，与当前 Channel 绑定，写入的数据会自动发送到 Channel
     */
    @Override
    protected void encode(ChannelHandlerContext ctx, RpcMsg rpcMsg, ByteBuf out) throws Exception {
        // 注意：每次调用 encode 方法时，Netty 都会为每个 RpcMsg 单独调用一次
        // 所以这里处理的是一个 RpcMsg，不会出现"同时来了几个 RpcMsg"的情况
        // 如果有多个 RpcMsg 需要发送，Netty 会逐个调用 encode 方法
        log.debug("准备编码 RpcMsg，字节长度: {}", out.writableBytes());

        out.writeBytes(RpcConstant.RPC_MSG_MAGIC_CODE);
        out.writeByte(rpcMsg.getVersion().getCode());

        // 往右挪动4位, 给消息长度腾出空间
        out.writerIndex(out.writerIndex() + MSG_TOTAL_LEN_FIELD_LEN);

        out.writeByte(rpcMsg.getMsgType().getCode());
        out.writeByte(rpcMsg.getSerializationType().getCode());
        out.writeByte(rpcMsg.getCompressionType().getCode());
        out.writeInt(ID_GEN.getAndIncrement());

        int msgLen = RpcConstant.RPC_MSG_HEADER_LEN;
        // 不是心跳消息且有数据
        if (!rpcMsg.getMsgType().isHeartbeat() && !Objects.isNull(rpcMsg.getData())) {
            // 序列化+压缩 数据部分
            byte[] data = data2Bytes(rpcMsg);
            out.writeBytes(data);
            msgLen += data.length;
        }

        // 记录当前结束位置的写指针
        int curIdx = out.writerIndex();
        // 写指针倒回去写消息总长度
        out.writerIndex(curIdx - msgLen + MSG_TOTAL_LEN_FIELD_OFFSET);
        out.writeInt(msgLen);
        // 写指针返回结束位置
        out.writerIndex(curIdx);
    }

    private byte[] data2Bytes(RpcMsg rpcMsg) {
        // 序列化
        String serializationName = rpcMsg.getSerializationType().getName();
        Serializer serializer = ExtensionLoaderManager.getLoader(Serializer.class).getInstance(serializationName);
        byte[] serializedData = serializer.serialize(rpcMsg.getData());

        // 压缩
        String compressionName = rpcMsg.getCompressionType().getName();
        Compressor compressor = ExtensionLoaderManager.getLoader(Compressor.class).getInstance(compressionName);
        return compressor.compress(serializedData);
    }
}
