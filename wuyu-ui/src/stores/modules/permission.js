import { defineStore } from 'pinia';
import { ref } from 'vue';
import { getRouters } from '@/api/auth';
/** 权限Store —— 管理菜单树和动态路由 */
export const usePermissionStore = defineStore('permission', () => {
    const menuTree = ref([]);
    const dynamicRoutes = ref([]);
    /** 从后端加载菜单并生成动态路由 */
    async function generateRoutes() {
        const menus = await getRouters();
        menuTree.value = menus;
        const routes = buildRoutes(menus);
        dynamicRoutes.value = routes;
        return routes;
    }
    /**
     * 将菜单树转为Vue Router路由记录（扁平化 — 只生成叶子路由）
     * <p>
     * M型（目录）节点仅用于侧栏视觉分组，不在Vue Router中创建嵌套路由，
     * 避免无component的父路由导致 &lt;router-view&gt; 渲染断裂。
     * 所有C型（菜单）节点的path已使用绝对路径（如 /system/user），
     * 直接作为AdminLayout的平级子路由。
     */
    function buildRoutes(menus) {
        const routes = [];
        function walk(nodes) {
            for (const menu of nodes) {
                // 仅叶子节点（有component的C型菜单）创建路由
                if (menu.component) {
                    const comp = routeComponents[menu.component];
                    if (comp) {
                        routes.push({
                            path: menu.path,
                            name: menu.name || `route_${menu.id}`,
                            component: comp,
                            meta: {
                                title: menu.meta?.title || menu.name,
                                icon: menu.meta?.icon || menu.icon,
                                noCache: menu.meta?.noCache || false,
                            },
                        });
                    }
                    else {
                        console.warn(`[permission] 组件未找到: ${menu.component} (菜单: ${menu.name})`);
                    }
                }
                // 递归子节点（目录也有子节点，需继续遍历）
                if (menu.children && menu.children.length > 0) {
                    walk(menu.children);
                }
            }
        }
        walk(menus);
        return routes;
    }
    function resetRoutes() {
        menuTree.value = [];
        dynamicRoutes.value = [];
    }
    return {
        menuTree,
        dynamicRoutes,
        generateRoutes,
        resetRoutes,
    };
});
/** 组件路径 → 懒加载映射表 */
const modules = import.meta.glob('@/views/**/*.vue');
const routeComponents = {};
for (const path in modules) {
    const key = path
        .replace('/src/views/', '')
        .replace('.vue', '');
    routeComponents[key] = modules[path];
}
