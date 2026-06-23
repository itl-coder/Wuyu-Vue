import request from '@/utils/request';
export function getRoleList() {
    return request.get('/system/roles');
}
export function addRole(data) {
    return request.post('/system/roles', data);
}
export function updateRole(id, data) {
    return request.put(`/system/roles/${id}`, data);
}
export function deleteRoles(ids) {
    return request.delete(`/system/roles/${ids.join(',')}`);
}
export function getRoleMenuIds(roleId) {
    return request.get(`/system/roles/${roleId}/menus`);
}
export function assignRoleMenus(roleId, menuIds) {
    return request.put(`/system/roles/${roleId}/menus`, { menuIds });
}
