package org.marshive.client.util;

import java.util.Scanner;

/**
 * 客户端工具类
 * 
 * @author Qhbee
 */
public class ClientUtils {
    private static final Scanner SCANNER = new Scanner(System.in);
    
    /**
     * 读取整数输入
     */
    public static int nextInt() {
        while (true) {
            try {
                return SCANNER.nextInt();
            } catch (Exception e) {
                SCANNER.nextLine();
                System.out.println("请输入数字");
            }
        }
    }
    
    /**
     * 读取长整数输入
     */
    public static long nextLong() {
        while (true) {
            try {
                return SCANNER.nextLong();
            } catch (Exception e) {
                SCANNER.nextLine();
                System.out.println("请输入数字");
            }
        }
    }
    
    /**
     * 读取字符串输入
     */
    public static String nextLine() {
        SCANNER.nextLine();
        return SCANNER.nextLine();
    }
    
    /**
     * 检查是否退出
     */
    public static boolean shouldExit(int input) {
        return input == -1;
    }
    
    /**
     * 检查是否返回
     */
    public static boolean shouldReturn(int input) {
        return input == 0;
    }
} 