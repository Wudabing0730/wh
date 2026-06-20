package com.wms.module.system.controller;

import com.wms.common.PasswordUtil;
import com.wms.common.R;
import com.wms.module.system.entity.User;
import com.wms.module.system.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class HealthController {

    @Autowired
    private UserMapper userMapper;

    @GetMapping("/ping")
    public R<String> ping() {
        return R.ok("pong");
    }

    @GetMapping("/check-user")
    public R<?> checkUser() {
        Map<String, Object> result = new HashMap<>();
        try {
            User user = userMapper.selectById(1L);
            result.put("user", user);
            if (user != null) {
                String hash = PasswordUtil.encrypt("admin123", user.getSalt());
                result.put("computedHash", hash);
                result.put("storedHash", user.getPassword());
                result.put("match", hash.equals(user.getPassword()));
                result.put("salt", user.getSalt());
            }
        } catch (Exception e) {
            result.put("error", e.getClass().getName() + ": " + e.getMessage());
        }
        return R.ok(result);
    }
}
