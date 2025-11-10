<template>
  <nav class="bg-white shadow-sm border-b border-gray-200 sticky top-0 z-50">
    <div class="max-w-7xl mx-auto px-6 py-4 flex justify-between items-center">
      <!-- 왼쪽 로고 -->
      <router-link to="/" class="flex items-center space-x-2">
        <span class="text-2xl">🎬</span>
        <span class="text-xl font-bold text-dark">AI Acting Academy</span>
      </router-link>

      <!-- 오른쪽 메뉴 -->
      <div class="flex items-center space-x-6">
        <router-link to="/scripts" class="text-gray-700 hover:text-primary transition">대본</router-link>
        <router-link to="/rooms" class="text-gray-700 hover:text-primary transition">연습</router-link>
        <router-link to="/scripts/create" class="text-gray-700 hover:text-primary transition">생성</router-link>
        
        <!-- 로그인/회원가입 -->
        <div v-if="!isLoggedIn" class="flex items-center space-x-3">
          <router-link to="/login" class="text-gray-700 hover:text-primary transition flex items-center h-[40px]">
            로그인
          </router-link>
          <router-link to="/signup" class="btn-primary flex items-center justify-center h-[40px]">
            회원가입
          </router-link>
        </div>

        <!-- 로그아웃 -->
        <button
          v-else
          @click="logout"
          class="btn-outline flex items-center justify-center h-[40px]"
        >
          로그아웃
        </button>
      </div>
    </div>
  </nav>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const isLoggedIn = ref(false)

onMounted(() => {
  const user = localStorage.getItem('user')
  if (user) isLoggedIn.value = true
})

const logout = () => {
  localStorage.removeItem('user')
  isLoggedIn.value = false
  router.push('/login')
}
</script>
