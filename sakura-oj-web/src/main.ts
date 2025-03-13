import { createApp } from 'vue'
import router from '@/router'
// 导入路由守卫
import '@/router/router-guard'
import { createPinia } from 'pinia'
import ArcoVue from '@arco-design/web-vue';
// 额外引入图标库
import ArcoVueIcon from '@arco-design/web-vue/es/icon';
import App from './App.vue';
import '@arco-themes/vue-sakura-loong/css/arco.css'
import '@assets/styles/reset.css';
const pinia = createPinia()
const app = createApp(App);
app.use(router);
app.use(pinia)
app.use(ArcoVue);
app.use(ArcoVueIcon);

app.mount('#app');