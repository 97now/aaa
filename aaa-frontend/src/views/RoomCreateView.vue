<template>
  <div class="min-h-screen bg-cream flex justify-center items-center py-12 px-6">
    <div class="w-full max-w-lg bg-white p-10 rounded-2xl shadow-lg border border-gray-100 hover:shadow-xl">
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
        <!-- ✅ script 테이블과 연결 -->
        <div>
          <label class="block text-sm font-medium mb-2 text-gray-700">대본 선택</label>
          <select
            v-model="selectedScriptId"
            class="w-full border border-gray-300 rounded-lg px-4 py-3 focus:ring-2 focus:ring-primary focus:border-primary transition"
            required
          >
            <option value="" disabled>대본을 선택하세요</option>
            <option v-for="script in scripts" :key="script.id" :value="script.id">
              {{ script.title }}
            </option>
          </select>
          <p class="text-xs text-gray-500 mt-2">
            대본이 없다면
            <router-link to="/scripts/create" class="text-primary hover:underline">
              대본 생성
            </router-link>
            을 먼저 해주세요.
          </p>
        </div>

        <button type="submit" class="w-full btn-primary flex items-center justify-center gap-2">
          <Plus :size="20" />
          방 생성
        </button>
      </form>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Clapperboard, Plus } from 'lucide-vue-next'
import axios from 'axios'

const router = useRouter()
const selectedScriptId = ref('')
const scripts = ref([])
const user = ref(null)

// ✅ script 목록을 불러와서 선택 가능하게
onMounted(async () => {
  const userStr = localStorage.getItem('user')
  if (!userStr) {
    alert('로그인이 필요합니다.')
    router.push('/login')
    return
  }
  user.value = JSON.parse(userStr)

  try {
    const res = await axios.get(`${import.meta.env.VITE_API_BASE_URL}/api/scripts`)
    scripts.value = res.data || []
  } catch (err) {
    console.error('대본 목록 로드 실패:', err)
  }
})

// ✅ 실제 백엔드에 연결되는 방 생성 요청
const createRoom = async () => {
  if (!user.value) {
    alert('로그인이 필요합니다.')
    router.push('/login')
    return
  }

  if (!selectedScriptId.value) {
    alert('대본을 선택해주세요.')
    return
  }

  try {
    const res = await axios.post(
      `${import.meta.env.VITE_API_BASE_URL}/api/rooms`,
      null,
      {
        params: {
          scriptId: selectedScriptId.value,
          hostId: user.value.id,
        },
      }
    )
    router.push(`/rooms/${res.data.id}`)
  } catch (err) {
    console.error('방 생성 실패:', err)
    console.error('에러 상세:', err.response?.data)
    
    let errorMsg = '방 생성에 실패했습니다.\n'
    if (err.response?.data?.message) {
      errorMsg += err.response.data.message
    } else if (err.response?.status === 500) {
      errorMsg += '선택한 대본이 존재하지 않거나 서버 오류가 발생했습니다.'
    } else {
      errorMsg += '다시 시도해주세요.'
    }
    alert(errorMsg)
  }
}

const goBack = () => router.back()
</script>
