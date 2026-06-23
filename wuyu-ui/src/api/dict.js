import request from '@/utils/request';
export function getDictTypes() {
    return request.get('/system/dicts/types');
}
export function getDictByType(type) {
    return request.get(`/system/dicts/data/${type}`);
}
export function getDictChildren(parentId) {
    return request.get(`/system/dicts/${parentId}/children`);
}
export function addDict(data) {
    return request.post('/system/dicts', data);
}
export function updateDict(id, data) {
    return request.put(`/system/dicts/${id}`, data);
}
export function deleteDicts(ids) {
    return request.delete(`/system/dicts/${ids.join(',')}`);
}
