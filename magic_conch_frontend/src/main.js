import './assets/main.css'

import { createApp } from 'vue'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import App from './App.vue'
import router from './router'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import VueAudio from 'vue-audio-better'
import axios from "axios";

const app = createApp(App)
axios.defaults.baseURL = 'http://localhost:8080'
axios.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (
      token &&
      config.url &&
      !config.url.includes('/user/login') &&
      !config.url.includes('/user/register')
  ) {
    config.headers = config.headers || {}
    config.headers.Authorization = `Bearer ${token}`
  }

  return config
})


// 全局注册 Element Plus 图标组件
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

app.use(VueAudio)
app.use(ElementPlus)
app.use(router)
app.mount('#app')
