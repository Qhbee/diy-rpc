package org.marshive.server.service;

import org.marshive.api.User;
import org.marshive.api.UserService;
import org.marshive.server.data.UserData;

/**
 * @author Qhbee
 */
public class UserServiceImpl implements UserService {

    @Override
    public User getUser(Long id) {
        String name = UserData.getUserName(id);
        return User.builder()
            .id(id)
            .name(name)
            .build();
    }
}
