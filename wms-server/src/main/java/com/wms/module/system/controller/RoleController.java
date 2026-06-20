package com.wms.module.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wms.common.R;
import com.wms.module.system.entity.*;
import com.wms.module.system.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/system/role")
public class RoleController {

    @Autowired
    private RoleMapper roleMapper;
    @Autowired
    private RolePermissionMapper rolePermissionMapper;
    @Autowired
    private PermissionMapper permissionMapper;

    @GetMapping("/list")
    public R<?> list() {
        return R.ok(roleMapper.selectList(null));
    }

    @GetMapping("/{id}")
    public R<?> getById(@PathVariable Long id) {
        return R.ok(roleMapper.selectById(id));
    }

    @PostMapping
    public R<?> save(@RequestBody Role role) {
        roleMapper.insert(role);
        return R.ok();
    }

    @PutMapping
    public R<?> update(@RequestBody Role role) {
        roleMapper.updateById(role);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    @Transactional
    public R<?> delete(@PathVariable Long id) {
        rolePermissionMapper.delete(new LambdaQueryWrapper<RolePermission>().eq(RolePermission::getRoleId, id));
        roleMapper.deleteById(id);
        return R.ok();
    }

    @GetMapping("/permissions/{roleId}")
    public R<?> getRolePermissions(@PathVariable Long roleId) {
        List<RolePermission> list = rolePermissionMapper.selectList(
                new LambdaQueryWrapper<RolePermission>().eq(RolePermission::getRoleId, roleId));
        return R.ok(list.stream().map(RolePermission::getPermissionId).collect(Collectors.toList()));
    }

    @PostMapping("/permissions/{roleId}")
    @Transactional
    public R<?> setRolePermissions(@PathVariable Long roleId, @RequestBody List<Long> permIds) {
        rolePermissionMapper.delete(new LambdaQueryWrapper<RolePermission>().eq(RolePermission::getRoleId, roleId));
        for (Long permId : permIds) {
            RolePermission rp = new RolePermission();
            rp.setRoleId(roleId);
            rp.setPermissionId(permId);
            rolePermissionMapper.insert(rp);
        }
        return R.ok();
    }
}
