import { createApp } from 'vue';
import { createPinia } from 'pinia';
import ElementPlus from 'element-plus';
import * as ElementPlusIconsVue from '@element-plus/icons-vue';
import 'element-plus/dist/index.css';
import 'element-plus/theme-chalk/dark/css-vars.css';
import App from './App.vue';
import router from './router';
import { registerDirectives } from './directive';
import { useConfigStore } from './stores/modules/config';
import './assets/styles/reset.css';
import './assets/styles/variables.css';
import './assets/styles/dark.css';
import './assets/styles/element-override.css';
import './assets/styles/view-transition.css';
import './assets/styles/transition.css';
async function bootstrap() {
    const app = createApp(App);
    const pinia = createPinia();
    app.use(pinia);
    app.use(router);
    app.use(ElementPlus, { size: 'default' });
    registerDirectives(app);
    // 注册所有Element Plus图标
    for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
        app.component(key, component);
    }
    // 启动时从数据库加载系统配置 → 注入CSS变量 → 设置标题
    const configStore = useConfigStore();
    await configStore.loadConfigs();
    app.mount('#app');
}
bootstrap();
