package org.marshive.api;

import org.marshive.rpc.annotation.Breaker;
import org.marshive.rpc.annotation.Retry;

import java.util.List;

/**
 * @author Qhbee
 */
public interface ItemService {

    @Retry(maxAttempts = 5)
    @Breaker(failThreshold = 3, windowTime = 30000)
    Item getItem(Long id);

    List<Item> getItemsByIds(List<Long> ids);

    List<Item> getByName(String name);

    List<Item> queryItems(String category, Double minPrice, Double maxPrice);

    boolean addItem(Item item);

    boolean updateItem(Item item);

    boolean deleteItem(Long id);
} 