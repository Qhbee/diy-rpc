package org.marshive.server.service;

import org.marshive.api.User;
import org.marshive.api.UserService;

/**
 * @author Qhbee
 */
public class UserServiceImpl implements UserService {
    @Override
    public User getUser(Long id) {

        String name;
        if (id == 1L) {
            name = "张三";
        } else if (id == 2L) {
            name = "李四";
        } else if (id == 3L) {
            name = "王五";
        } else if (id == 4L){
            name = "赵六";
        } else {
            name = "unknown";
        }

        return User.builder()
            .id(id)
            .name(name)
            .build();
    }
}
