package com.wms.module.system.controller;

import com.wms.common.R;
import com.wms.module.system.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/system/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public R<?> login(@RequestBody Map<String, String> params) {
        String username = params.get("username");
        String password = params.get("password");
        return R.ok(userService.login(username, password));
    }

    @PostMapping("/switch-role")
    public R<?> switchRole(@RequestBody Map<String, Long> params) {
        Long roleId = params.get("roleId");
        return R.ok(userService.switchRole(roleId));
    }
}
