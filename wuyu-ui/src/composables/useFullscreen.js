import { ref, onMounted, onUnmounted } from 'vue';
/**
 * useFullscreen — 全屏切换
 *
 * 兼容标准 Fullscreen API，自动监听 fullscreenchange 保持状态同步
 *
 * 用法:
 *   const { isFullscreen, toggleFullscreen } = useFullscreen()
 */
export function useFullscreen() {
    const isFullscreen = ref(false);
    function update() {
        isFullscreen.value = !!document.fullscreenElement;
    }
    async function toggleFullscreen() {
        try {
            if (!document.fullscreenElement) {
                await document.documentElement.requestFullscreen();
            }
            else {
                await document.exitFullscreen();
            }
        }
        catch {
            // 浏览器不支持全屏时静默失败
        }
    }
    /** 进入全屏 */
    async function enter() {
        if (!document.fullscreenElement) {
            await document.documentElement.requestFullscreen();
        }
    }
    /** 退出全屏 */
    async function exit() {
        if (document.fullscreenElement) {
            await document.exitFullscreen();
        }
    }
    onMounted(() => {
        document.addEventListener('fullscreenchange', update);
        update();
    });
    onUnmounted(() => {
        document.removeEventListener('fullscreenchange', update);
    });
    return { isFullscreen, toggleFullscreen, enter, exit };
}
