<template>
  <div class="max-w-6xl mx-auto px-6 py-16">
    <!-- 상단 헤더 -->
    <div class="flex justify-between items-center mb-12">
      <h1 class="text-3xl font-bold flex items-center space-x-2 text-dark">
        <span>🎬</span>
        <span>연기 연습 대기실</span>
      </h1>
      <router-link
        to="/rooms/create"
        class="bg-primary text-white px-6 py-3 rounded-lg font-semibold hover:bg-opacity-90 transition transform hover:-translate-y-0.5 shadow-md hover:shadow-lg"
      >
        + 방 만들기
      </router-link>
    </div>

    <!-- 방 목록 (카드형 레이아웃) -->
    <div v-if="rooms.length" class="grid sm:grid-cols-2 lg:grid-cols-3 gap-8">
      <div
        v-for="room in rooms"
        :key="room.id"
        class="bg-white rounded-xl shadow-md p-6 hover:shadow-xl transition-all transform hover:-translate-y-1 border border-gray-100 flex flex-col justify-between"
      >
        <div>
          <h2 class="text-xl font-semibold mb-2 text-dark truncate">
            {{ room.title || '제목 없음' }}
          </h2>
          <p
            class="text-sm font-medium"
            :class="room.status === 'WAIT' ? 'text-green-600' : 'text-gray-500'"
          >
            상태: {{ room.status === 'WAIT' ? '대기 중' : room.status }}
          </p>
        </div>

        <div class="mt-6 flex justify-end">
          <router-link
            :to="`/rooms/${room.id}`"
            class="bg-primary text-white px-5 py-2 rounded-lg font-semibold hover:bg-opacity-90 transition shadow hover:shadow-md"
          >
            입장
          </router-link>
        </div>
      </div>
    </div>

    <!-- 대기방 없을 때 -->
    <p v-else class="text-gray-500 text-center mt-20 text-lg">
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
      { id: 2, title: '테스트 방 2', status: 'WAIT' },
      { id: 3, title: '감정 연기 연습', status: 'WAIT' },
      { id: 4, title: '오디션 준비방', status: 'WAIT' }
    ]
  }
}

onMounted(fetchRooms)
</script>
