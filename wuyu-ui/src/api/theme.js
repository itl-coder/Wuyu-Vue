import request from '@/utils/request';
/** 获取所有 UI 主题 */
export function getUiThemes() {
    return request.get('/system/ui-themes');
}
/** 根据设计 Key 获取 UI 主题 */
export function getUiThemeByKey(designKey) {
    return request.get(`/system/ui-themes/key/${designKey}`);
}
/** 更新 UI 主题 */
export function updateUiTheme(theme) {
    return request.put('/system/ui-themes', theme);
}
/** 重置 UI 主题为系统默认 */
export function resetUiTheme(designKey) {
    return request.delete(`/system/ui-themes/reset/${designKey}`);
}
