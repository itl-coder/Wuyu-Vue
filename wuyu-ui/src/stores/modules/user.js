import { defineStore } from 'pinia';
import { ref, computed } from 'vue';
import { login as loginApi, getUserInfo, logout as logoutApi } from '@/api/auth';
import { getToken, setToken, removeToken } from '@/utils/auth';
/** 用户Store —— 管理Token、用户信息、角色、权限 */
export const useUserStore = defineStore('user', () => {
    const token = ref(getToken());
    const user = ref(null);
    const roles = ref([]);
    const permissions = ref([]);
    /** 是否为演示账号 */
    const isDemo = computed(() => roles.value.includes('demo'));
    /** 登录 */
    async function login(data) {
        const res = await loginApi(data);
        token.value = res.token;
        setToken(res.token);
        await loadUserInfo();
    }
    /** 加载用户信息（登录时 + 页面刷新恢复 token 时均调用） */
    async function loadUserInfo() {
        if (!token.value)
            return;
        try {
            const info = await getUserInfo();
            user.value = info.user;
            roles.value = info.roles || [];
            permissions.value = info.permissions || [];
            // 登录/刷新时从数据库加载导航设置
            const { useAppStore } = await import('@/stores/modules/app');
            useAppStore().loadSettingsFromDb();
        }
        catch {
            resetState();
        }
    }
    /** 退出 */
    async function logout() {
        try {
            await logoutApi();
        }
        catch { /* ignore */ }
        resetState();
    }
    /** 重置状态 */
    function resetState() {
        token.value = null;
        user.value = null;
        roles.value = [];
        permissions.value = [];
        removeToken();
    }
    return {
        token,
        user,
        roles,
        permissions,
        isDemo,
        login,
        loadUserInfo,
        logout,
        resetState,
    };
});
