package com.wms.module.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wms.common.PasswordUtil;
import com.wms.module.system.entity.*;
import com.wms.module.system.mapper.*;
import com.wms.module.system.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private UserRoleMapper userRoleMapper;
    @Autowired
    private RolePermissionMapper rolePermissionMapper;
    @Autowired
    private PermissionMapper permissionMapper;
    @Autowired
    private RoleMapper roleMapper;

    @Override
    public Map<String, Object> login(String username, String password) {
        User user = getOne(new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        if (user == null || user.getStatus() == 0) {
            throw new RuntimeException("用户名或密码错误");
        }

        String encrypted = PasswordUtil.encrypt(password, user.getSalt());
        if (!encrypted.equals(user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }

        List<UserRole> userRoles = userRoleMapper.selectList(
                new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, user.getUserId()));
        List<Long> roleIds = userRoles.stream().map(UserRole::getRoleId).collect(Collectors.toList());

        List<String> roles = new ArrayList<>();
        List<String> menus = new ArrayList<>();

        if (!roleIds.isEmpty()) {
            List<Role> roleList = roleMapper.selectBatchIds(roleIds);
            roles = roleList.stream().map(Role::getRoleName).collect(Collectors.toList());

            List<RolePermission> rolePermissions = rolePermissionMapper.selectList(
                    new LambdaQueryWrapper<RolePermission>().in(RolePermission::getRoleId, roleIds));
            List<Long> permIds = rolePermissions.stream().map(RolePermission::getPermissionId).distinct().collect(Collectors.toList());

            if (!permIds.isEmpty()) {
                List<Permission> permissions = permissionMapper.selectList(
                        new LambdaQueryWrapper<Permission>()
                                .in(Permission::getPermissionId, permIds)
                                .eq(Permission::getResourceType, "menu")
                                .eq(Permission::getStatus, 1));
                menus = permissions.stream().map(Permission::getPermissionCode).collect(Collectors.toList());
            }
        }

        Map<String, Object> result = new HashMap<>();
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("userId", user.getUserId());
        userInfo.put("username", user.getUsername());
        userInfo.put("realName", user.getRealName());
        userInfo.put("roles", roles);
        result.put("user", userInfo);
        result.put("menus", menus);
        return result;
    }
}
