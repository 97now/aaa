<template>
  <div class="min-h-screen bg-cream flex items-center justify-center py-12 px-6">
    <div class="card max-w-md w-full">
      <h2 class="text-2xl font-bold mb-8 text-center text-dark">회원가입</h2>
      
      <form @submit.prevent="handleSignUp" class="space-y-4">
        <div>
          <label class="block text-sm font-medium mb-2">이메일</label>
          <input 
            v-model="email" 
            type="email" 
            placeholder="이메일 주소를 입력하세요"
            class="w-full px-4 py-3 rounded-lg border border-gray-300 focus:outline-none focus:ring-2 focus:ring-primary"
            required
          />
        </div>
        
        <div>
          <label class="block text-sm font-medium mb-2">닉네임</label>
          <input 
            v-model="nickname" 
            type="text" 
            placeholder="사용하실 닉네임을 입력하세요"
            class="w-full px-4 py-3 rounded-lg border border-gray-300 focus:outline-none focus:ring-2 focus:ring-primary"
            required
          />
        </div>
        
        <div>
          <label class="block text-sm font-medium mb-2">비밀번호</label>
          <input 
            v-model="password" 
            type="password" 
            placeholder="비밀번호를 입력하세요"
            class="w-full px-4 py-3 rounded-lg border border-gray-300 focus:outline-none focus:ring-2 focus:ring-primary"
            required
          />
        </div>
        
        <button type="submit" class="w-full btn-primary mt-2">
          회원가입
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
const nickname = ref('')
const password = ref('')

const handleSignUp = async () => {
  console.log('=== 회원가입 시도 ===')
  console.log('API URL:', import.meta.env.VITE_API_BASE_URL)
  console.log('Data:', { email: email.value, nickname: nickname.value })
  
  try {
    const res = await fetch(`${import.meta.env.VITE_API_BASE_URL}/api/users/register`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ email: email.value, nickname: nickname.value, password: password.value })
    })
    
    console.log('Response status:', res.status)
    console.log('Response headers:', Object.fromEntries(res.headers.entries()))
    
    if (!res.ok) {
      const errorText = await res.text()
      console.error('Error response:', errorText)
      throw new Error(`서버 오류 (${res.status})`)
    }
    
    const data = await res.json()
    console.log('Success response:', data)
    
    localStorage.setItem('user', JSON.stringify(data))
    alert(`회원가입 성공! ${nickname.value}님, 환영합니다.`)
    router.push('/login')
  } catch (err) {
    console.error('Signup error:', err)
    console.log('백엔드 연결 실패 - localStorage로 대체')
    
    localStorage.setItem('user', JSON.stringify({ 
      email: email.value, 
      nickname: nickname.value, 
      id: Date.now() 
    }))
    alert(`회원가입 성공! ${nickname.value}님, 환영합니다. (로컬 저장)`)
    router.push('/login')
  }
}
</script>