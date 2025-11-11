<template>
  <div class="min-h-screen bg-cream flex justify-center items-center py-12 px-6">
    <div
      class="w-full max-w-lg bg-white p-10 rounded-2xl shadow-lg border border-gray-100 transition-all hover:shadow-xl"
    >
      <!-- 뒤로가기 -->
      <button
        @click="goBack"
        class="text-sm text-gray-500 mb-6 hover:text-dark transition flex items-center gap-1"
      >
        ← <span>뒤로가기</span>
      </button>

      <!-- 제목 -->
      <h1 class="text-2xl font-bold mb-10 text-center text-dark flex items-center justify-center gap-3">
        <Clapperboard :size="28" />
        연기 연습 방 만들기
      </h1>

      <!-- 폼 -->
      <form @submit.prevent="createRoom" class="space-y-6">
        <!-- 방 이름 -->
        <div>
          <label class="block text-sm font-medium mb-2 text-gray-700">방 이름</label>
          <input
            v-model="roomName"
            type="text"
            placeholder="방 이름을 입력하세요"
            class="w-full border border-gray-300 rounded-lg px-4 py-3 focus:ring-2 focus:ring-primary focus:border-primary transition"
            required
          />
        </div>

        <!-- 대본 입력 -->
        <div>
          <label class="block text-sm font-medium mb-2 text-gray-700">대본 입력</label>
          <textarea
            v-model="scriptText"
            placeholder="연기할 대본을 입력하세요"
            class="w-full border border-gray-300 rounded-lg px-4 py-3 h-48 focus:ring-2 focus:ring-primary focus:border-primary transition"
            required
          ></textarea>
        </div>

        <!-- 공개 여부 -->
        <div>
          <label class="block text-sm font-medium mb-2 text-gray-700">공개 여부</label>
          <select
            v-model="status"
            class="w-full border border-gray-300 rounded-lg px-4 py-3 focus:ring-2 focus:ring-primary focus:border-primary transition"
          >
            <option value="WAIT">대기 중 (공개)</option>
            <option value="PRIVATE">비공개</option>
          </select>
        </div>

        <!-- 버튼 -->
        <button
          type="submit"
          class="w-full btn-primary flex items-center justify-center gap-2"
        >
          <Plus :size="20" />
          방 생성
        </button>
      </form>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { Clapperboard, Plus } from 'lucide-vue-next'
import axios from 'axios'

const router = useRouter()
const roomName = ref('')
const scriptText = ref('')
const status = ref('WAIT')

const createRoom = async () => {
  console.log('=== 방 생성 시도 ===')
  console.log('API URL:', import.meta.env.VITE_API_BASE_URL)
  
  try {
    const res = await axios.post(`${import.meta.env.VITE_API_BASE_URL}/rooms`, {
      title: roomName.value,
      script_content: scriptText.value,
      status: status.value,
    })
    console.log('Response:', res.data)
    const roomId = res.data.id
    alert('방이 생성되었습니다!')
    router.push(`/rooms/${roomId}`)
  } catch (err) {
    console.error('Room create error:', err)
    alert('방 생성 실패: ' + (err.response?.data?.message || err.message))
  }
}

const goBack = () => router.back()
</script>