<template>
  <div class="min-h-screen bg-cream py-10 px-8 flex flex-col items-center">
    <h1 class="text-3xl font-bold mb-8 flex items-center space-x-2 text-dark">
      <span>🎭</span><span>연기 연습실</span>
    </h1>

    <div class="flex w-full max-w-7xl gap-6">
      <!-- 🎥 왼쪽: 비디오 영역 -->
      <div class="flex-1 relative bg-gray-800 rounded-lg shadow-md overflow-hidden flex justify-center items-center">
        <!-- 상대방(또는 주요 배우) 영상 -->
        <video
          v-if="mainStream"
          ref="remoteVideo"
          autoplay
          playsinline
          class="w-full h-[70vh] object-cover rounded-lg"
        ></video>
        <div v-else class="text-white text-center">
          <div class="text-5xl mb-2">👤</div>
          <p class="text-lg">{{ mainParticipant.name || '상대방 대기 중' }}</p>
        </div>

        <!-- 🔹 내 카메라 (우하단 작은 미리보기) -->
        <div
          class="absolute bottom-4 right-4 bg-gray-900 border-2 border-white rounded-lg shadow-lg overflow-hidden w-48 h-36 flex items-center justify-center"
        >
          <video
            v-if="localStream"
            ref="localVideo"
            autoplay
            muted
            playsinline
            class="w-full h-full object-cover"
          ></video>
          <div v-else class="text-white text-sm">내 카메라</div>
        </div>
      </div>

      <!-- 📜 오른쪽: 대본 영역 -->
      <div class="w-[30%] bg-white rounded-lg shadow-md p-6 overflow-y-auto h-[70vh]">
        <h2 class="text-xl font-semibold mb-4 flex items-center space-x-2">
          <span>📜</span>
          <span>대본</span>
        </h2>
        <div
          v-if="scriptText"
          class="whitespace-pre-line leading-relaxed text-gray-800"
        >
          {{ scriptText }}
        </div>
        <div v-else class="text-gray-400 italic text-center mt-24">
          등록된 대본이 없습니다.
        </div>
      </div>
    </div>

    <!-- 버튼 영역 -->
    <div class="flex justify-center gap-4 mt-8">
      <button
        @click="startCamera"
        class="bg-primary text-white px-6 py-2 rounded-lg font-semibold hover:opacity-90 transition"
      >
        카메라 켜기
      </button>
      <button
        @click="finishRoom"
        class="bg-gray-300 text-dark px-6 py-2 rounded-lg hover:bg-gray-400 transition"
      >
        연습 종료
      </button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import axios from 'axios'

const route = useRoute()
const router = useRouter()

const scriptText = ref('')
const localStream = ref(null)
const mainStream = ref(null)
const mainParticipant = ref({ name: '상대방' })

const localVideo = ref(null)
const remoteVideo = ref(null)

onMounted(async () => {
  try {
    const res = await axios.get(`http://localhost:8080/api/rooms/${route.params.id}`)
    scriptText.value = res.data.script_content
  } catch {
    // 테스트용 임시 데이터
    scriptText.value = `[지준]
정말 괜찮은 거 맞아? 얼굴이 안 좋아 보여.

[서연]
괜찮아, 그냥 좀 피곤해서 그래. 어젯밤에 잠을 잘 못 잤거든.

[지준]
무슨 일 있었어? 나한테 말해봐. 내가 들어줄게.`
  }
})

const startCamera = async () => {
  try {
    const stream = await navigator.mediaDevices.getUserMedia({ video: true, audio: true })
    localStream.value = stream
    if (localVideo.value) localVideo.value.srcObject = stream
  } catch (e) {
    alert('카메라 권한을 허용해주세요.')
  }
}

const finishRoom = () => {
  alert('연습이 종료되었습니다.')
  router.push('/rooms')
}
</script>
