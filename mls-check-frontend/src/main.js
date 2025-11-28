/**
 * 应用入口文件
 * 设计部工作量考核系统 - 前端
 */
import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'

import App from './App.vue'
import router from './router'
import './assets/styles/global.scss'

// 导入自定义指令
import { vLazy } from './directives/lazyLoad'

// 创建Vue应用实例
const app = createApp(App)

// 注册全局指令
app.directive('lazy', vLazy)

// 注册Element Plus图标
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

// 使用Pinia状态管理
app.use(createPinia())

// 使用路由
app.use(router)

// 使用Element Plus（中文语言包）
app.use(ElementPlus, {
  locale: zhCn,
})

// 挂载应用
app.mount('#app')

