package org.marshive.client;

import org.marshive.client.service.ItemServiceHandler;
import org.marshive.client.service.TestServiceHandler;
import org.marshive.client.service.UserServiceHandler;
import org.marshive.client.util.ClientUtils;

/**
 * @author Qhbee
 */
public class ClientApp {
    private static boolean running = true;

    public static void main(String[] args) {
        System.out.println("客户端启动");
        // TODO：目前是懒加载，感觉可以改为一启动就连接 zk 和服务端
        while (running) {
            mainMenu();
        }
        // TODO: 关闭未释放资源，和 zk 连接，还有和服务端的 channel
        System.out.println("客户端关闭");
    }

    private static void mainMenu() {
        System.out.println("\n主菜单: 1-用户服务 2-商品服务 3-系统性能测试服务 0-返回 -1-退出");
        int serviceType = ClientUtils.nextInt();
        
        switch (serviceType) {
            case 1:
                // 用户服务
                if (UserServiceHandler.handleUserService()) {
                    running = false;
                }
                break;
            case 2:
                // 商品服务
                if (ItemServiceHandler.handleItemService()) {
                    running = false;
                }
                break;
            case 3:
                // 系统性能测试服务
                if (TestServiceHandler.handleTestService()) {
                    running = false;
                }
                break;
            case 0:
                // 返回上一级（主菜单无上一级）
                break;
            case -1:
                running = false;
                break;
            default:
                System.out.println("无效选择");
        }
    }
}
