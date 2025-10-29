<template>
  <div class="max-w-7xl mx-auto px-6 py-12">
    <h1 class="text-3xl font-bold mb-8">대본 게시판</h1>
    
    <div class="flex space-x-4 mb-8">
      <button @click="sortBy = 'latest'" :class="sortBy === 'latest' ? 'btn-primary' : 'btn-outline'">
        최신순
      </button>
      <button @click="sortBy = 'popular'" :class="sortBy === 'popular' ? 'btn-primary' : 'btn-outline'">
        인기순
      </button>
    </div>

    <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
      <div v-for="script in scripts" :key="script.id" class="card cursor-pointer" @click="goToDetail(script.id)">
        <h3 class="font-bold text-lg mb-2">{{ script.title }}</h3>
        <p class="text-gray-600 text-sm mb-4">{{ script.summary }}</p>
        <div class="flex justify-between items-center">
          <span class="text-sm text-gray-500">❤️ {{ script.likes }}</span>
          <button class="btn-primary text-sm">자세히 보기</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const sortBy = ref('latest')

const scripts = ref([
  { id: 1, title: '제목 1', summary: '이곳에 스크립트 요약이 들어갑니다.', likes: 1234 },
  { id: 2, title: '제목 2', summary: '미스터리한 사건의 전말을 다루는 스릴러 스크립트입니다.', likes: 987 },
  { id: 3, title: '제목 3', summary: '따뜻한 감동을 선사하는 가족 드라마의 한 장면입니다.', likes: 852 },
])

const goToDetail = (id) => {
  router.push(`/scripts/${id}`)
}
</script>