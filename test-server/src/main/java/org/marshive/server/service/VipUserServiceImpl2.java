package org.marshive.server.service;

import org.marshive.api.User;
import org.marshive.api.UserService;
import org.marshive.server.data.UserData;

/**
 * @author Qhbee
 */
public class VipUserServiceImpl2 implements UserService {
    private static final String VIP_2_PREFIX = "超级VIP-";

    @Override
    public User getUser(Long id) {
        return new User(id, VIP_2_PREFIX + UserData.getUserName(id));
    }
}
