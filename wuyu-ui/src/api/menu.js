import request from '@/utils/request';
export function getMenuTree() {
    return request.get('/system/menus/tree');
}
export function getMenuList() {
    return request.get('/system/menus');
}
export function addMenu(data) {
    return request.post('/system/menus', data);
}
export function updateMenu(id, data) {
    return request.put(`/system/menus/${id}`, data);
}
export function deleteMenu(id) {
    return request.delete(`/system/menus/${id}`);
}
