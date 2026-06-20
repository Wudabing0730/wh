package com.wms.module.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wms.common.R;
import com.wms.module.system.entity.Permission;
import com.wms.module.system.mapper.PermissionMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/system/permission")
public class PermissionController {

    @Autowired
    private PermissionMapper permissionMapper;

    @GetMapping("/list")
    public R<?> list() {
        LambdaQueryWrapper<Permission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Permission::getStatus, 1).orderByAsc(Permission::getPermissionId);
        List<Permission> list = permissionMapper.selectList(wrapper);
        return R.ok(list);
    }

    @GetMapping("/menus")
    public R<?> menus() {
        LambdaQueryWrapper<Permission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Permission::getResourceType, "menu").eq(Permission::getStatus, 1);
        List<Permission> list = permissionMapper.selectList(wrapper);
        return R.ok(list);
    }
}
