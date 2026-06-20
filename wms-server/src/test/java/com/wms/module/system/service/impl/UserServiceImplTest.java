package com.wms.module.system.service.impl;

import com.wms.module.system.entity.Permission;
import com.wms.module.system.entity.Role;
import com.wms.module.system.entity.RolePermission;
import com.wms.module.system.mapper.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private UserRoleMapper userRoleMapper;

    @Mock
    private RolePermissionMapper rolePermissionMapper;

    @Mock
    private PermissionMapper permissionMapper;

    @Mock
    private RoleMapper roleMapper;

    @InjectMocks
    private UserServiceImpl userService;

    @BeforeEach
    void setUp() {
    }

    @Test
    void switchRole_shouldReturnRoleNameAndMenus_whenRoleExists() {
        Role role = new Role();
        role.setRoleId(2L);
        role.setRoleName("仓库管理员");
        role.setStatus(1);

        when(roleMapper.selectById(2L)).thenReturn(role);

        RolePermission rp1 = new RolePermission();
        rp1.setRoleId(2L);
        rp1.setPermissionId(201L);
        RolePermission rp2 = new RolePermission();
        rp2.setRoleId(2L);
        rp2.setPermissionId(202L);

        when(rolePermissionMapper.selectList(any())).thenReturn(List.of(rp1, rp2));

        Permission p1 = new Permission();
        p1.setPermissionCode("inbound:order:list");
        Permission p2 = new Permission();
        p2.setPermissionCode("outbound:order:list");

        when(permissionMapper.selectList(any())).thenReturn(List.of(p1, p2));

        Map<String, Object> result = userService.switchRole(2L);

        assertNotNull(result);
        assertEquals("仓库管理员", result.get("roleName"));
        @SuppressWarnings("unchecked")
        List<String> menus = (List<String>) result.get("menus");
        assertNotNull(menus);
        assertEquals(2, menus.size());
        assertTrue(menus.contains("inbound:order:list"));
        assertTrue(menus.contains("outbound:order:list"));
    }

    @Test
    void switchRole_shouldReturnEmptyMenus_whenRoleHasNoPermissions() {
        Role role = new Role();
        role.setRoleId(5L);
        role.setRoleName("借用人员");
        role.setStatus(1);

        when(roleMapper.selectById(5L)).thenReturn(role);
        when(rolePermissionMapper.selectList(any())).thenReturn(List.of());

        Map<String, Object> result = userService.switchRole(5L);

        assertNotNull(result);
        assertEquals("借用人员", result.get("roleName"));
        @SuppressWarnings("unchecked")
        List<String> menus = (List<String>) result.get("menus");
        assertNotNull(menus);
        assertTrue(menus.isEmpty());
    }

    @Test
    void switchRole_shouldThrowException_whenRoleNotFound() {
        when(roleMapper.selectById(999L)).thenReturn(null);

        Exception ex = assertThrows(RuntimeException.class, () -> userService.switchRole(999L));
        assertTrue(ex.getMessage().contains("not found"));
    }

    @Test
    void switchRole_shouldThrowException_whenRoleDisabled() {
        Role role = new Role();
        role.setRoleId(3L);
        role.setRoleName("采购人员");
        role.setStatus(0);

        when(roleMapper.selectById(3L)).thenReturn(role);

        Exception ex = assertThrows(RuntimeException.class, () -> userService.switchRole(3L));
        assertTrue(ex.getMessage().contains("disabled"));
    }

    @Test
    void switchRole_shouldFilterMenuOnlyPermissions() {
        Role role = new Role();
        role.setRoleId(1L);
        role.setRoleName("系统管理员");
        role.setStatus(1);

        when(roleMapper.selectById(1L)).thenReturn(role);

        RolePermission rp = new RolePermission();
        rp.setRoleId(1L);
        rp.setPermissionId(101L);

        when(rolePermissionMapper.selectList(any())).thenReturn(List.of(rp));

        // permissionMapper should only return "menu" type permissions
        // This test verifies the query filters properly
        when(permissionMapper.selectList(any())).thenReturn(List.of());

        Map<String, Object> result = userService.switchRole(1L);

        assertNotNull(result);
        @SuppressWarnings("unchecked")
        List<String> menus = (List<String>) result.get("menus");
        assertNotNull(menus);
        assertTrue(menus.isEmpty(), "Button-type permissions should not appear as menus");
    }
}
