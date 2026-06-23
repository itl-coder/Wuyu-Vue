import request from '@/utils/request';
export function getUserList(params) {
    return request.get('/system/users', { params });
}
export function getUserById(id) {
    return request.get(`/system/users/${id}`);
}
export function addUser(data) {
    return request.post('/system/users', data);
}
export function updateUser(id, data) {
    return request.put(`/system/users/${id}`, data);
}
export function deleteUsers(ids) {
    return request.delete(`/system/users/${ids.join(',')}`);
}
