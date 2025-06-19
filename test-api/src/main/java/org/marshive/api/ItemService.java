package org.marshive.api;

import java.util.List;

/**
 * @author Qhbee
 */
public interface ItemService {

    Item getItem(Long id);

    List<Item> getItemsByIds(List<Long> ids);

    List<Item> getByName(String name);

    List<Item> queryItems(String category, Double minPrice, Double maxPrice);

    boolean addItem(Item item);

    boolean updateItem(Item item);

    boolean deleteItem(Long id);
} 