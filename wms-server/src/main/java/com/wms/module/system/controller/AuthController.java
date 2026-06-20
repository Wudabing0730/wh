package com.wms.module.system.controller;

import com.wms.common.R;
import com.wms.module.system.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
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
    public R<?> switchRole(@RequestBody Map<String, Object> params, HttpServletRequest request) {
        Object roleIdObj = params.get("roleId");
        if (roleIdObj == null) {
            throw new RuntimeException("roleId is required");
        }
        Long roleId = Long.valueOf(roleIdObj.toString());
        Object userIdAttr = request.getAttribute("currentUserId");
        if (userIdAttr == null) {
            throw new RuntimeException("未登录");
        }
        Long userId = Long.valueOf(userIdAttr.toString());
        return R.ok(userService.switchRole(userId, roleId));
    }
}
