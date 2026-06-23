import { defineStore } from 'pinia';
import { ref } from 'vue';
import request from '@/utils/request';
import { applyUiTokens } from '@/composables/useDesignTheme';
/** 系统配置 Store —— 启动时拉取数据库配置，注入 CSS 变量，全站响应式生效 */
export const useConfigStore = defineStore('config', () => {
    // ===== 文本类配置 =====
    const systemName = ref('舞宇开发框架');
    const systemVersion = ref('1.0.0');
    const loginDesign = ref('default');
    const captchaEnabled = ref(false);
    const userInitPwd = ref('123456');
    const dataPanelEnabled = ref(false);
    // ===== 颜色类配置 =====
    const primaryColor = ref('#3b82f6');
    const successColor = ref('#10b981');
    const warningColor = ref('#f59e0b');
    const dangerColor = ref('#ef4444');
    /** 是否已加载 */
    const loaded = ref(false);
    /**
     * 根据基准色生成 10 级色阶（与 Tailwind 色板一致）
     * 简化算法：以基准色为 500，向两端线性插值
     */
    function generateColorScale(hex) {
        const rgb = hexToRgb(hex);
        // 使用 HSL 生成更自然的色阶
        const hsl = rgbToHsl(rgb.r, rgb.g, rgb.b);
        const scale = {};
        const levels = [50, 100, 200, 300, 400, 500, 600, 700, 800, 900];
        for (const level of levels) {
            const factor = (level - 500) / 500; // -0.9 ~ 0.8
            let l;
            if (level < 500) {
                l = Math.min(0.95, hsl.l + (0.95 - hsl.l) * Math.abs(factor) * 0.85);
            }
            else if (level > 500) {
                l = Math.max(0.08, hsl.l - hsl.l * factor * 0.7);
            }
            else {
                l = hsl.l;
            }
            const s = level < 500
                ? Math.max(0.2, hsl.s - Math.abs(factor) * 0.5)
                : Math.min(1, hsl.s + factor * 0.3);
            scale[`--color-primary-${level}`] = hslToHex(hsl.h, s, l);
        }
        return scale;
    }
    function hexToRgb(hex) {
        const h = hex.replace('#', '');
        return {
            r: parseInt(h.substring(0, 2), 16),
            g: parseInt(h.substring(2, 4), 16),
            b: parseInt(h.substring(4, 6), 16),
        };
    }
    function rgbToHsl(r, g, b) {
        const rf = r / 255, gf = g / 255, bf = b / 255;
        const max = Math.max(rf, gf, bf), min = Math.min(rf, gf, bf);
        let h = 0, s = 0;
        const l = (max + min) / 2;
        if (max !== min) {
            const d = max - min;
            s = l > 0.5 ? d / (2 - max - min) : d / (max + min);
            if (max === rf)
                h = ((gf - bf) / d + (gf < bf ? 6 : 0)) / 6;
            else if (max === gf)
                h = ((bf - rf) / d + 2) / 6;
            else
                h = ((rf - gf) / d + 4) / 6;
        }
        return { h: h * 360, s, l };
    }
    function hslToHex(h, s, l) {
        const hue2rgb = (p, q, t) => {
            if (t < 0)
                t += 1;
            if (t > 1)
                t -= 1;
            if (t < 1 / 6)
                return p + (q - p) * 6 * t;
            if (t < 1 / 2)
                return q;
            if (t < 2 / 3)
                return p + (q - p) * (2 / 3 - t) * 6;
            return p;
        };
        const q = l < 0.5 ? l * (1 + s) : l + s - l * s;
        const p = 2 * l - q;
        const hr = h / 360;
        const r = Math.round(hue2rgb(p, q, hr + 1 / 3) * 255);
        const g = Math.round(hue2rgb(p, q, hr) * 255);
        const b = Math.round(hue2rgb(p, q, hr - 1 / 3) * 255);
        return `#${[r, g, b].map(c => c.toString(16).padStart(2, '0')).join('')}`;
    }
    /** 将颜色配置注入到 document.documentElement.style */
    function injectColors() {
        const root = document.documentElement;
        // 生成主色色阶
        const scale = generateColorScale(primaryColor.value);
        Object.entries(scale).forEach(([key, value]) => {
            root.style.setProperty(key, value);
        });
        // 注入语义色
        root.style.setProperty('--color-success', successColor.value);
        root.style.setProperty('--color-warning', warningColor.value);
        root.style.setProperty('--color-danger', dangerColor.value);
        root.style.setProperty('--color-info', primaryColor.value);
        // 注入文件系统可用变量名
        root.style.setProperty('--sys-primary', primaryColor.value);
        root.style.setProperty('--sys-primary-rgb', hexToRgbString(primaryColor.value));
    }
    function hexToRgbString(hex) {
        const { r, g, b } = hexToRgb(hex);
        return `${r}, ${g}, ${b}`;
    }
    /** 启动时加载所有公开配置（仅首次） */
    async function loadConfigs() {
        if (loaded.value)
            return;
        await _doLoad();
    }
    /** 强制重新加载配置（用于重置后刷新） */
    async function reloadConfigs() {
        await _doLoad();
    }
    /** 实际执行加载逻辑 */
    async function _doLoad() {
        try {
            // 批量加载公开配置
            const keys = [
                'sys_name', 'sys_version', 'sys_login_design',
                'sys_captcha', 'sys_user_init_pwd', 'sys_data_panel',
                'sys_primary_color', 'sys_success_color', 'sys_warning_color', 'sys_danger_color',
            ];
            const results = await Promise.allSettled(keys.map(k => request.get(`/system/configs/key/${k}`)));
            const values = {};
            keys.forEach((k, i) => {
                const r = results[i];
                values[k] = r.status === 'fulfilled' && r.value ? String(r.value).trim() : null;
            });
            // 文本配置
            if (values['sys_name'])
                systemName.value = values['sys_name'];
            if (values['sys_version'])
                systemVersion.value = values['sys_version'];
            if (values['sys_login_design'])
                loginDesign.value = values['sys_login_design'];
            if (values['sys_captcha'])
                captchaEnabled.value = values['sys_captcha'] === 'true';
            if (values['sys_user_init_pwd'])
                userInitPwd.value = values['sys_user_init_pwd'];
            if (values['sys_data_panel'])
                dataPanelEnabled.value = values['sys_data_panel'] === 'true';
            // 颜色配置（校验 hex 格式）
            const hexRe = /^#[0-9a-fA-F]{6}$/;
            if (values['sys_primary_color'] && hexRe.test(values['sys_primary_color']))
                primaryColor.value = values['sys_primary_color'];
            if (values['sys_success_color'] && hexRe.test(values['sys_success_color']))
                successColor.value = values['sys_success_color'];
            if (values['sys_warning_color'] && hexRe.test(values['sys_warning_color']))
                warningColor.value = values['sys_warning_color'];
            if (values['sys_danger_color'] && hexRe.test(values['sys_danger_color']))
                dangerColor.value = values['sys_danger_color'];
            // 注入颜色 CSS 变量
            injectColors();
            // 加载 UI 主题元素（圆角/字体/阴影/输入框，DB优先，硬编码回退）
            applyUiTokens(loginDesign.value);
            // 更新页面标题
            document.title = systemName.value;
            loaded.value = true;
        }
        catch {
            // 后端不可用时使用默认值，CSS 变量已在 variables.css 中有默认值
            injectColors();
            applyUiTokens('default');
        }
    }
    return {
        systemName, systemVersion, loginDesign,
        captchaEnabled, userInitPwd, dataPanelEnabled,
        primaryColor, successColor, warningColor, dangerColor,
        loaded, loadConfigs, reloadConfigs, injectColors,
    };
});
