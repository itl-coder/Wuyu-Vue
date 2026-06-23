/**
 * useThemeTransition — View Transition API 驱动的主题切换动画
 *
 * 效果：点击位置开始圆形扩散，覆盖整个页面
 * 参考：Element Plus 官网 / Shadcn/ui / VitePress
 *
 * 兼容性：
 * - Chrome 111+ / Edge 111+ → View Transition API 圆形扩散
 * - 不支持的浏览器 → 自动降级为全局 transition 渐隐
 */
const THEME_KEY = 'wuyu-theme';
const TRANSITION_DURATION = 500; // ms
const FALLBACK_DURATION = 350;
/** 注入/移除动态 View Transition 样式 */
function injectStyle(id, css) {
    const existing = document.head.querySelector(`style[data-vt="${id}"]`);
    if (existing)
        existing.remove();
    const style = document.createElement('style');
    style.setAttribute('data-vt', id);
    style.textContent = css;
    document.head.appendChild(style);
    return () => style.remove();
}
/** 同步主题到 DOM */
function applyDOM(mode) {
    const html = document.documentElement;
    html.setAttribute('data-theme', mode);
    html.classList.toggle('dark', mode === 'dark');
}
/** 计算从 (x,y) 扩散到覆盖全屏所需的最小半径 */
function calcRadius(x, y) {
    return Math.hypot(Math.max(x, window.innerWidth - x), Math.max(y, window.innerHeight - y));
}
/** View Transition 圆形扩散 */
function viewTransitionReveal(mode, x, y) {
    const endRadius = calcRadius(x, y);
    const id = `vt-${Date.now()}`;
    const transition = document.startViewTransition(() => {
        applyDOM(mode);
    });
    transition.ready.then(() => {
        // 注入裁剪路径动画
        const remove = injectStyle(id, `
      ::view-transition-new(root) {
        clip-path: circle(0px at ${x}px ${y}px);
        animation: ${id} ${TRANSITION_DURATION}ms cubic-bezier(0.4, 0, 0.2, 1) forwards;
      }
      @keyframes ${id} {
        to {
          clip-path: circle(${endRadius}px at ${x}px ${y}px);
        }
      }
    `);
        transition.finished.then(() => remove());
    });
}
/** 降级方案：全局 transition 渐隐 */
function fallbackTransition(mode) {
    const html = document.documentElement;
    html.classList.add('theme-transiting');
    applyDOM(mode);
    setTimeout(() => {
        html.classList.remove('theme-transiting');
    }, FALLBACK_DURATION + 50);
}
// ==================== 导出 ====================
export function useThemeTransition() {
    /** 获取当前主题 */
    function getTheme() {
        return localStorage.getItem(THEME_KEY) || 'light';
    }
    /** 设置主题（无动画） */
    function setTheme(mode) {
        localStorage.setItem(THEME_KEY, mode);
        applyDOM(mode);
    }
    /** 初始化主题（页面加载时调用，无动画） */
    function initTheme() {
        const mode = getTheme();
        applyDOM(mode);
        return mode;
    }
    /**
     * 切换主题（带动画）
     * @param event — 点击事件，用于获取扩散原点
     */
    function toggleTheme(event) {
        const newMode = getTheme() === 'light' ? 'dark' : 'light';
        localStorage.setItem(THEME_KEY, newMode);
        if (document.startViewTransition && event) {
            viewTransitionReveal(newMode, event.clientX, event.clientY);
        }
        else {
            fallbackTransition(newMode);
        }
        return newMode;
    }
    return {
        getTheme,
        setTheme,
        initTheme,
        toggleTheme,
    };
}
