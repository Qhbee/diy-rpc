package org.marshive.rpc.transmission.netty.coder;

import cn.hutool.core.util.ArrayUtil;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.LengthFieldBasedFrameDecoder;
import lombok.extern.slf4j.Slf4j;
import org.marshive.rpc.compressor.Compressor;
import org.marshive.rpc.constant.RpcConstant;
import org.marshive.rpc.dto.RpcMsg;
import org.marshive.rpc.dto.RpcReq;
import org.marshive.rpc.dto.RpcResp;
import org.marshive.rpc.enums.CompressionType;
import org.marshive.rpc.enums.MsgType;
import org.marshive.rpc.enums.SerializationType;
import org.marshive.rpc.enums.VersionType;
import org.marshive.rpc.exception.RpcException;
import org.marshive.rpc.serializer.Serializer;
import org.marshive.rpc.spi.ExtensionLoaderManager;

/**
 * RPC 解码器，负责协议解析（包含分帧），从二进制字节流得到一帧一帧的数据，解决 TCP 粘包、半包问题。
 * <p>DIY-RPC 协议格式如下：消息头 16 字节（元数据） + 消息体 N 字节（数据）。<p/>
 * <p>消息头(16) = 魔数(4) + 版本号(1) + 消息总长度(4) + 消息类型(1) + 序列化方式(1) + 压缩方式(1) + 消息ID(4)。<p/>
 * ------------------------------------------------------------------------
 * <p>LengthFieldBasedFrameDecoder 也继承了 ByteToMessageDecoder<p/>
 *
 * @see RpcMsg
 * @see LengthFieldBasedFrameDecoder
 * @author Qhbee
 **/
@Slf4j
public class NettyRpcDecoder extends LengthFieldBasedFrameDecoder {

    /**
     * <pre>
     * 允许的最大帧长度  maxFrameLength      =  8 * 1024 * 1024
     * 总长度字段偏移量  lengthFieldOffset   =  5  （长度域位于发送的字节数组中的下标）
     * 总长度字段的长度  lengthFieldLength   =  4
     * 长度调整值（负）  lengthAdjustment    = -9  （ HDR1+LENGTH 的长度，取负数)
     * 从头跳过的字节数  initialBytesToStrip =  0  （表示在原有消息的基础上从头跳过几个字节）
     *
     * MSG = HDR1(5=1+4) + Length(4) + HDR2(7=1+1+1+4) + Actual Content(len)
     * +------+--------+------+----------------+
     * | HDR1 | LENGTH | HDR2 | Actual Content |
     * |  5B  |   4B   |  7B  |      lenB      |
     * +------+--------+------+----------------+
     * C------A--------B------+----------------D
     *
     * 1. 从消息开头偏移 lengthFieldOffset 长度，到达 A 位置
     * 2. 再从 A 位置读取 lengthFieldLength 长度，到达 B 位置，内容是数据长度 len
     * 3. 再从 B 位置读取 (len + lengthAdjustment) 长度，达到 D 位置（结尾位置）
     * 4. 从消息开头跳过 initialBytesToStrip 长度到达 C 位置
     * 5. 将 C 位置 - D 位置之间的内容传送给接下来的处理器进行后续处理
     * </pre>
     * @see LengthFieldBasedFrameDecoder
     */
    public NettyRpcDecoder() {
        super(RpcConstant.RPC_MSG_MAX_TOTAL_LEN, 5, 4, -9, 0);
    }

