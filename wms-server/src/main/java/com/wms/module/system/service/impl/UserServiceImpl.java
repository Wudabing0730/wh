package com.wms.module.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wms.common.PasswordUtil;
import com.wms.module.system.entity.*;
import com.wms.module.system.mapper.*;
import com.wms.module.system.service.UserService;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final UserRoleMapper userRoleMapper;
    private final RolePermissionMapper rolePermissionMapper;
    private final PermissionMapper permissionMapper;
    private final RoleMapper roleMapper;

    public UserServiceImpl(UserMapper userMapper, UserRoleMapper userRoleMapper,
                          RolePermissionMapper rolePermissionMapper,
                          PermissionMapper permissionMapper, RoleMapper roleMapper) {
        this.userMapper = userMapper;
        this.userRoleMapper = userRoleMapper;
        this.rolePermissionMapper = rolePermissionMapper;
        this.permissionMapper = permissionMapper;
        this.roleMapper = roleMapper;
    }

    @Override
    public Map<String, Object> login(String username, String password) {
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        if (user == null) {
            throw new RuntimeException("User not found: " + username);
        }
        if (user.getStatus() == 0) {
            throw new RuntimeException("Account disabled");
        }

        String encrypted = PasswordUtil.encrypt(password, user.getSalt());
        if (!encrypted.equals(user.getPassword())) {
            throw new RuntimeException("Invalid password");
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

    @Override
    public Map<String, Object> switchRole(Long userId, Long roleId) {
        List<UserRole> userRoles = userRoleMapper.selectList(
                new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, userId));
        boolean hasRole = userRoles.stream().anyMatch(ur -> ur.getRoleId().equals(roleId));
        if (!hasRole) {
            throw new RuntimeException("当前用户没有该角色");
        }

        Role role = roleMapper.selectById(roleId);
        if (role == null || role.getStatus() == 0) {
            throw new RuntimeException("Role not found or disabled");
        }

        List<RolePermission> rolePermissions = rolePermissionMapper.selectList(
                new LambdaQueryWrapper<RolePermission>().eq(RolePermission::getRoleId, roleId));
        List<Long> permIds = rolePermissions.stream()
                .map(RolePermission::getPermissionId).distinct().collect(Collectors.toList());

        List<String> menus = new ArrayList<>();
        if (!permIds.isEmpty()) {
            List<Permission> permissions = permissionMapper.selectList(
                    new LambdaQueryWrapper<Permission>()
                            .in(Permission::getPermissionId, permIds)
                            .eq(Permission::getResourceType, "menu")
                            .eq(Permission::getStatus, 1));
            menus = permissions.stream().map(Permission::getPermissionCode).collect(Collectors.toList());
        }

        Map<String, Object> result = new HashMap<>();
        result.put("roleName", role.getRoleName());
        result.put("menus", menus);
        return result;
    }
}
