RoomView.vue
<template>
  <div class="bg-cream flex flex-col px-4" style="height: calc(100vh - 80px);">
    <!-- 1. 제목 영역 (5%) -->
    <div class="py-2 flex justify-between items-center">
      <h1 class="text-lg font-bold flex items-center gap-2 text-dark">
        <Drama :size="20" />
        <span>연기 연습실</span>
      </h1>
      <div class="flex items-center gap-2">
        <span :class="connectionStatus === '연결됨' ? 'text-green-600' : 'text-gray-500'" class="text-sm">
          ● {{ connectionStatus }}
        </span>
        <span class="text-sm text-gray-600">
          참가자: {{ participants.length }}명
        </span>
      </div>
    </div>

    <!-- 2. 메인 레이아웃 (80%) -->
    <div class="flex-1 w-full max-w-7xl mx-auto flex flex-col md:flex-row gap-3">
      <!-- 🎥 왼쪽: 비디오 영역 -->
      <div
        class="flex-1 bg-[#1E1F24] rounded-2xl shadow-lg relative overflow-hidden flex items-center justify-center"
      >
        <!-- 상대방 영상 -->
        <video
          v-if="mainStream"
          ref="remoteVideo"
          autoplay
          playsinline
          class="w-full h-full object-cover"
        ></video>
        <div v-else class="text-gray-200 text-center">
          <div class="text-6xl mb-3">👤</div>
          <p class="text-lg">{{ mainParticipant.name || '상대방 대기 중' }}</p>
        </div>

        <!-- 🔹 내 카메라 미리보기 -->
        <div
          class="absolute bottom-6 right-6 w-48 h-36 bg-gray-900/90 border border-white/50 rounded-lg shadow-lg overflow-hidden flex items-center justify-center"
        >
          <video
            v-if="localStream"
            ref="localVideo"
            autoplay
            muted
            playsinline
            class="w-full h-full object-cover"
          ></video>
          <div v-else class="text-gray-200 text-sm">내 카메라</div>
        </div>
      </div>

      <!-- 📜 오른쪽: 대본 영역 -->
      <div
        class="w-full md:w-[30%] bg-white rounded-xl shadow-lg p-3 flex flex-col"
      >
        <h2 class="text-base font-semibold mb-2 flex items-center gap-2 text-dark">
          <ScrollText :size="20" />
          <span>대본</span>
        </h2>

        <div
          v-if="scriptText"
          class="flex-1 bg-gray-50 rounded-lg p-4 overflow-y-auto shadow-inner whitespace-pre-line leading-relaxed text-gray-800"
        >
          {{ scriptText }}
        </div>
        <div
          v-else
          class="flex-1 flex items-center justify-center text-gray-400 italic"
        >
          등록된 대본이 없습니다.
        </div>
      </div>
    </div>

    <!-- 3. 버튼 영역 (15%) -->
    <div class="py-3 flex justify-center gap-2 flex-wrap">
      <button
        @click="startPractice"
        class="btn-primary flex items-center gap-1 px-4 py-2 text-sm"
      >
        <Play :size="20" />
        연습 시작
      </button>

      <button
        @click="toggleCamera"
        :class="[
          'px-4 py-2 text-sm rounded-lg font-semibold transition-all duration-300 shadow-lg hover:shadow-xl flex items-center gap-1',
          cameraOn
            ? 'bg-gray-600 text-white hover:bg-gray-700'
            : 'btn-outline'
        ]"
      >
        <component :is="cameraOn ? VideoOff : Video" :size="20" />
        {{ cameraOn ? '카메라 끄기' : '카메라 켜기' }}
      </button>

      <button
        @click="finishPractice"
        class="border-2 border-amber-500 text-amber-500 px-4 py-2 text-sm rounded-lg font-semibold hover:bg-amber-500 hover:text-white transition-all duration-300 flex items-center gap-1"
      >
        <Flag :size="20" />
        연습 종료
      </button>
      <button
        @click="exitRoom"
        class="border-2 border-gray-400 text-gray-600 px-4 py-2 text-sm rounded-lg font-semibold hover:bg-gray-400 hover:text-white transition-all duration-300 flex items-center gap-1"
      >
        <DoorOpen :size="20" />
        방 나가기
      </button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Drama, ScrollText, Play, Video, VideoOff, Flag, DoorOpen } from 'lucide-vue-next'
import axios from 'axios'
import { Client } from '@stomp/stompjs'
import SockJS from 'sockjs-client'

const route = useRoute()
const router = useRouter()

// 상태 관리
const scriptText = ref('')
const localStream = ref(null)
const mainStream = ref(null)
const mainParticipant = ref({ name: '상대방' })
const participants = ref([])
const connectionStatus = ref('연결 대기 중')
const localVideo = ref(null)
const remoteVideo = ref(null)
const cameraOn = ref(false)

