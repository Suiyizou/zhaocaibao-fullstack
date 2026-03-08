import './assets/main.css'
import './assets/theme.css' // 引入全局 CSS 变量

import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import SystemLogo from './components/SystemLogo.vue'

// 修复 @stomp/stompjs 在浏览器环境下的 global 变量问题
if (typeof window.global === 'undefined') {
  window.global = window
}

const app = createApp(App)

app.use(router)
app.use(ElementPlus)
app.component('SystemLogo', SystemLogo)

app.mount('#app')
