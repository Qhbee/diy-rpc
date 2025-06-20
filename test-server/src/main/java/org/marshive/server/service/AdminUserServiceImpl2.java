package org.marshive.server.service;

import org.marshive.api.User;
import org.marshive.api.UserService;
import org.marshive.server.data.UserData;

/**
 * @author Qhbee
 */
public class AdminUserServiceImpl2 implements UserService {
    private static final String ADMIN_2_PREFIX = "超级管理员-";

    @Override
    public User getUser(Long id) {
        return new User(id, ADMIN_2_PREFIX + UserData.getUserName(id));
    }
}
