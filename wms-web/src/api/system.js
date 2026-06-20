import request from './request'

export function userList(params) { return request.get('/system/user/list', { params }) }
export function userGet(id) { return request.get(`/system/user/${id}`) }
export function userSave(data) { return request.post('/system/user', data) }
export function userUpdate(data) { return request.put('/system/user', data) }
export function userDelete(id) { return request.delete(`/system/user/${id}`) }

export function roleList() { return request.get('/system/role/list') }
export function roleSave(data) { return request.post('/system/role', data) }
export function roleUpdate(data) { return request.put('/system/role', data) }
export function roleDelete(id) { return request.delete(`/system/role/${id}`) }
export function rolePermissions(roleId) { return request.get(`/system/role/permissions/${roleId}`) }
export function roleSetPermissions(roleId, permIds) { return request.post(`/system/role/permissions/${roleId}`, permIds) }

export function userRoles(userId) { return request.get(`/system/user/roles/${userId}`) }
export function userSetRoles(userId, roleIds) { return request.post(`/system/user/roles/${userId}`, roleIds) }

export function permissionList() { return request.get('/system/permission/list') }

export function switchRole(roleId) { return request.post('/system/auth/switch-role', { roleId }) }
