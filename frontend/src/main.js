import { createApp } from 'vue'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import App from './App.vue'
import router from './router'
import pinia from './store'
import { useUserStore } from './store/modules/user'
import './styles/global.css'

const app = createApp(App)
app.use(pinia).use(router).use(ElementPlus).mount('#app')

const userStore = useUserStore()
userStore.setupStorageSync()
userStore.syncIdentity()

