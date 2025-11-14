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

      <!-- ✅ 방 목록 (백엔드 Room 엔티티 기반 렌더링) -->
      <!-- Room.java 구조:
           id(Long), roomUuid(String), script(Script 객체), host(User 객체), status(String)
           └ script.title 로 대본 제목 표시
      -->
      <div v-if="rooms.length" class="grid sm:grid-cols-2 lg:grid-cols-3 gap-8">
        <div
          v-for="room in rooms"
          :key="room.id"
          class="bg-white rounded-xl shadow-md p-6 hover:shadow-xl transition-all transform hover:-translate-y-1 border border-gray-100 flex flex-col justify-between"
        >
          <div>
            <!-- ✅ 백엔드의 room.script.title 과 연결 -->
            <h2 class="text-xl font-semibold mb-2 text-dark truncate">
              🎬 대본: {{ room.script?.title || '제목 없음' }}
            </h2>

            <!-- ✅ 백엔드의 room.id 필드 표시 -->
            <p class="text-sm text-gray-600 mb-1">
              방 번호: <span class="font-mono">#{{ room.id }}</span>
            </p>

            <!-- ✅ 백엔드의 room.status (waiting / active / closed) 값 표시 -->
            <p
              class="text-sm font-medium"
              :class="room.status === 'waiting' ? 'text-green-600' : 'text-gray-500'"
            >
              상태: 
              {{ room.status === 'waiting' ? '대기 중' 
                : room.status === 'active' ? '진행 중' 
                : '종료됨' }}
            </p>
          </div>

          <!-- ✅ 상세 페이지 이동 (id 기반) -->
          <div class="mt-6 flex justify-end">
            <router-link
              v-if="room.status === 'waiting'"
              :to="`/rooms/${room.id}`"
              class="bg-red-700 text-white px-5 py-2 rounded-lg font-semibold hover:bg-red-800 transition shadow-md flex items-center gap-2"
            >
              <LogIn :size="18" />
              입장
            </router-link>
            <button
              v-else
              disabled
              class="bg-gray-400 text-white px-5 py-2 rounded-lg font-semibold cursor-not-allowed flex items-center gap-2"
            >
              <LogIn :size="18" />
              {{ room.status === 'active' ? '진행 중' : '종료됨' }}
            </button>
          </div>
        </div>
      </div>

      <!-- 대기방이 없을 때 -->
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

/*
  ✅ 백엔드 연결 설명
  RoomController.java

  @GetMapping
  public List<Room> getAllRooms() {
      return roomService.getAllRooms();
  }

  ▪️ 즉, 아래 axios.get()은 해당 메서드로 직접 연결됨.
  ▪️ 응답으로 Room 객체 리스트(JSON 배열)가 반환됨.
  ▪️ Vue에서 res.data 로 받아 rooms.value 에 저장 후 렌더링.
*/
const fetchRooms = async () => {
  try {
    // ✅ 실제 API 요청
    const res = await axios.get(`${import.meta.env.VITE_API_BASE_URL}/api/rooms`)

    /*
      ✅ 응답 예시
      [
        {
          "id": 1,
          "roomUuid": "b1a2c3d4-...-e5f6",
          "script": { "id": 2, "title": "감정 연기 연습" },
          "host": { "id": 1, "nickname": "재호" },
          "status": "waiting"
        }
      ]
    */
    rooms.value = res.data || []
  } catch (err) {
    console.error('방 목록 조회 실패:', err)
  }
}

onMounted(fetchRooms)
</script>