    /**
     * 解码方法：
     * 保持 protected，既能被 Netty 框架调用，也不会暴露给外部，符合设计初衷。
     * protected 只允许子类重写，本包和子类访问，防止外部误用，保证框架的封装性和安全性。
     * 只需继承并实现（重写）这两个方法即可，外部代码不应该直接调用，所以不需要 public。
     * 只要把自定义的 Handler/Encoder/Decoder 加入 pipeline，Netty 会自动调用 encode/decode，无需关心调用细节。
     *
     * @param ctx Channel 上下文，包含 Channel 相关信息
     * @param in 输入缓冲区，与当前 Channel 绑定，包含从 Channel 接收到的原始字节数据
     * @return 解码后的 RpcMsg 对象，如果数据不足则返回 null
     * @throws Exception 解码过程中的异常
     */
    @Override
    protected Object decode(ChannelHandlerContext ctx, ByteBuf in) throws Exception {
        log.debug("缓冲区接收到字节流，准备分帧，字节长度: {}", in.readableBytes());

        // 根据协议里的“长度字段”自动从字节流中切分出一帧（frame），每次 super.decode 返回的就是一帧完整的消息数据（ByteBuf）。
        // LengthFieldBasedFrameDecoder 会自动处理半包和粘包问题：
        // - 半包：数据不足时返回 null，等待更多数据
        // - 粘包：数据多余时只处理一帧，剩余数据保留到下次处理
        ByteBuf frame = (ByteBuf) super.decode(ctx, in);
        
        // 关键检查：如果 super.decode 返回 null，说明数据不足以构成一个完整的帧
        // 此时应该返回 null，让 Netty 框架等待更多数据到达
        if (frame == null) {
            log.debug("数据不足以构成完整帧，等待更多数据");
            return null;
        }
        log.debug("成功分帧");
        
        // 按帧读取数据
        return decodeFrame(frame);
    }

    private Object decodeFrame(ByteBuf frame) {
        log.debug("准备解码 RpcMsg，字节长度: {}", frame.readableBytes());
        readAndCheckMagicCode(frame);

        byte versionCode = frame.readByte();
        VersionType version = VersionType.from(versionCode);

        int msgLen = frame.readInt();

        byte msgTypeCode = frame.readByte();
        MsgType msgType = MsgType.from(msgTypeCode);
        Class<?> targetClazz = checkMsgTypeAndGetTargetClazz(msgType);

        byte serializationTypeCode = frame.readByte();
        SerializationType serializationType = SerializationType.from(serializationTypeCode);
        String serializationName = serializationType.getName();
        Serializer serializer = ExtensionLoaderManager.getLoader(Serializer.class).getInstance(serializationName);

        byte compressionTypeCode = frame.readByte();
        CompressionType compressionType = CompressionType.from(compressionTypeCode);
        String compressionName = compressionType.getName();
        Compressor compressor = ExtensionLoaderManager.getLoader(Compressor.class).getInstance(compressionName);

        int msgId = frame.readInt();

        int rawBytesDataLen = msgLen - RpcConstant.RPC_MSG_HEADER_LEN;
        if (rawBytesDataLen < 0) {
            throw new RpcException("rpc消息数据部分长度异常");
        }
        byte[] rawBytesData = new byte[rawBytesDataLen];
        frame.readBytes(rawBytesData);
        Object data = parseData(rawBytesData, targetClazz, compressor, serializer);

        return RpcMsg.builder()
                .msgId(msgId)
                .msgType(msgType)
                .version(version)
                .compressionType(compressionType)
                .serializationType(serializationType)
                .data(data)
                .build();
    }

    private void readAndCheckMagicCode(ByteBuf frame) {
        byte[] magicBytes = new byte[RpcConstant.RPC_MSG_MAGIC_CODE.length];
        frame.readBytes(magicBytes);

        if (!ArrayUtil.equals(magicBytes, RpcConstant.RPC_MSG_MAGIC_CODE)) {
            throw new RpcException("rpc魔法值异常:" + new String(magicBytes));
        }
    }

    private Class<?> checkMsgTypeAndGetTargetClazz(MsgType msgType) {
        if (msgType.isReq()) {
            return RpcReq.class;
        } else if (msgType.isResp()){
            return RpcResp.class;
        }else {
            throw new RpcException("不支持的rpc消息类型:" + msgType);
        }
    }

    private <T> T parseData(byte[] data, Class<T> clazz, Compressor compressor, Serializer serializer) {
        if (data.length == 0) {
            return null;
        }
        // 解压
        data = compressor.decompress(data);
        // 反序列化
        return serializer.deserialize(data, clazz);
    }
}
