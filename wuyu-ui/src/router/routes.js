/** 静态路由 —— 不需要权限的页面 */
const staticRoutes = [
    {
        path: '/',
        redirect: '/dashboard',
    },
    {
        path: '/login',
        name: 'Login',
        component: () => import('@/views/login/LoginView.vue'),
        meta: { title: '登录', hidden: true },
    },
    {
        path: '/404',
        name: 'NotFound',
        component: () => import('@/views/error/NotFoundView.vue'),
        meta: { title: '404', hidden: true },
    },
    {
        path: '/:pathMatch(.*)*',
        redirect: '/404',
    },
];
export default staticRoutes;
