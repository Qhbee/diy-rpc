package org.marshive.server.service;

import org.marshive.api.Item;
import org.marshive.api.ItemService;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * @author Qhbee
 */
public class ItemServiceImpl implements ItemService {
    private static final Map<Long, Item> ITEM_DATA = new ConcurrentHashMap<>();

    static {
        ITEM_DATA.put(1L, Item.builder().id(1L).name("苹果").price(3.5).category("水果").stock(90).build());
        ITEM_DATA.put(2L, Item.builder().id(2L).name("香蕉").price(2.0).category("水果").stock(80).build());
        ITEM_DATA.put(3L, Item.builder().id(3L).name("牛奶").price(5.0).category("饮品").stock(50).build());
        ITEM_DATA.put(4L, Item.builder().id(4L).name("面包").price(4.0).category("食品").stock(60).build());
    }

    @Override
    public Item getItem(Long id) {
        return ITEM_DATA.get(id);
    }

    @Override
    public List<Item> getItemsByIds(List<Long> ids) {
        return ids.stream().map(ITEM_DATA::get).filter(Objects::nonNull).collect(Collectors.toList());
    }

    @Override
    public List<Item> getByName(String name) {
        return ITEM_DATA.values().stream()
                .filter(item -> item.getName().contains(name))
                .collect(Collectors.toList());
    }

    @Override
    public List<Item> queryItems(String category, Double minPrice, Double maxPrice) {
        return ITEM_DATA.values().stream()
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
        ITEM_DATA.put(item.getId(), item);
        return true;
    }

    @Override
    public boolean updateItem(Item item) {
        if (item == null || item.getId() == null || !ITEM_DATA.containsKey(item.getId())) {
            return false;
        }
        ITEM_DATA.put(item.getId(), item);
        return true;
    }

    @Override
    public boolean deleteItem(Long id) {
        return ITEM_DATA.remove(id) != null;
    }
} 