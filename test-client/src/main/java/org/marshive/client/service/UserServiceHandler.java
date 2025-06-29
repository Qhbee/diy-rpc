package org.marshive.client.service;

import org.marshive.api.User;
import org.marshive.api.UserService;
import org.marshive.client.util.ClientUtils;
import org.marshive.rpc.util.ProxyUtil;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 用户服务处理器
 * 
 * @author Qhbee
 */
public class UserServiceHandler {
    
    /**
     * 处理用户服务菜单
     */
    public static boolean handleUserService() {
        while (true) {
            System.out.println("\n用户服务: 1-普通 2-vip 3-超级vip 4-管理员 5-超级管理员 6-测试对普通限流 0-返回 -1-退出");
            int userType = ClientUtils.nextInt();
            
            if (ClientUtils.shouldReturn(userType)) {
                return false;
            }
            if (ClientUtils.shouldExit(userType)) {
                return true;
            }
            
            UserService userService = getUserServiceByType(userType);
            if (userService == null) {
                System.out.println("无效选择");
                continue;
            }
            
            if (userType == 6) {
                // 限流测试
                testRateLimit(userService);
                continue;
            }
            
            // 其他用户操作
            if (handleUserOperations(userService)) {
                // 退出
                return true;
            }
        }
    }
    
    /**
     * 根据类型获取用户服务
     */
    private static UserService getUserServiceByType(int userType) {
        switch (userType) {
            case 1:
            case 6:
                return ProxyUtil.getProxy(UserService.class);
            case 2:
                return ProxyUtil.getProxy(UserService.class, "vip", "1.0.0");
            case 3:
                return ProxyUtil.getProxy(UserService.class, "vip", "2.0.0");
            case 4:
                return ProxyUtil.getProxy(UserService.class, "admin", "1.0.0");
            case 5:
                return ProxyUtil.getProxy(UserService.class, "admin", "2.0.0");
            default:
                return null;
        }
    }
    
    /**
     * 处理用户操作
     */
    private static boolean handleUserOperations(UserService userService) {
        while (true) {
            System.out.println("请输入用户id（1~4），0返回，-1退出");
            long id = ClientUtils.nextLong();
            
            if (ClientUtils.shouldReturn((int) id)) {
                return false;
            }
            if (ClientUtils.shouldExit((int) id)) {
                return true;
            }
            
            if (1 <= id && id <= 4) {
                try {
                    User user = userService.getUser(id);
                    System.out.println(user);
                } catch (Exception e) {
                    System.out.println("获取用户失败: " + e.getMessage());
                }
            } else {
                System.out.println("输入无效！");
            }
        }
    }
    
    /**
     * 测试限流功能
     */
    private static void testRateLimit(UserService userService) {
        System.out.println("开始限流测试...");
        ExecutorService executorService = Executors.newFixedThreadPool(20);
        
        for (int i = 0; i < 20; i++) {
            final int threadId = i;
            executorService.execute(() -> {
                try {
                    User user = userService.getUser(0L);
                    System.out.println("线程" + threadId + ": " + user);
                } catch (Exception e) {
                    System.out.println("线程" + threadId + " 请求失败: " + e.getMessage());
                }
            });
        }
        
        executorService.shutdown();
        System.out.println("限流测试结束");
    }
} 