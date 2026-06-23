import { defineStore } from 'pinia';
import { ref } from 'vue';
import { useThemeTransition } from '@/composables/useThemeTransition';
import { getUserSettings, saveUserSettings } from '@/api/setting';
import { ElMessage } from 'element-plus';
const DEFAULTS = {
    theme: 'light',
    layoutSize: 'default',
    fixedHeader: true,
    showLogo: true,
    showTagsView: true,
    showBreadcrumb: true,
};
/**
 * App Store — 侧边栏、主题、导航设置
 *
 * 持久化策略（纯 MySQL）：
 * - 登录后从 sys_user_setting 表加载
 * - 用户在导航设置面板修改后点击「保存设置」一次性提交
 * - 面板内修改即时生效（视觉预览），但不自动保存
 */
export const useAppStore = defineStore('app', () => {
    // ===== 侧边栏 =====
    const sidebarCollapsed = ref(false);
    const device = ref('desktop');
    // ===== 主题 =====
    const themeManager = useThemeTransition();
    const theme = ref(themeManager.initTheme());
    // ===== 导航设置（初始默认值，登录后 DB 覆盖） =====
    const layoutSize = ref(DEFAULTS.layoutSize);
    const fixedHeader = ref(DEFAULTS.fixedHeader);
    const showLogo = ref(DEFAULTS.showLogo);
    const showTagsView = ref(DEFAULTS.showTagsView);
    const showBreadcrumb = ref(DEFAULTS.showBreadcrumb);
    let dbLoaded = false;
    // ===== 收集当前设置 =====
    function collectSettings() {
        return {
            theme: theme.value,
            layoutSize: layoutSize.value,
            fixedHeader: String(fixedHeader.value),
            showLogo: String(showLogo.value),
            showTagsView: String(showTagsView.value),
            showBreadcrumb: String(showBreadcrumb.value),
        };
    }
    // ===== 从数据库加载 =====
    async function loadSettingsFromDb() {
        if (dbLoaded)
            return;
        try {
            const db = await getUserSettings();
            if (db && Object.keys(db).length > 0) {
                if (db.theme) {
                    theme.value = db.theme;
                    themeManager.setTheme(theme.value);
                }
                if (db.layoutSize)
                    layoutSize.value = db.layoutSize;
                if ('fixedHeader' in db)
                    fixedHeader.value = db.fixedHeader === 'true';
                if ('showLogo' in db)
                    showLogo.value = db.showLogo === 'true';
                if ('showTagsView' in db)
                    showTagsView.value = db.showTagsView === 'true';
                if ('showBreadcrumb' in db)
                    showBreadcrumb.value = db.showBreadcrumb === 'true';
            }
            dbLoaded = true;
        }
        catch { /* 未登录，使用默认值 */ }
    }
    // ===== 手动保存到数据库（导航设置面板点击「保存设置」时调用） =====
    async function saveSettingsToDb() {
        try {
            await saveUserSettings(collectSettings());
            ElMessage.success('导航设置已保存');
        }
        catch {
            ElMessage.error('保存失败，请稍后重试');
        }
    }
    // ===== Sidebar =====
    function toggleSidebar() { sidebarCollapsed.value = !sidebarCollapsed.value; }
    // ===== Theme =====
    function setTheme(mode) {
        theme.value = mode;
        themeManager.setTheme(mode);
    }
    function toggleTheme(event) {
        theme.value = themeManager.toggleTheme(event);
    }
    // ===== 批量设置（面板开关即时预览用） =====
    function updateNavSettings(settings) {
        if (settings.theme !== undefined)
            setTheme(settings.theme);
        if (settings.layoutSize !== undefined)
            layoutSize.value = settings.layoutSize;
        if (settings.fixedHeader !== undefined)
            fixedHeader.value = settings.fixedHeader;
        if (settings.showLogo !== undefined)
            showLogo.value = settings.showLogo;
        if (settings.showTagsView !== undefined)
            showTagsView.value = settings.showTagsView;
        if (settings.showBreadcrumb !== undefined)
            showBreadcrumb.value = settings.showBreadcrumb;
    }
    /** 重置为默认值（仅本地，需手动保存才持久化） */
    function resetNavSettings() {
        setTheme(DEFAULTS.theme);
        layoutSize.value = DEFAULTS.layoutSize;
        fixedHeader.value = DEFAULTS.fixedHeader;
        showLogo.value = DEFAULTS.showLogo;
        showTagsView.value = DEFAULTS.showTagsView;
        showBreadcrumb.value = DEFAULTS.showBreadcrumb;
    }
    return {
        sidebarCollapsed, device, theme,
        layoutSize, fixedHeader, showLogo, showTagsView, showBreadcrumb,
        toggleSidebar, setTheme, toggleTheme,
        updateNavSettings, resetNavSettings,
        loadSettingsFromDb, saveSettingsToDb,
    };
});
