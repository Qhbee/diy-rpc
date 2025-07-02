package org.marshive.client.service;

import cn.hutool.core.util.StrUtil;
import org.marshive.api.Item;
import org.marshive.api.ItemService;
import org.marshive.client.util.ClientUtils;
import org.marshive.rpc.util.ProxyUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * 商品服务处理器
 * 
 * @author Qhbee
 */
public class ItemServiceHandler {
    
    /**
     * 处理商品服务菜单
     */
    public static boolean handleItemService() {
        ItemService itemService = ProxyUtil.getProxy(ItemService.class);
        
        while (true) {
            System.out.println("\n商品服务: 1-查单个 2-查多个 3-按名称查 4-条件查 5-新增 6-修改 7-删除");
            System.out.println("\t\t 8-异步查多个 9-异步提醒库存 10-异步举报商品 0-返回 -1-退出");
            int op = ClientUtils.nextInt();
            
            if (ClientUtils.shouldReturn(op)) {
                return false;
            }
            if (ClientUtils.shouldExit(op)) {
                return true;
            }
            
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
                case 9:
                    handleNotifyStockShortage(itemService);
                    break;
                case 10:
                    handleReportItemIssue(itemService);
                    break;
                default:
                    System.out.println("无效操作");
            }
        }
    }
    
    /**
     * 处理查询单个商品
     */
    private static void handleGetItem(ItemService itemService) {
        System.out.println("请输入商品id，0返回，-1退出:");
        long id = ClientUtils.nextLong();
        if (ClientUtils.shouldReturn((int) id)) { return; }
        if (ClientUtils.shouldExit((int) id)) { return; }
        
        try {
            Item item = itemService.getItem(id);
            System.out.println(item);
        } catch (Exception e) {
            System.out.println("查询商品失败: " + e.getMessage());
        }
    }
    
    /**
     * 处理查询多个商品
     */
    private static void handleGetItemsByIds(ItemService itemService) {
        System.out.println("请输入商品id列表（英文逗号分隔），0返回，-1退出:");
        String getLine = ClientUtils.nextLine();
        if ("0".equals(getLine.trim())) { return; }
        if ("-1".equals(getLine.trim())) { return; }
        
        String[] parts = getLine.split(StrUtil.COMMA);
        List<Long> ids = new ArrayList<>();
        for (String part : parts) {
            try { 
                ids.add(Long.parseLong(part.trim())); 
            } catch (Exception ignored) {}
        }
        
        try {
            List<Item> items = itemService.getItemsByIds(ids);
            System.out.println(items);
        } catch (Exception e) {
            System.out.println("查询商品失败: " + e.getMessage());
        }
    }
    
    /**
     * 处理按名称查询商品
     */
    private static void handleGetByName(ItemService itemService) {
        System.out.println("请输入商品名称关键词，0返回，-1退出:");
        String name = ClientUtils.nextLine();
        if ("0".equals(name.trim())) { return; }
        if ("-1".equals(name.trim())) { return; }
        
        try {
            List<Item> items = itemService.getByName(name);
            System.out.println(items);
        } catch (Exception e) {
            System.out.println("按名称查询失败: " + e.getMessage());
        }
    }
    
    /**
     * 处理条件查询商品
     */
    private static void handleQueryItems(ItemService itemService) {
        System.out.println("请输入分类(可为空)，0返回，-1退出:");
        String category = ClientUtils.nextLine();
        if ("0".equals(category.trim())) { return; }
        if ("-1".equals(category.trim())) { return; }
        
        System.out.println("请输入最小价格(可为空):");
        String minStr = ClientUtils.nextLine();
        if ("0".equals(minStr.trim())) { return; }
        if ("-1".equals(minStr.trim())) { return; }
        
        System.out.println("请输入最大价格(可为空):");
        String maxStr = ClientUtils.nextLine();
        if ("0".equals(maxStr.trim())) { return; }
        if ("-1".equals(maxStr.trim())) { return; }
        
        Double min = StrUtil.isBlank(minStr) ? null : Double.parseDouble(minStr);
        Double max = StrUtil.isBlank(maxStr) ? null : Double.parseDouble(maxStr);
        
        try {
            List<Item> result = itemService.queryItems(StrUtil.isBlank(category) ? null : category, min, max);
            System.out.println(result);
        } catch (Exception e) {
            System.out.println("条件查询失败: " + e.getMessage());
        }
    }
    
    /**
     * 处理新增商品
     */
    private static void handleAddItem(ItemService itemService) {
        System.out.println("请输入商品信息(id,name,price,category,stock) 用英文逗号分隔，0返回，-1退出:");
        String addLine = ClientUtils.nextLine();
        if ("0".equals(addLine.trim())) { return; }
        if ("-1".equals(addLine.trim())) { return; }
        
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
                System.out.println("输入格式有误或新增失败: " + e.getMessage());
            }
        } else {
            System.out.println("输入格式有误");
        }
    }
    
    /**
     * 处理修改商品
     */
    private static void handleUpdateItem(ItemService itemService) {
        System.out.println("请输入要修改的商品信息(id,name,price,category,stock) 用英文逗号分隔，0返回，-1退出:");
        String updateLine = ClientUtils.nextLine();
        if ("0".equals(updateLine.trim())) { return; }
        if ("-1".equals(updateLine.trim())) { return; }
        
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
                System.out.println("输入格式有误或修改失败: " + e.getMessage());
            }
        } else {
            System.out.println("输入格式有误");
        }
    }
    
    /**
     * 处理删除商品
     */
    private static void handleDeleteItem(ItemService itemService) {
        System.out.println("请输入要删除的商品id，0返回，-1退出:");
        long delId = ClientUtils.nextLong();
        if (ClientUtils.shouldReturn((int) delId)) { return; }
        if (ClientUtils.shouldExit((int) delId)) { return; }
        
        try {
            boolean delRes = itemService.deleteItem(delId);
            System.out.println("删除结果: " + delRes);
        } catch (Exception e) {
            System.out.println("删除失败: " + e.getMessage());
        }
    }
    
    /**
     * 处理异步查询多个商品
     */
    private static void handleGetItemsByIdsAsync(ItemService itemService) {
        System.out.println("请输入商品id列表（英文逗号分隔），0返回，-1退出:");
        String getLine = ClientUtils.nextLine();
        if ("0".equals(getLine.trim())) { return; }
        if ("-1".equals(getLine.trim())) { return; }
        
        String[] parts = getLine.split(StrUtil.COMMA);
        List<Long> ids = new ArrayList<>();
        for (String part : parts) {
            try { 
                ids.add(Long.parseLong(part.trim())); 
            } catch (Exception ignored) {}
        }
        
        System.out.println("开始异步查询...");
        long startTime = System.currentTimeMillis();
        
        try {
            // 调用异步方法
            Future<List<Item>> future = itemService.getItemsByIdsAsyncForClient(ids);
            
            System.out.println("异步查询已提交，等待结果...");
            
            // 等待结果，设置5秒超时
            List<Item> items = future.get(5, TimeUnit.SECONDS);
            
            long endTime = System.currentTimeMillis();
            System.out.println("异步查询完成，耗时: " + (endTime - startTime) + "ms");
            System.out.println("查询结果: " + items);
            
        } catch (java.util.concurrent.TimeoutException e) {
            System.out.println("异步查询超时（5秒）");
        } catch (Exception e) {
            System.out.println("异步查询失败: " + e.getMessage());
        }
    }

    /**
     * 处理提醒库存不足（异步）
     */
    private static void handleNotifyStockShortage(ItemService itemService) {
        System.out.println("请输入商品id，0返回，-1退出:");
        long id = ClientUtils.nextLong();
        if (ClientUtils.shouldReturn((int) id)) { return; }
        if (ClientUtils.shouldExit((int) id)) { return; }

        System.out.println("开始提醒库存不足（异步）...");

        // 调用异步方法
        itemService.notifyStockShortage(id);

        System.out.println("异步提醒库存不足已提交...");
    }

    /**
     * 处理举报商品问题（异步）
     */
    private static void handleReportItemIssue(ItemService itemService) {
        System.out.println("请输入商品id，0返回，-1退出:");
        long id = ClientUtils.nextLong();
        if (ClientUtils.shouldReturn((int) id)) { return; }
        if (ClientUtils.shouldExit((int) id)) { return; }

        System.out.println("开始举报商品问题（异步）...");
        long startTime = System.currentTimeMillis();

        try {
            // 调用异步方法
            Future<Void> future = itemService.reportItemIssue(id);

            System.out.println("异步举报商品问题已提交，等待结果...");

            // 等待结果，设置5秒超时
            Void unused = future.get(5, TimeUnit.SECONDS);

            long endTime = System.currentTimeMillis();
            System.out.println("异步举报完成，耗时: " + (endTime - startTime) + "ms");

        } catch (java.util.concurrent.TimeoutException e) {
            System.out.println("异步举报超时（5秒）");
        } catch (Exception e) {
            System.out.println("异步举报失败: " + e.getMessage());
        }
    }
} 