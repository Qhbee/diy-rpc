package org.marshive.server.service;

import org.marshive.api.User;
import org.marshive.api.UserService;

import java.util.HashMap;
import java.util.Map;

/**
 * @author Qhbee
 */
public class UserServiceImpl implements UserService {
    private static final Map<Long, String> USER_DATA = new HashMap<>();

    static {
        USER_DATA.put(1L, "张三");
        USER_DATA.put(2L, "李四");
        USER_DATA.put(3L, "王五");
        USER_DATA.put(4L, "赵六");
    }

    @Override
    public User getUser(Long id) {
        String name = USER_DATA.getOrDefault(id, "unknown");
        return User.builder()
            .id(id)
            .name(name)
            .build();
    }
}
