import { createApp } from 'vue'
import './style.css'
import App from './App.vue'
import 'vue-virtual-scroller/dist/vue-virtual-scroller.css'
import router from './router'

const app = createApp(App)
app.use(router)
app.mount('#app')
