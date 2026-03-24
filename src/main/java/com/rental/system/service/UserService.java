package com.rental.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.rental.system.entity.User;

public interface UserService extends IService<User> {
    User findByUsername(String username);
}
