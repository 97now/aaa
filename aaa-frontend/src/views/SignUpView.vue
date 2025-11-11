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
  // 임시: 백엔드 서버 준비 중이므로 localStorage에 저장
  localStorage.setItem('user', JSON.stringify({ 
    email: email.value, 
    nickname: nickname.value, 
    id: Date.now() 
  }))
  alert('회원가입 성공! (백엔드 연결 전 임시 처리)')
  router.push('/login')
  
  /* 백엔드 연결 후 사용
  try {
    const res = await fetch(`${import.meta.env.VITE_API_BASE_URL}/users/register`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ email: email.value, nickname: nickname.value, password: password.value })
    })
    if (!res.ok) throw new Error(`서버 오류 (${res.status})`)
    alert('회원가입 성공!')
    router.push('/login')
  } catch (err) {
    alert('회원가입 실패: ' + err.message)
  }
  */
}
</script>