import request from '@/utils/request';
/** 分页查询配置列表 */
export function getConfigList(params) {
    return request.get('/system/configs', { params });
}
/** 根据 key 查询配置值（公开接口） */
export function getConfigByKey(key) {
    return request.get(`/system/configs/key/${key}`);
}
/** 新增配置 */
export function addConfig(data) {
    return request.post('/system/configs', data);
}
/** 更新配置 */
export function updateConfig(id, data) {
    return request.put(`/system/configs/${id}`, data);
}
/** 删除配置 */
export function deleteConfigs(ids) {
    return request.delete(`/system/configs/${ids.join(',')}`);
}
/** 重置单个配置为默认值 */
export function resetConfig(id) {
    return request.put(`/system/configs/reset/${id}`);
}
/** 重置所有配置为默认值 */
export function resetAllConfigs() {
    return request.put('/system/configs/reset-all');
}
