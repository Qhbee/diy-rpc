package org.marshive.rpc.loadbalancer;

import java.util.List;

/**
 * 负载均衡接口
 *
 * @author Qhbee
 **/
public interface LoadBalancer {

    String EMPTY_LIST_EXCEPTION_MESSAGE = "选项列表不能为空";

    /**
     * 从选项列表中选择一个选项
     * @param list 选项列表
     * @return 选中的一个选项
     */
    String select(List<String> list);

    /**
     * 从选项列表中选择一个选项（带特征 key 参数）
     * @param list 选项列表
     * @param key 用于负载均衡的特征键
     * @return 选中的一个选项
     */
    default String select(List<String> list, String key) {
        // 默认实现调用无参数版本，保持向后兼容
        return select(list);
    }
}
