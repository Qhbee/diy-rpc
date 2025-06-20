package org.marshive.server.data;

import java.util.HashMap;
import java.util.Map;

/**
 * @author Qhbee
 */
public class UserData {
    private static final Map<Long, String> USER_DATA = new HashMap<>();

    static {
        USER_DATA.put(1L, "张三");
        USER_DATA.put(2L, "李四");
        USER_DATA.put(3L, "王五");
        USER_DATA.put(4L, "赵六");
    }

    public static String getUserName(Long id) {
        return USER_DATA.getOrDefault(id, "unknown");
    }
} 