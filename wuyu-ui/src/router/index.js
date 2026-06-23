import { createRouter, createWebHistory } from 'vue-router';
import staticRoutes from './routes';
import { useUserStore } from '@/stores/modules/user';
import { usePermissionStore } from '@/stores/modules/permission';
import { getToken } from '@/utils/auth';
const router = createRouter({
    history: createWebHistory(),
    routes: [
        ...staticRoutes,
        // 管理布局下的动态路由
        {
            path: '/',
            name: 'AdminLayout',
            component: () => import('@/layout/AdminLayout.vue'),
            redirect: '/dashboard',
            children: [
                {
                    path: 'dashboard',
                    name: 'Dashboard',
                    component: () => import('@/views/dashboard/DashboardView.vue'),
                    meta: { title: '首页', icon: 'HomeFilled', affix: true },
                },
            ],
        },
    ],
    scrollBehavior: () => ({ top: 0 }),
});
// 是否已加载过动态路由（防止重复加载）
let hasLoadedRoutes = false;
/** 全局路由守卫 */
router.beforeEach(async (to, _from, next) => {
    // 登录页直接放行
    if (to.path === '/login') {
        hasLoadedRoutes = false;
        return next();
    }
    // 404 页面放行
    if (to.path === '/404')
        return next();
    // 检查Token
    const token = getToken();
    if (!token) {
        return next(`/login?redirect=${to.path}`);
    }
    const userStore = useUserStore();
    const permissionStore = usePermissionStore();
    // 加载用户信息和动态路由
    if (!userStore.user || !hasLoadedRoutes) {
        try {
            await userStore.loadUserInfo();
            const dynamicRoutes = await permissionStore.generateRoutes();
            // 清空旧的动态路由，重新添加
            const adminRoute = router.getRoutes().find((r) => r.name === 'AdminLayout');
            if (adminRoute) {
                router.removeRoute('AdminLayout');
                const newRoute = {
                    path: '/',
                    name: 'AdminLayout',
                    component: () => import('@/layout/AdminLayout.vue'),
                    redirect: '/dashboard',
                    children: [
                        {
                            path: 'dashboard',
                            name: 'Dashboard',
                            component: () => import('@/views/dashboard/DashboardView.vue'),
                            meta: { title: '首页', icon: 'HomeFilled', affix: true },
                        },
                        ...dynamicRoutes,
                    ],
                };
                router.addRoute(newRoute);
            }
            hasLoadedRoutes = true;
            next({ ...to, replace: true }); // 重试导航
            return;
        }
        catch {
            userStore.resetState();
            hasLoadedRoutes = false;
            return next('/login');
        }
    }
    next();
});
export default router;
