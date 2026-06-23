import { vPermission } from './permission';
/** 注册全局自定义指令 */
export function registerDirectives(app) {
    app.directive('permission', vPermission);
}
