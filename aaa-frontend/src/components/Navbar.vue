<template>
  <nav class="bg-gradient-to-r from-red-900 via-red-800 to-amber-900 shadow-lg sticky top-0 z-50">
    <div class="max-w-7xl mx-auto px-6 py-2 flex justify-between items-center">
      <router-link to="/">
        <img 
          src="/aaa 로고2.png" 
          alt="AAA Logo" 
          class="h-16 w-auto"
          style="background: transparent; mix-blend-mode: darken;"
        />
      </router-link>

      <div class="flex items-center">
        <router-link 
          v-if="!isLoggedIn" 
          to="/login" 
          class="px-6 py-2 text-white hover:text-amber-300 font-semibold transition-colors"
        >
          로그인
        </router-link>
        
        <button 
          v-else 
          @click="logout" 
          class="px-6 py-2 text-white hover:text-amber-300 font-semibold transition-colors"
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