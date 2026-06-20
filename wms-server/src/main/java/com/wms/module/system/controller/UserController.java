package com.wms.module.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.common.PasswordUtil;
import com.wms.common.R;
import com.wms.module.system.entity.User;
import com.wms.module.system.entity.UserRole;
import com.wms.module.system.mapper.UserMapper;
import com.wms.module.system.mapper.UserRoleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/system/user")
public class UserController {

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private UserRoleMapper userRoleMapper;

    @GetMapping("/list")
    public R<?> list(@RequestParam(defaultValue = "1") int page,
                     @RequestParam(defaultValue = "10") int size,
                     @RequestParam(required = false) String keyword) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(User::getUsername, keyword).or().like(User::getRealName, keyword);
        }
        wrapper.orderByDesc(User::getCreateTime);
        Page<User> result = userMapper.selectPage(new Page<>(page, size), wrapper);
        return R.ok(result);
    }

    @GetMapping("/{id}")
    public R<?> getById(@PathVariable Long id) {
        return R.ok(userMapper.selectById(id));
    }

    @PostMapping
    public R<?> save(@RequestBody User user) {
        user.setSalt("salt_" + System.currentTimeMillis());
        user.setPassword(PasswordUtil.encrypt(user.getPassword(), user.getSalt()));
        userMapper.insert(user);
        return R.ok();
    }

    @PutMapping
    public R<?> update(@RequestBody User user) {
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            user.setSalt("salt_" + System.currentTimeMillis());
            user.setPassword(PasswordUtil.encrypt(user.getPassword(), user.getSalt()));
        } else {
            User dbUser = userMapper.selectById(user.getUserId());
            if (dbUser == null) {
                return R.error("用户不存在，可能已被删除");
            }
            user.setPassword(dbUser.getPassword());
            user.setSalt(dbUser.getSalt());
        }
        userMapper.updateById(user);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    @Transactional
    public R<?> delete(@PathVariable Long id) {
        userRoleMapper.delete(new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, id));
        userMapper.deleteById(id);
        return R.ok();
    }

    @GetMapping("/roles/{userId}")
    public R<?> getUserRoles(@PathVariable Long userId) {
        List<UserRole> list = userRoleMapper.selectList(
                new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, userId));
        return R.ok(list);
    }

    @PostMapping("/roles/{userId}")
    @Transactional
    public R<?> setUserRoles(@PathVariable Long userId, @RequestBody List<Long> roleIds) {
        userRoleMapper.delete(new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, userId));
        for (Long roleId : roleIds) {
            UserRole ur = new UserRole();
            ur.setUserId(userId);
            ur.setRoleId(roleId);
            userRoleMapper.insert(ur);
        }
        return R.ok();
    }
}
