package org.marshive.client;

import org.marshive.api.User;
import org.marshive.api.UserService;
import org.marshive.client.proxy.UserServiceProxy;
import org.marshive.rpc.transmission.RpcClient;
import org.marshive.rpc.transmission.socket.SocketRpcClient;

import java.util.Scanner;

/**
 * @author Qhbee
 */
public class ClientApp {
    public static void main(String[] args) {
        System.out.println("客户端启动");

        Scanner scanner = new Scanner(System.in);
        // 服务端地址
        RpcClient rpcClient = new SocketRpcClient("127.0.0.1", 8888);
        UserService userService = new UserServiceProxy(rpcClient);

        long id = 0L;
        do {
            System.out.println("请输入id（1~4之间整数），输入-1退出");
            try {
                id = scanner.nextLong();
            } catch (Exception e) {
                // 清除错误输入
                scanner.next();
            }
            if (1 <= id && id <= 4) {
                User user = userService.getUser(id);
                System.out.println(user);
            } else {
                System.out.println("输入无效！");
            }
        } while (id != -1L);
        System.out.println("客户端关闭");
    }
}
