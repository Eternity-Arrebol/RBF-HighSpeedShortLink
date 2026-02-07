
import { createApp } from 'vue'
import { createPinia } from 'pinia'

import App from './App.vue'
import router from './router'
import './styles/index.scss'
//引入全局element-plus样式
import 'element-plus/dist/index.css'

const app = createApp(App)
app.use(router).use(createPinia()).mount('#app')
