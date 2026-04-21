// 添加 process polyfill
import process from 'process'
window.process = process

import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import zhCn from 'element-plus/es/locale/lang/zh-cn'

import App from './App.vue'
import router from './router'
import registerPermission from './utils/permission'

import './styles/index.scss'

const app = createApp(App)

// 注册所有 Element Plus 图标，供菜单和按钮使用
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

// 注册状态管理 Pinia
app.use(createPinia())
// 注册路由管理 Vue Router
app.use(router)
// 注册 UI 组件库 Element Plus，并设置中文语言包
app.use(ElementPlus, {
  locale: zhCn,
})

// 注册按钮级权限控制指令 v-hasPermi
registerPermission(app)

app.mount('#app')