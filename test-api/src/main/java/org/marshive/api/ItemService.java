package org.marshive.api;

import org.marshive.rpc.annotation.Async;
import org.marshive.rpc.annotation.Breaker;
import org.marshive.rpc.annotation.Retry;

import java.util.List;
import java.util.concurrent.Future;

/**
 * @author Qhbee
 */
public interface ItemService {

    @Retry(maxAttempts = 5)
    @Breaker(failThreshold = 3, windowTime = 30000)
    Item getItem(Long id);

    @Async
    List<Item> getItemsByIds(List<Long> ids);

    @Async(executor = "item-pool")
    Future<List<Item>> getItemsByIdsAsyncForClient(List<Long> ids);

    List<Item> getByName(String name);

    List<Item> queryItems(String category, Double minPrice, Double maxPrice);

    boolean addItem(Item item);

    boolean updateItem(Item item);

    boolean deleteItem(Long id);

    @Async(executor = "item-pool", exceptionHandler = ItemServiceAsyncUncaughtExceptionHandler.class)
    void notifyStockShortage(Long id);

    @Async(executor = "item-pool")
    Future<Void> reportItemIssue(Long id);
}