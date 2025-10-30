<template>
  <div class="min-h-screen bg-cream flex justify-center items-center py-12 px-6">
    <div class="w-full max-w-2xl bg-card-bg p-10 rounded-xl shadow-md">
      <button @click="goBack" class="text-sm text-gray-600 mb-4 hover:text-dark">
        ← 뒤로가기
      </button>

      <h1 class="text-2xl font-bold mb-8 text-center text-dark">연기 연습 방 만들기</h1>

      <form @submit.prevent="createRoom" class="space-y-6">
        <div>
          <label class="block text-sm font-medium mb-2 text-dark">방 이름</label>
          <input
            v-model="roomName"
            type="text"
            placeholder="방 이름을 입력하세요"
            class="w-full border border-gray-300 rounded-lg px-4 py-3 focus:ring-2 focus:ring-primary"
            required
          />
        </div>

        <div>
          <label class="block text-sm font-medium mb-2 text-dark">대본 입력</label>
          <textarea
            v-model="scriptText"
            placeholder="연기할 대본을 입력하세요"
            class="w-full border border-gray-300 rounded-lg px-4 py-3 h-48 focus:ring-2 focus:ring-primary"
            required
          ></textarea>
        </div>

        <div>
          <label class="block text-sm font-medium mb-2 text-dark">공개 여부</label>
          <select
            v-model="status"
            class="w-full border border-gray-300 rounded-lg px-4 py-3 focus:ring-2 focus:ring-primary"
          >
            <option value="WAIT">대기중 (공개)</option>
            <option value="PRIVATE">비공개</option>
          </select>
        </div>

        <button
          type="submit"
          class="w-full bg-primary hover:opacity-90 text-white py-3 rounded-lg font-semibold transition"
        >
          방 생성
        </button>

        <p class="text-center text-sm text-gray-500 mt-2">
          생성 후 자동으로 연습방으로 이동합니다.
        </p>
      </form>
    </div>
  </div>
</template>

<script setup>
import axios from 'axios'
import { ref } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const roomName = ref('')
const scriptText = ref('')
const status = ref('WAIT')

const createRoom = async () => {
  try {
    const res = await axios.post('http://localhost:8080/api/rooms', {
      title: roomName.value,
      script_content: scriptText.value,
      status: status.value
    })
    const roomId = res.data.id
    router.push(`/rooms/${roomId}`)
  } catch (err) {
    console.warn('백엔드 연결 전 — 임시 성공 처리')
    router.push('/rooms')
  }
}

const goBack = () => router.back()
</script>
