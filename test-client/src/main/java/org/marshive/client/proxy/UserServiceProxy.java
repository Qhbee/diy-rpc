package org.marshive.client.proxy;

import org.marshive.api.User;
import org.marshive.api.UserService;

/**
 * @author Qhbee
 */
public class UserServiceProxy implements UserService {

    @Override
    public User getUser(Long id) {
        // 远程调用
        // UserService userService = new UserServiceImpl();
        // User user = null;/*userService.getUser(id);*/
        return null;
    }
}
