package org.marshive.server.service;

import org.marshive.api.User;
import org.marshive.api.UserService;
import org.marshive.rpc.annotation.RateLimit;
import org.marshive.server.data.UserData;

/**
 * @author Qhbee
 */
public class UserServiceImpl implements UserService {

    @Override
    @RateLimit(permitsPerSecond = 5)
    public User getUser(Long id) {
        String name = UserData.getUserName(id);
        return User.builder()
            .id(id)
            .name(name)
            .build();
    }
}
