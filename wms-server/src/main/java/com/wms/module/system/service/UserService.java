package com.wms.module.system.service;

import java.util.Map;

public interface UserService {
    Map<String, Object> login(String username, String password);
    Map<String, Object> switchRole(Long userId, Long roleId);
}
