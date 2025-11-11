<template>
  <div class="min-h-screen bg-cream flex items-center justify-center py-12 px-6">
    <div class="card max-w-md w-full">
      <h2 class="text-2xl font-bold mb-8 text-center text-dark">로그인</h2>
      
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
  // 임시: localStorage에서 사용자 확인
  const savedUser = localStorage.getItem('user')
  if (savedUser) {
    const user = JSON.parse(savedUser)
    if (user.email === email.value) {
      alert('로그인 성공!')
      router.push('/')
      window.location.reload()
      return
    }
  }
  alert('로그인 실패: 등록되지 않은 사용자입니다.')
  
  /* 백엔드 연결 후 사용
  try {
    const res = await fetch(`${import.meta.env.VITE_API_BASE_URL}/users/login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ email: email.value, password: password.value })
    })
    if (!res.ok) throw new Error('API 연결 실패')
    const user = await res.json()
    localStorage.setItem('user', JSON.stringify(user))
    alert('로그인 성공!')
    router.push('/')
    window.location.reload()
  } catch (err) {
    alert('로그인 실패: ' + err.message)
  }
  */
}
</script>