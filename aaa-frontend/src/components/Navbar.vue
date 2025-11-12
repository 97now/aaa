<template>
  <nav class="bg-white shadow-sm border-b border-gray-200 sticky top-0 z-50">
    <div class="max-w-7xl mx-auto px-6 py-2 flex justify-between items-center">
      <router-link to="/" class="flex items-center space-x-3">
        <div class="bg-white p-2 rounded-lg">
          <img 
            src="/aaa 로고.png" 
            alt="AAA Logo" 
            class="h-14 w-auto object-contain"
            style="filter: drop-shadow(0 1px 2px rgba(0,0,0,0.1));"
          />
        </div>
        <span class="text-2xl font-bold text-red-700">AAA</span>
      </router-link>

      <div class="flex items-center">
        <router-link 
          v-if="!isLoggedIn" 
          to="/login" 
          class="px-6 py-2 text-red-700 hover:text-red-800 font-semibold transition-colors"
        >
          로그인
        </router-link>
        
        <button 
          v-else 
          @click="logout" 
          class="px-6 py-2 text-gray-700 hover:text-red-700 font-semibold transition-colors"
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
import { Drama } from 'lucide-vue-next'

const router = useRouter()
const isLoggedIn = ref(false)

onMounted(() => {
  const user = localStorage.getItem('user')
  if (user) isLoggedIn.value = true
})

const logout = () => {
  if (confirm('로그아웃 하시겠습니까?')) {
    localStorage.removeItem('user')
    isLoggedIn.value = false
    alert('로그아웃 되었습니다.')
    router.push('/')
  }
}
</script>