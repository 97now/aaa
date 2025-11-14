<template>
  <div class="min-h-screen bg-cream">
    <div class="max-w-6xl mx-auto px-6 py-16">
      <!-- 상단 헤더 -->
      <div class="flex justify-between items-center mb-12">
        <h1 class="text-3xl font-bold flex items-center gap-3 text-dark">
          <Video :size="32" />
          <span>연기 연습 대기실</span>
        </h1>
        <router-link
          to="/rooms/create"
          class="btn-primary flex items-center gap-2"
        >
          <Plus :size="20" />
          방 만들기
        </router-link>
      </div>

      <!-- 방 목록 -->
      <div v-if="rooms.length" class="grid sm:grid-cols-2 lg:grid-cols-3 gap-8">
        <div
          v-for="room in rooms"
          :key="room.id"
          class="bg-white rounded-xl shadow-md p-6 hover:shadow-xl transition-all transform hover:-translate-y-1 border border-gray-100 flex flex-col justify-between"
        >
          <div>
            <!-- 대본 제목 -->
            <h2 class="text-xl font-semibold mb-2 text-dark truncate">
              🎬 대본: {{ room.script?.title || '제목 없음' }}
            </h2>

            <!-- 방 번호 -->
            <p class="text-sm text-gray-600 mb-1">
              방 번호: <span class="font-mono">#{{ room.id }}</span>
            </p>

            <!-- 상태 -->
            <p
              class="text-sm font-medium"
              :class="room.status === 'waiting' ? 'text-green-600' : 'text-gray-500'"
            >
              상태:
              {{ room.status === 'waiting' ? '대기 중' 
                : room.status === 'active' ? '진행 중' 
                : '종료됨' }}
            </p>

            <!-- 인원 표시 (currentCount 필요) -->
            <p class="text-sm font-semibold mt-1"
               :class="room.currentCount >= 2 ? 'text-red-600' : 'text-green-700'">
              인원: {{ room.currentCount }}/2
            </p>
          </div>

          <!-- 입장 버튼 -->
          <div class="mt-6 flex justify-end">
            <router-link
              :to="room.currentCount < 2 ? `/rooms/${room.id}` : ''"
              :class="[
                'px-5 py-2 rounded-lg font-semibold transition shadow-md flex items-center gap-2',
                room.currentCount < 2
                  ? 'bg-red-700 text-white hover:bg-red-800'
                  : 'bg-gray-300 text-gray-600 cursor-not-allowed'
              ]"
              :style="room.currentCount >= 2 ? 'pointer-events: none;' : ''"
            >
              <LogIn :size="18" />
              {{ room.currentCount < 2 ? '입장' : '꽉 찼음' }}
            </router-link>
          </div>
        </div>
      </div>

      <!-- 대기방 없음 -->
      <p v-else class="text-gray-500 text-center mt-20 text-lg">
        현재 대기 중인 연습방이 없습니다.
      </p>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Video, Plus, LogIn } from 'lucide-vue-next'
import axios from 'axios'

const rooms = ref([])

const fetchRooms = async () => {
  try {
    const res = await axios.get(`${import.meta.env.VITE_API_BASE_URL}/api/rooms`)

    // room.currentCount가 없는 경우 0으로 초기화 (백엔드 패치 전 안전장치)
    rooms.value = res.data.map(r => ({
      ...r,
      currentCount: r.currentCount ?? 0
    }))
  } catch (err) {
    console.error('방 목록 조회 실패:', err)
  }
}

onMounted(fetchRooms)
</script>
