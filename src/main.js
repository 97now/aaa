import { createApp } from 'vue'
import './style.css'  // ← 이 줄이 있는지 확인!
import App from './App.vue'
import router from './router'

createApp(App).use(router).mount('#app')