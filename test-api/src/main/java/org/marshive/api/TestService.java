package org.marshive.api;

import org.marshive.rpc.annotation.Async;

import java.util.concurrent.Future;

/**
 * 测试服务接口
 * 专门用于性能测试的标准化服务
 * 
 * @author Qhbee
 */
public interface TestService {
    
    /**
     * 简单测试方法 - 返回输入参数
     * 用于测试基本RPC调用性能，数据量小，主要测试框架开销
     * 
     * @param input 输入参数
     * @return 返回输入参数
     */
    String simpleTest(String input);
    
    /**
     * 对象测试方法 - 返回测试对象
     * 用于测试对象序列化/反序列化性能
     * 
     * @param id 对象ID
     * @return 测试对象
     */
    Item objectTest(Long id);
    
    /**
     * 计算测试方法 - 执行简单计算
     * 用于测试计算密集型操作性能
     * 
     * @return 计算结果
     */
    Long calculateTest();
    
    /**
     * 网络IO测试方法 - 返回指定KB大小的数据
     * 用于测试不同数据量传输性能（网络IO）
     * 
     * @param sizeKb 数据大小（KB）
     * @return 指定大小的测试数据
     */
    String networkIoTest(int sizeKb);
    
    /**
     * 磁盘IO测试方法 - 写入、读取并删除指定大小的临时文件
     * 用于测试磁盘IO对RPC性能的影响
     *
     * @param sizeKb 文件大小（KB）
     */
    void diskIoTest(int sizeKb);
    
    /**
     * 异步简单测试方法
     * 用于测试异步RPC调用性能
     * 
     * @param input 输入参数
     * @return 异步测试响应
     */
    @Async
    Future<String> asyncSimpleTest(String input);
    
    /**
     * 异步对象测试方法
     * 用于测试异步对象序列化/反序列化性能
     * 
     * @param id 用户ID
     * @return 异步测试响应
     */
    @Async
    Future<Item> asyncObjectTest(Long id);
    
    /**
     * 异步计算测试方法
     * 用于测试异步计算密集型操作性能
     * 
     * @return 异步测试响应
     */
    @Async
    Future<Long> asyncCalculateTest();
    
    /**
     * 异步网络IO测试方法
     * 用于测试异步不同数据量传输性能
     * 
     * @param sizeKb 数据大小（KB）
     * @return 异步测试响应
     */
    @Async
    Future<String> asyncNetworkIoTest(int sizeKb);

    /**
     * 异步磁盘IO测试方法
     * @param sizeKb 文件大小（KB）
     */
    @Async
    Future<Void> asyncDiskIoTest(int sizeKb);
} 