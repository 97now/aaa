<template>
  <div class="max-w-4xl mx-auto px-6 py-12">
    <h1 class="text-4xl font-bold text-center mb-4">AI Script Generator</h1>
    <p class="text-center text-gray-600 mb-12">상황 버튼을 눌러 새로운 이야기를 만들어보세요</p>

    <div class="card">
      <div class="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
        <div>
          <label class="block font-bold mb-2">상황</label>
          <textarea 
            v-model="situation" 
            placeholder="비 오는 밤, 탐정이 사무실에 홀로 앉아 있다"
            class="w-full px-4 py-3 rounded-lg border border-gray-300 h-24"
          ></textarea>
        </div>

        <div>
          <label class="block font-bold mb-2">감정</label>
          <textarea 
            v-model="emotion" 
            placeholder="회상, 후회, 고독"
            class="w-full px-4 py-3 rounded-lg border border-gray-300 h-24"
          ></textarea>
        </div>

        <div>
          <label class="block font-bold mb-2">장르</label>
          <textarea 
            v-model="genre" 
            placeholder="누아르, 스릴러"
            class="w-full px-4 py-3 rounded-lg border border-gray-300 h-24"
          ></textarea>
        </div>
      </div>

      <button @click="generateScript" class="w-full btn-primary text-lg">
        대본 생성하기
      </button>
    </div>

    <div v-if="generatedScript" class="card mt-8">
      <h2 class="text-2xl font-bold mb-4">생성된 대본</h2>
      <h3 class="text-xl font-bold mb-2">{{ generatedScript.title }}</h3>
      <p class="text-gray-600 mb-4">{{ generatedScript.summary }}</p>
      <p class="whitespace-pre-line">{{ generatedScript.content }}</p>
      
      <button class="btn-primary mt-6">DB에 저장</button>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'

const situation = ref('')
const emotion = ref('')
const genre = ref('')
const generatedScript = ref(null)

const generateScript = () => {
  // TODO: OpenAI API 연동
  generatedScript.value = {
    title: '그림자 속의 빗방울',
    summary: '고독한 탐정의 과거와 현재를 오가는 잔인한 숙명에 깔린다.',
    content: `사무실 창가로 비가 추적추적 내리고 있었다. 탐정은 낡은 타자기를 응시하며 기억을 더듬었다.

"필링은 늦은 게 아니야. 그냥... 피곤했던 거지..."

그의 독백이 빗소리와 섞여 텅 빈 방에 울려 퍼졌다. 10년 전, 그는 한 여자의 미소에 의지했다. 후회와 각성이 모도차처럼 밀려왔다.`
  }
}
</script>