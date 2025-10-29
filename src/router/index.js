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
  {
    path: '/rooms',
    name: 'Room',
    component: () => import('../views/RoomView.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router