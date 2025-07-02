package org.marshive.server.service;

import lombok.SneakyThrows;
import org.marshive.api.Item;
import org.marshive.api.ItemService;
import org.marshive.server.data.ItemData;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

/**
 * @author Qhbee
 */
public class ItemServiceImpl implements ItemService {

    @Override
    public Item getItem(Long id) {
        throw new UnsupportedOperationException("该业务暂时关闭");
        // return ItemData.get(id);
    }

    @Override
    @SneakyThrows
    public List<Item> getItemsByIds(List<Long> ids) {
        // 模拟网络延迟
        Thread.sleep(1000);
        return ids.stream().map(ItemData::get).filter(Objects::nonNull).collect(Collectors.toList());
    }

    @Override
    public Future<List<Item>> getItemsByIdsAsyncForClient(List<Long> ids) {
        // return CompletableFuture.supplyAsync(() -> getItemsByIds(ids));
        return CompletableFuture.completedFuture(getItemsByIds(ids));
    }

    @Override
    public List<Item> getByName(String name) {
        return ItemData.values().stream()
                .filter(item -> item.getName().contains(name))
                .collect(Collectors.toList());
    }

    @Override
    public List<Item> queryItems(String category, Double minPrice, Double maxPrice) {
        return ItemData.values().stream()
                .filter(item -> (category == null || item.getCategory().equals(category)) &&
                        (minPrice == null || item.getPrice() >= minPrice) &&
                        (maxPrice == null || item.getPrice() <= maxPrice))
                .collect(Collectors.toList());
    }

    @Override
    public boolean addItem(Item item) {
        if (item == null || item.getId() == null) {
            return false;
        }
        ItemData.put(item.getId(), item);
        return true;
    }

    @Override
    public boolean updateItem(Item item) {
        if (item == null || item.getId() == null || !ItemData.containsKey(item.getId())) {
            return false;
        }
        ItemData.put(item.getId(), item);
        return true;
    }

    @Override
    public boolean deleteItem(Long id) {
        return ItemData.remove(id) != null;
    }

    @Override
    public void notifyStockShortage(Long id) {
        System.out.println("提醒库存不足，请及时处理，商品 ID：" + id + "商品名称：" + ItemData.get(id).getName());
    }

    @Override
    public Future<Void> reportItemIssue(Long id) {
        System.out.println("有举报商品问题，商品 ID：" + id + "商品名称：" + ItemData.get(id).getName());
        return CompletableFuture.completedFuture(null);
    }
} 