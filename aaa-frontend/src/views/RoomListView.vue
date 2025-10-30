<template>
  <div class="max-w-6xl mx-auto px-6 py-12">
    <h1 class="text-3xl font-bold mb-8 text-center">🎬 연기 연습 대기실</h1>

    <!-- 대기중인 방 목록 -->
    <div class="space-y-4">
      <div v-for="room in roomList" :key="room.id" class="flex justify-between items-center bg-white rounded-lg shadow p-4">
        <div>
          <h2 class="text-xl font-semibold">{{ room.title }}</h2>
          <p class="text-gray-600 text-sm">{{ room.current }}/{{ room.max }}명 참여 중</p>
        </div>
        <button
          class="bg-primary hover:bg-[#4F96B5] text-white px-4 py-2 rounded transition"
          @click="enterRoom(room.id)"
        >
      입장
</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
const router = useRouter()

const roomList = ref([
  { id: '1', title: '초보 배우 모여라', current: 3, max: 6 },
  { id: '2', title: '오디션 준비방', current: 2, max: 4 },
  { id: '3', title: '발성 연습해요', current: 1, max: 2 }
])

const enterRoom = (roomId) => {
  router.push(`/rooms/${roomId}`)
}
</script>