// WebRTC
let stompClient = null
let peerConnection = null
const configuration = {
  iceServers: [
    { urls: 'stun:stun.l.google.com:19302' },
    { urls: 'stun:stun1.l.google.com:19302' }
  ]
}

// WebSocket 연결 (임시 비활성화)
const connectWebSocket = () => {
  return // 임시 비활성화
  try {
    const socket = new SockJS(`${import.meta.env.VITE_API_BASE_URL}/ws`)
    stompClient = new Client({
      webSocketFactory: () => socket,
      reconnectDelay: 5000,
      onConnect: () => {
      console.log('WebSocket 연결 성공')
      connectionStatus.value = '연결됨'
      
      // 방 구독
      stompClient.subscribe(`/topic/room/${route.params.id}`, (message) => {
        const data = JSON.parse(message.body)
        console.log('메시지 수신:', data)
        
        if (data.type === 'join') {
          participants.value.push(data.user)
        } else if (data.type === 'leave') {
          participants.value = participants.value.filter(p => p.id !== data.user.id)
        }
      })
      
      // 참가 알림
      const user = JSON.parse(localStorage.getItem('user') || '{}')
      stompClient.publish({
        destination: `/app/room/${route.params.id}/join`,
        body: JSON.stringify({ user: { id: user.id, nickname: user.nickname } })
      })
    },
      onStompError: (frame) => {
        console.error('STOMP 에러:', frame)
        connectionStatus.value = '연결 실패'
      }
    })
    
    stompClient.activate()
  } catch (err) {
    console.error('WebSocket 연결 실패:', err)
    connectionStatus.value = '연결 실패'
  }
}

// 🎬 방 정보 및 대본 로드
onMounted(async () => {
  // WebSocket 임시 비활성화 (백엔드 서버 문제 해결 후 활성화)
  // connectWebSocket()
  connectionStatus.value = 'WebSocket 비활성화'
  console.log('=== 방 상세 조회 ===')
  console.log('API URL:', import.meta.env.VITE_API_BASE_URL)
  console.log('Room ID:', route.params.id)
  
  try {
    const res = await axios.get(`${import.meta.env.VITE_API_BASE_URL}/api/rooms/${route.params.id}`)
    console.log('Room response:', res.data)
    scriptText.value = res.data.script_content
  } catch (err) {
    console.error('Fetch room error:', err)
    scriptText.value = `[지준]
정말 괜찮은 거 맞아? 얼굴이 안 좋아 보여.

[서연]
괜찮아, 그냥 좀 피곤해서 그래. 어젯밤에 잠을 잘 못 잤거든.

[지준]
무슨 일 있었어? 나한테 말해봐. 내가 들어줄게.`
  }
})

// 🎥 카메라 토글
const toggleCamera = async () => {
  if (!cameraOn.value) {
    try {
      const stream = await navigator.mediaDevices.getUserMedia({ video: true, audio: true })
      localStream.value = stream
      setTimeout(() => {
        if (localVideo.value) localVideo.value.srcObject = stream
      }, 200)
      cameraOn.value = true
    } catch {
      alert('카메라 권한을 허용해주세요.')
    }
  } else {
    if (localStream.value) {
      localStream.value.getTracks().forEach((track) => track.stop())
      localStream.value = null
    }
    if (localVideo.value) localVideo.value.srcObject = null
    cameraOn.value = false
  }
}

// 🎬 연습 시작
const startPractice = async () => {
  console.log('=== 연습 시작 ===')
  try {
    await axios.put(`${import.meta.env.VITE_API_BASE_URL}/api/rooms/${route.params.id}`, {
      status: 'ONGOING',
    })
    console.log('연습 시작 성공')
    alert('연습이 시작되었습니다!')
  } catch (err) {
    console.error('Start practice error:', err)
    alert('연습 시작 실패')
  }
}

// 🏁 연습 종료
const finishPractice = async () => {
  console.log('=== 연습 종료 ===')
  try {
    await axios.put(`${import.meta.env.VITE_API_BASE_URL}/api/rooms/${route.params.id}`, {
      status: 'FINISHED',
    })
    console.log('연습 종료 성공')
    alert('연습이 종료되었습니다.')
  } catch (err) {
    console.error('Finish practice error:', err)
    alert('연습 종료 실패')
  }
}

// 🚪 방 나가기
const exitRoom = () => {
  if (confirm('정말 방을 나가시겠습니까?')) {
    if (localStream.value) {
      localStream.value.getTracks().forEach(track => track.stop())
    }
    if (peerConnection) peerConnection.close()
    if (stompClient) stompClient.deactivate()
    router.push('/rooms')
  }
}

onUnmounted(() => {
  if (localStream.value) {
    localStream.value.getTracks().forEach(track => track.stop())
  }
  if (peerConnection) peerConnection.close()
  if (stompClient) stompClient.deactivate()
})
</script>