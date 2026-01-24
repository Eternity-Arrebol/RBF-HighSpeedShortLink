
import { createApp } from 'vue'
import { createPinia } from 'pinia'

import App from './App.vue'
import router from './router'
import "./styles/index.scss"
//引入全局element-plus样式
// import "element-plus/dist/index.css";

// 导入icon图标
// import * as ElementPlusIconsVue from "@element-plus/icons-vue";

// 暗黑模式
// import 'element-plus/theme-chalk/dark/css-vars.css'

const app = createApp(App);
// 给app绑定图标
/* for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
    app.component(key, component);
} */
app.use(router).use(createPinia()).mount("#app");
