package org.marshive.server.service;

import org.marshive.api.User;
import org.marshive.api.UserService;

/**
 * @author Qhbee
 */
public class AdminUserServiceImpl2 implements UserService {
    private static final String ADMIN_2_PREFIX = "超级管理员-";
    private static final UserService userService = new UserServiceImpl();

    @Override
    public User getUser(Long id) {
        User user = userService.getUser(id);
        user.setName(ADMIN_2_PREFIX + user.getName());

        return user;
    }
}
