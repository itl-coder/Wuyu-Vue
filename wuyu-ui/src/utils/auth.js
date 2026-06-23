/** Token管理 —— 纯函数，无响应式 */
const TOKEN_KEY = 'wuyu-token';
export function getToken() {
    return localStorage.getItem(TOKEN_KEY);
}
export function setToken(token) {
    localStorage.setItem(TOKEN_KEY, token);
}
export function removeToken() {
    localStorage.removeItem(TOKEN_KEY);
}
