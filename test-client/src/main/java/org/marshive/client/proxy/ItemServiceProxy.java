package org.marshive.client.proxy;

import cn.hutool.core.util.IdUtil;
import org.marshive.api.Item;
import org.marshive.api.ItemService;
import org.marshive.rpc.dto.RpcReq;
import org.marshive.rpc.dto.RpcResp;
import org.marshive.rpc.transmission.RpcClient;

import java.util.List;

/**
 * @author Qhbee
 */
public class ItemServiceProxy implements ItemService {
    private final RpcClient rpcClient;

    public ItemServiceProxy(RpcClient rpcClient) {
        this.rpcClient = rpcClient;
    }

    @Override
    public Item getItem(Long id) {
        RpcReq req = RpcReq.builder()
                .reqId(IdUtil.fastSimpleUUID())
                .interfaceName("org.marshive.api.ItemService")
                .methodName("getItem")
                .params(new Object[]{id})
                .paramTypes(new Class[]{Long.class})
                .build();
        RpcResp<?> rpcResp = rpcClient.callRpc(req);
        return (Item) rpcResp.getData();
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Item> getItemsByIds(List<Long> ids) {
        RpcReq req = RpcReq.builder()
                .reqId(IdUtil.fastSimpleUUID())
                .interfaceName("org.marshive.api.ItemService")
                .methodName("getItemsByIds")
                .params(new Object[]{ids})
                .paramTypes(new Class[]{List.class})
                .build();
        RpcResp<?> rpcResp = rpcClient.callRpc(req);
        return (List<Item>) rpcResp.getData();
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Item> getByName(String name) {
        RpcReq req = RpcReq.builder()
                .reqId(IdUtil.fastSimpleUUID())
                .interfaceName("org.marshive.api.ItemService")
                .methodName("getByName")
                .params(new Object[]{name})
                .paramTypes(new Class[]{String.class})
                .build();
        RpcResp<?> rpcResp = rpcClient.callRpc(req);
        return (List<Item>) rpcResp.getData();
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Item> queryItems(String category, Double minPrice, Double maxPrice) {
        RpcReq req = RpcReq.builder()
                .reqId(IdUtil.fastSimpleUUID())
                .interfaceName("org.marshive.api.ItemService")
                .methodName("queryItems")
                .params(new Object[]{category, minPrice, maxPrice})
                .paramTypes(new Class[]{String.class, Double.class, Double.class})
                .build();
        RpcResp<?> rpcResp = rpcClient.callRpc(req);
        return (List<Item>) rpcResp.getData();
    }

    @Override
    public boolean addItem(Item item) {
        RpcReq req = RpcReq.builder()
                .reqId(IdUtil.fastSimpleUUID())
                .interfaceName("org.marshive.api.ItemService")
                .methodName("addItem")
                .params(new Object[]{item})
                .paramTypes(new Class[]{Item.class})
                .build();
        RpcResp<?> rpcResp = rpcClient.callRpc(req);
        return (Boolean) rpcResp.getData();
    }

    @Override
    public boolean updateItem(Item item) {
        RpcReq req = RpcReq.builder()
                .reqId(IdUtil.fastSimpleUUID())
                .interfaceName("org.marshive.api.ItemService")
                .methodName("updateItem")
                .params(new Object[]{item})
                .paramTypes(new Class[]{Item.class})
                .build();
        RpcResp<?> rpcResp = rpcClient.callRpc(req);
        return (Boolean) rpcResp.getData();
    }

    @Override
    public boolean deleteItem(Long id) {
        RpcReq req = RpcReq.builder()
                .reqId(IdUtil.fastSimpleUUID())
                .interfaceName("org.marshive.api.ItemService")
                .methodName("deleteItem")
                .params(new Object[]{id})
                .paramTypes(new Class[]{Long.class})
                .build();
        RpcResp<?> rpcResp = rpcClient.callRpc(req);
        return (Boolean) rpcResp.getData();
    }
} 