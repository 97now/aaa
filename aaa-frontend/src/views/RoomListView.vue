<template>
  <div class="max-w-6xl mx-auto px-6 py-12 mt-16">
    <div class="flex justify-between items-center mb-10">
      <h1 class="text-3xl font-bold flex items-center space-x-2 text-dark">
        <span>🎬</span><span>연기 연습 대기실</span>
      </h1>
      <router-link
        to="/rooms/create"
        class="bg-primary text-white px-5 py-2 rounded-lg font-semibold hover:opacity-90 transition"
      >
        + 방 만들기
      </router-link>
    </div>

    <!-- 방 목록 -->
    <div v-if="rooms.length" class="space-y-6">
      <div
        v-for="room in rooms"
        :key="room.id"
        class="flex justify-between items-center bg-white rounded-lg shadow-md p-6 hover:shadow-lg transition"
      >
        <div>
          <h2 class="text-xl font-semibold mb-1">
            {{ room.title || '제목 없음' }}
          </h2>
          <p class="text-gray-600 text-sm">
            상태: {{ room.status === 'WAIT' ? '대기 중' : room.status }}
          </p>
        </div>
        <router-link
          :to="`/rooms/${room.id}`"
          class="bg-primary text-white px-5 py-2 rounded-lg font-semibold hover:opacity-90 transition"
        >
          입장
        </router-link>
      </div>
    </div>

    <p v-else class="text-gray-500 text-center mt-20">
      현재 대기 중인 연습방이 없습니다.
    </p>
  </div>
</template>

<script setup>
import axios from 'axios'
import { ref, onMounted } from 'vue'

const rooms = ref([])

const fetchRooms = async () => {
  try {
    const res = await axios.get('http://localhost:8080/api/rooms')
    rooms.value = res.data || []
  } catch (err) {
    console.warn('API 연결 전 — 임시 데이터 표시')
    rooms.value = [
      { id: 1, title: '테스트 방 1', status: 'WAIT' },
      { id: 2, title: '테스트 방 2', status: 'WAIT' }
    ]
  }
}

onMounted(fetchRooms)
</script>
