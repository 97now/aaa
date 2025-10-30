<template>
  <div class="max-w-7xl mx-auto px-6 py-12">
    <h1 class="text-3xl font-bold mb-8 text-center">🎭 화상 연기 연습</h1>

    <!-- 제어버튼 -->
    <div class="flex justify-center gap-4 mb-6">
      <button @click="toggleCamera" class="bg-gray-200 px-4 py-2 rounded">카메라 켜기</button>
      <button class="bg-gray-200 px-4 py-2 rounded">마이크 켜기</button>
      <button class="bg-primary hover:bg-[#4F96B5] text-white px-4 py-2 rounded transition">연습 시작</button>
    </div>

    <!-- 영상 / 대본 영역 -->
    <div class="grid grid-cols-3 gap-6">
      <div class="col-span-2 bg-black rounded-lg h-[400px] relative flex items-center justify-center text-white">
        <video ref="localVideo" autoplay playsinline muted class="absolute w-full h-full object-cover rounded-lg"></video>
        <div v-if="!isCameraOn" class="text-center">
          <div class="text-6xl mb-4">👤</div>
          <p>{{ username }}</p>
        </div>
      </div>

      <div class="col-span-1 bg-white rounded-lg p-4 overflow-y-auto">
        <h2 class="font-bold mb-2">대본</h2>
        <p class="text-sm text-gray-700 whitespace-pre-line">{{ scriptText }}</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
const username = ref('지준')
const isCameraOn = ref(false)
const localVideo = ref(null)

const scriptText = ref(`[지준]
정말.. 정말 괜찮을 거 있어? 얼굴이 안 좋아 보여.

[서연]
괜찮아, 그냥 좀 피곤해서 그래. 어젯밤에 잠을 좀 설쳤거든.`)

const toggleCamera = async () => {
  if (!isCameraOn.value) {
    const stream = await navigator.mediaDevices.getUserMedia({ video: true, audio: true })
    localVideo.value.srcObject = stream
    isCameraOn.value = true
  } else {
    const tracks = localVideo.value.srcObject?.getTracks()
    tracks?.forEach(t => t.stop())
    localVideo.value.srcObject = null
    isCameraOn.value = false
  }
}
</script>
