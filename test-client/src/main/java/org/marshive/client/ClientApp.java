package org.marshive.client;

import cn.hutool.core.util.StrUtil;
import org.marshive.api.Item;
import org.marshive.api.ItemService;
import org.marshive.api.User;
import org.marshive.api.UserService;
import org.marshive.client.util.ProxyUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * @author Qhbee
 */
public class ClientApp {
    private static final Scanner SCANNER = new Scanner(System.in);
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
        System.out.println("\n主菜单: 1-UserService 2-ItemService 0-返回 -1-退出");
        int serviceType = nextInt();
        switch (serviceType) {
            case 1:
                userMenu();
                break;
            case 2:
                itemMenu();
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

    private static void userMenu() {
        while (true) {
            System.out.println("\n用户服务: 1-普通 2-vip 3-超级vip 4-管理员 5-超级管理员 6-测试对普通限流 0-返回 -1-退出");
            int userType = nextInt();
            if (userType == 0) { return; }
            if (userType == -1) { running = false; return; }
            UserService userService;
            switch (userType) {
                case 1:
                    userService = ProxyUtil.getProxy(UserService.class);
                    break;
                case 2:
                    userService = ProxyUtil.getProxy(UserService.class, "vip", "1.0.0");
                    break;
                case 3:
                    userService = ProxyUtil.getProxy(UserService.class, "vip", "2.0.0");
                    break;
                case 4:
                    userService = ProxyUtil.getProxy(UserService.class, "admin", "1.0.0");
                    break;
                case 5:
                    userService = ProxyUtil.getProxy(UserService.class, "admin", "2.0.0");
                    break;
                case 6:
                    userService = ProxyUtil.getProxy(UserService.class);
                    ExecutorService executorService = Executors.newFixedThreadPool(20);
                    for (int i = 0; i < 20; i++) {
                        executorService.execute(() -> {
                            User user = userService.getUser(0L);
                            System.out.println(user);
                        });
                    }
                    System.out.println("限流测试结束");
                    continue;
                default:
                    System.out.println("无效选择");
                    continue;
            }
            while (true) {
                System.out.println("请输入用户id（1~4），0返回，-1退出");
                long id = nextLong();
                if (id == 0) { break; }
                if (id == -1) { running = false; return; }
                if (1 <= id && id <= 4) {
                    User user = userService.getUser(id);
                    System.out.println(user);
                } else {
                    System.out.println("输入无效！");
                }
            }
        }
    }

    private static void itemMenu() {
        ItemService itemService = ProxyUtil.getProxy(ItemService.class);
        while (true) {
            System.out.println("\n商品服务: 1-查单个 2-查多个 3-按名称查 4-条件查 5-新增 6-修改 7-删除 8-异步查多个 0-返回 -1-退出");
            int op = nextInt();
            if (op == 0) { return; }
            if (op == -1) { running = false; return; }
            switch (op) {
                case 1:
                    handleGetItem(itemService);
                    break;
                case 2:
                    handleGetItemsByIds(itemService);
                    break;
                case 3:
                    handleGetByName(itemService);
                    break;
                case 4:
                    handleQueryItems(itemService);
                    break;
                case 5:
                    handleAddItem(itemService);
                    break;
                case 6:
                    handleUpdateItem(itemService);
                    break;
                case 7:
                    handleDeleteItem(itemService);
                    break;
                case 8:
                    handleGetItemsByIdsAsync(itemService);
                    break;
                default:
                    System.out.println("无效操作");
            }
        }
    }

    private static void handleGetItem(ItemService itemService) {
        System.out.println("请输入商品id，0返回，-1退出:");
        long id = nextLong();
        if (id == 0) { return; }
        if (id == -1) { running = false; return; }
        Item item = itemService.getItem(id);
        System.out.println(item);
    }

    private static void handleGetItemsByIds(ItemService itemService) {
        System.out.println("请输入商品id列表（英文逗号分隔），0返回，-1退出:");
        SCANNER.nextLine();
        String getLine = SCANNER.nextLine();
        if ("0".equals(getLine.trim())) { return; }
        if ("-1".equals(getLine.trim())) { running = false; return; }
        String[] parts = getLine.split(StrUtil.COMMA);
        List<Long> ids = new ArrayList<>();
        for (String part : parts) {
            try { ids.add(Long.parseLong(part.trim())); } catch (Exception ignored) {}
        }
        List<Item> items = itemService.getItemsByIds(ids);
        System.out.println(items);
    }

    private static void handleGetByName(ItemService itemService) {
        System.out.println("请输入商品名称关键词，0返回，-1退出:");
        SCANNER.nextLine();
        String name = SCANNER.nextLine();
        if ("0".equals(name.trim())) { return; }
        if ("-1".equals(name.trim())) { running = false; return; }
        System.out.println(itemService.getByName(name));
    }

    private static void handleQueryItems(ItemService itemService) {
        System.out.println("请输入分类(可为空)，0返回，-1退出:");
        SCANNER.nextLine();
        String category = SCANNER.nextLine();
        if ("0".equals(category.trim())) { return; }
        if ("-1".equals(category.trim())) { running = false; return; }
        System.out.println("请输入最小价格(可为空):");
        String minStr = SCANNER.nextLine();
        if ("0".equals(minStr.trim())) { return; }
        if ("-1".equals(minStr.trim())) { running = false; return; }
        System.out.println("请输入最大价格(可为空):");
        String maxStr = SCANNER.nextLine();
        if ("0".equals(maxStr.trim())) { return; }
        if ("-1".equals(maxStr.trim())) { running = false; return; }
        Double min = StrUtil.isBlank(minStr) ? null : Double.parseDouble(minStr);
        Double max = StrUtil.isBlank(maxStr) ? null : Double.parseDouble(maxStr);
        List<Item> result = itemService.queryItems(StrUtil.isBlank(category) ? null : category, min, max);
        System.out.println(result);
    }

    private static void handleAddItem(ItemService itemService) {
        System.out.println("请输入商品信息(id,name,price,category,stock) 用英文逗号分隔，0返回，-1退出:");
        SCANNER.nextLine();
        String addLine = SCANNER.nextLine();
        if ("0".equals(addLine.trim())) { return; }
        if ("-1".equals(addLine.trim())) { running = false; return; }
        String[] addParts = addLine.split(StrUtil.COMMA);
        if (addParts.length == 5) {
            try {
                Item addItem = Item.builder()
                        .id(Long.parseLong(addParts[0].trim()))
                        .name(addParts[1].trim())
                        .price(Double.parseDouble(addParts[2].trim()))
                        .category(addParts[3].trim())
                        .stock(Integer.parseInt(addParts[4].trim()))
                        .build();
                boolean addRes = itemService.addItem(addItem);
                System.out.println("新增结果: " + addRes);
            } catch (Exception e) {
                System.out.println("输入格式有误");
            }
        } else {
            System.out.println("输入格式有误");
        }
    }

    private static void handleUpdateItem(ItemService itemService) {
        System.out.println("请输入要修改的商品信息(id,name,price,category,stock) 用英文逗号分隔，0返回，-1退出:");
        SCANNER.nextLine();
        String updateLine = SCANNER.nextLine();
        if ("0".equals(updateLine.trim())) { return; }
        if ("-1".equals(updateLine.trim())) { running = false; return; }
        String[] updParts = updateLine.split(StrUtil.COMMA);
        if (updParts.length == 5) {
            try {
                Item updItem = Item.builder()
                        .id(Long.parseLong(updParts[0].trim()))
                        .name(updParts[1].trim())
                        .price(Double.parseDouble(updParts[2].trim()))
                        .category(updParts[3].trim())
                        .stock(Integer.parseInt(updParts[4].trim()))
                        .build();
                boolean updRes = itemService.updateItem(updItem);
                System.out.println("修改结果: " + updRes);
            } catch (Exception e) {
                System.out.println("输入格式有误");
            }
        } else {
            System.out.println("输入格式有误");
        }
    }

    private static void handleDeleteItem(ItemService itemService) {
        System.out.println("请输入要删除的商品id，0返回，-1退出:");
        long delId = nextLong();
        if (delId == 0) { return; }
        if (delId == -1) { running = false; return; }
        boolean delRes = itemService.deleteItem(delId);
        System.out.println("删除结果: " + delRes);
    }

    private static void handleGetItemsByIdsAsync(ItemService itemService) {
        System.out.println("请输入商品id列表（英文逗号分隔），0返回，-1退出:");
        SCANNER.nextLine();
        String getLine = SCANNER.nextLine();
        if ("0".equals(getLine.trim())) { return; }
        if ("-1".equals(getLine.trim())) { running = false; return; }
        String[] parts = getLine.split(StrUtil.COMMA);
        List<Long> ids = new ArrayList<>();
        for (String part : parts) {
            try { ids.add(Long.parseLong(part.trim())); } catch (Exception ignored) {}
        }
        
        System.out.println("开始异步查询...");
        long startTime = System.currentTimeMillis();
        
        try {
            // 调用异步方法
            Future<List<Item>> future = itemService.getItemsByIdsAsyncForClient(ids);
            
            System.out.println("异步查询已提交，等待结果...");
            
            // 等待结果，设置5秒超时
            List<Item> items = future.get(5, java.util.concurrent.TimeUnit.SECONDS);
            
            long endTime = System.currentTimeMillis();
            System.out.println("异步查询完成，耗时: " + (endTime - startTime) + "ms");
            System.out.println("查询结果: " + items);
            
        } catch (java.util.concurrent.TimeoutException e) {
            System.out.println("异步查询超时（5秒）");
        } catch (Exception e) {
            System.out.println("异步查询失败: " + e.getMessage());
        }
    }

    private static int nextInt() {
        while (true) {
            try {
                return SCANNER.nextInt();
            } catch (Exception e) {
                SCANNER.nextLine();
                System.out.println("请输入数字");
            }
        }
    }

    private static long nextLong() {
        while (true) {
            try {
                return SCANNER.nextLong();
            } catch (Exception e) {
                SCANNER.nextLine();
                System.out.println("请输入数字");
            }
        }
    }
}
