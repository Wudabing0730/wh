package com.wms.module.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wms.module.system.entity.User;

import java.util.Map;

public interface UserService extends IService<User> {
    Map<String, Object> login(String username, String password);
}
