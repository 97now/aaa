<template>
  <div class="min-h-screen flex items-center justify-center py-12">
    <div class="card max-w-md w-full">
      <h2 class="text-2xl font-bold mb-6 text-center">로그인</h2>
      <p class="text-gray-600 text-center mb-6">로그인 시 정보는 localStorage에 저장됩니다.</p>
      
      <form @submit.prevent="handleLogin" class="space-y-4">
        <div>
          <label class="block text-sm font-medium mb-2">이메일</label>
          <input 
            v-model="email" 
            type="email" 
            placeholder="이메일"
            class="w-full px-4 py-3 rounded-lg border border-gray-300 focus:outline-none focus:ring-2 focus:ring-primary"
            required
          />
        </div>
        
        <div>
          <label class="block text-sm font-medium mb-2">비밀번호</label>
          <input 
            v-model="password" 
            type="password" 
            placeholder="비밀번호"
            class="w-full px-4 py-3 rounded-lg border border-gray-300 focus:outline-none focus:ring-2 focus:ring-primary"
            required
          />
        </div>
        
        <button type="submit" class="w-full btn-primary">
          로그인
        </button>
        
        <button type="button" @click="$router.push('/signup')" class="w-full btn-outline">
          회원가입 하러가기
        </button>
      </form>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const email = ref('')
const password = ref('')

const handleLogin = () => {
  const user = { email: email.value, nickname: '테스트유저', id: 1 }
  localStorage.setItem('user', JSON.stringify(user))
  alert('로그인 성공!')
  router.push('/')
  window.location.reload() // Navbar 업데이트용
}
</script>