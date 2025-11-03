import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '../views/HomeView.vue'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: HomeView
  },
  {
    path: '/signup',
    name: 'SignUp',
    component: () => import('../views/SignUpView.vue')
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/LoginView.vue')
  },
  {
    path: '/scripts',
    name: 'ScriptList',
    component: () => import('../views/ScriptListView.vue')
  },
  {
    path: '/scripts/create',
    name: 'ScriptCreate',
    component: () => import('../views/ScriptCreateView.vue')
  },
  {
    path: '/scripts/:id',
    name: 'ScriptDetail',
    component: () => import('../views/ScriptDetailView.vue')
  },
  // ✅ [변경점 시작]
  {
    path: '/rooms',
    name: 'RoomList',
    component: () => import('../views/RoomListView.vue') // 대기실
  },
  {
    path: '/rooms/:id',
    name: 'RoomDetail',
    component: () => import('../views/RoomView.vue') // 실제 화상연습 화면
  },
  // ✅ [변경점 끝]
  {
  path: '/rooms/create',
  name: 'RoomCreate',
  component: () => import('../views/RoomCreateView.vue')
}
]



const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
