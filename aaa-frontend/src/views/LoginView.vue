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

const handleLogin = async () => {
  console.log('=== 로그인 시도 ===')
  console.log('API URL:', import.meta.env.VITE_API_BASE_URL)
  console.log('Email:', email.value)
  
  try {
    const res = await fetch(`${import.meta.env.VITE_API_BASE_URL}/users/login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ email: email.value, password: password.value })
    })
    
    console.log('Response status:', res.status)
    console.log('Response headers:', Object.fromEntries(res.headers.entries()))
    
    if (!res.ok) {
      const errorText = await res.text()
      console.error('Error response:', errorText)
      throw new Error(`서버 오류 (${res.status})`)
    }
    
    const user = await res.json()
    console.log('Success response:', user)
    
    localStorage.setItem('user', JSON.stringify(user))
    alert(`환영합니다, ${user.nickname}님!`)
    router.push('/')
    window.location.reload()
  } catch (err) {
    console.error('Login error:', err)
    console.log('백엔드 연결 실패 - localStorage 확인')
    
    const savedUser = localStorage.getItem('user')
    if (savedUser) {
      const user = JSON.parse(savedUser)
      if (user.email === email.value) {
        alert(`환영합니다, ${user.nickname}님! (로컬 로그인)`)
        router.push('/')
        window.location.reload()
        return
      }
    }
    alert('로그인 실패: 회원가입을 먼저 해주세요.')
  }
}
</script>