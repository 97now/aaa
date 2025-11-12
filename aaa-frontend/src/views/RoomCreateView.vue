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
        <!-- ✅ 백엔드의 @RequestParam Long scriptId 와 연결됨 -->
        <div>
          <label class="block text-sm font-medium mb-2 text-gray-700">대본 ID</label>
          <input
            v-model="scriptId"
            type="number"
            placeholder="연결할 대본 ID를 입력하세요"
            class="w-full border border-gray-300 rounded-lg px-4 py-3 focus:ring-2 focus:ring-primary focus:border-primary transition"
            required
          />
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
const scriptId = ref(null)
const user = JSON.parse(localStorage.getItem('user'))  // ✅ 백엔드의 hostId 로 전달될 사용자 정보

// ✅ 백엔드 RoomController.java 와의 매칭 구조 설명
/*
  ▪️ 백엔드 컨트롤러:
     @PostMapping
     public Room createRoom(@RequestParam Long scriptId, @RequestParam Long hostId)

  ▪️ 즉, JSON body(@RequestBody)가 아닌 URL 파라미터로 전송해야 함.
     axios.post(url, null, { params: { scriptId, hostId } })

  ▪️ 최종 요청 형태:
     POST http://localhost:8080/api/rooms?scriptId=1&hostId=3
*/

const createRoom = async () => {
  try {
    // ✅ 두 번째 인자 null → body 없음 (RequestParam 매핑)
    // ✅ 세 번째 인자 params → URL query string으로 전달됨
    const res = await axios.post('http://localhost:8080/api/rooms', null, {
      params: {
        scriptId: scriptId.value,  // 대본 ID
        hostId: user.id            // 현재 로그인한 사용자 ID
      }
    })

    // ✅ 백엔드가 반환하는 Room 객체에는 roomUuid, id, status, script, host 등이 포함됨
    const roomUuid = res.data.roomUuid
    alert(`방이 생성되었습니다! (UUID: ${roomUuid})`)

    // ✅ 생성된 Room의 id 기준으로 상세 페이지 이동
    router.push(`/rooms/${res.data.id}`)
  } catch (err) {
    console.error('방 생성 실패:', err)
    alert('방 생성 중 오류가 발생했습니다.')
  }
}

const goBack = () => router.back()
</script>