import request from '@/utils/request';
// ==================== 登录日志 ====================
/** 查询登录日志 */
export function getLoginLogs(params) {
    return request.get('/system/login-logs', { params });
}
/** 清空登录日志 */
export function cleanLoginLogs() {
    return request.delete('/system/login-logs/clean');
}
// ==================== 操作日志 ====================
/** 查询操作日志 */
export function getOperationLogs(params) {
    return request.get('/system/operation-logs', { params });
}
/** 清空操作日志 */
export function cleanOperationLogs() {
    return request.delete('/system/operation-logs/clean');
}
// ==================== 接口访问日志 ====================
/** 查询接口访问日志 */
export function getApiLogs(params) {
    return request.get('/system/api-logs', { params });
}
/** 清空接口访问日志 */
export function cleanApiLogs() {
    return request.delete('/system/api-logs/clean');
}
