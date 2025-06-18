package org.marshive.server;

/**
 * @author Qhbee
 */
public class ServerApp {

    public static void main(String[] args) {
        System.out.println("服务端启动");

        boolean flag = true;
        while (flag) {
            try {
                System.out.println("服务端运行中...");
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                flag = false;
                System.out.println("服务端退出");
            }
        }
    }
}
