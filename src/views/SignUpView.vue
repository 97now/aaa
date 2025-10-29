<template>
  <div class="min-h-screen flex items-center justify-center py-12">
    <div class="card max-w-md w-full">
      <h2 class="text-2xl font-bold mb-6 text-center">회원가입</h2>
      <p class="text-gray-600 text-center mb-6">아래 정보를 입력하여 회원가입을 완료하세요.</p>
      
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
        
        <p class="text-sm text-gray-500">비밀번호는 안전하게 암호화되어 저장됩니다.</p>
        
        <button type="submit" class="w-full btn-primary">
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

const handleSignUp = () => {
  console.log('회원가입:', { email: email.value, nickname: nickname.value })
  alert('회원가입 성공! (실제 API 연동 필요)')
  router.push('/login')
}
</script>