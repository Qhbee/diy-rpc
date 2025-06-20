package org.marshive.server.data;

import org.marshive.api.Item;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author Qhbee
 */
public class ItemData {
    private static final Map<Long, Item> ITEM_DATA = new ConcurrentHashMap<>();

    static {
        ITEM_DATA.put(1L, Item.builder().id(1L).name("苹果").price(3.5).category("水果").stock(100).build());
        ITEM_DATA.put(2L, Item.builder().id(2L).name("香蕉").price(2.0).category("水果").stock(80).build());
        ITEM_DATA.put(3L, Item.builder().id(3L).name("牛奶").price(5.0).category("饮品").stock(50).build());
        ITEM_DATA.put(4L, Item.builder().id(4L).name("面包").price(4.0).category("食品").stock(60).build());
    }

    public static Item get(Long id) {
        return ITEM_DATA.get(id);
    }

    public static Collection<Item> values() {
        return ITEM_DATA.values();
    }

    public static void put(Long id, Item item) {
        ITEM_DATA.put(id, item);
    }

    public static boolean containsKey(Long id) {
        return ITEM_DATA.containsKey(id);
    }

    public static Item remove(Long id) {
        return ITEM_DATA.remove(id);
    }
} 