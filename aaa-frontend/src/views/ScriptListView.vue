<template>
  <div class="min-h-screen bg-amber-50 px-6 py-10">
    <!-- 헤더 -->
    <div class="max-w-6xl mx-auto flex items-center justify-between mb-6">
      <h1 class="text-3xl font-bold text-red-900">대본 게시판</h1>
      <button @click="openCreateModal" class="btn-primary">
        대본 생성하기
      </button>
    </div>

    <!-- 필터 버튼 -->
    <div class="max-w-6xl mx-auto mb-6 flex gap-3">
      <button @click="activeTab = 'latest'" :class="activeTab === 'latest' ? 'btn-primary' : 'btn-outline'">
        최신순
      </button>
      <button @click="activeTab = 'popular'" :class="activeTab === 'popular' ? 'btn-primary' : 'btn-outline'">
        인기순
      </button>
    </div>

    <!-- 카드 리스트 -->
    <div class="max-w-6xl mx-auto grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
      <div v-for="script in scripts" :key="script.id" class="card">
        <h2 class="text-lg font-semibold text-gray-800 mb-2">{{ script.title }}</h2>
        <div class="flex items-center justify-between">
          <div class="flex items-center gap-1 text-red-600 text-sm">
            <Heart :size="16" :fill="'currentColor'" />
            <span>{{ script.likes }}</span>
          </div>
          <button @click="openDetailModal(script)" class="btn-primary text-sm">
            자세히 보기
          </button>
        </div>
      </div>
    </div>

    <!-- 생성 모달 -->
    <transition name="fade">
      <div v-if="showCreateModal" class="fixed inset-0 z-50 flex items-center justify-center bg-black/40">
        <div class="bg-white w-full max-w-4xl rounded-xl shadow-lg p-8 relative max-h-[90vh] overflow-y-auto">
          <button @click="closeCreateModal" class="absolute top-4 right-4 text-gray-400 hover:text-gray-600 text-2xl leading-none">&times;</button>
          
          <div class="mb-6 text-center">
            <h2 class="text-2xl font-bold text-red-900">AI 대본 생성기</h2>
            <p class="text-gray-500 mt-1">상황과 감정을 입력하고 장르를 선택해 대본을 생성해보세요</p>
          </div>

          <form @submit.prevent="handleCreate" class="space-y-6">
            <div class="grid grid-cols-1 md:grid-cols-3 gap-4">
              <div class="flex flex-col">
                <label class="text-sm font-semibold mb-2 text-gray-700">상황</label>
                <textarea ref="situationRef" v-model="form.situation" @input="autoGrow('situationRef')" class="w-full min-h-[120px] px-3 py-2 border border-gray-200 rounded-md bg-white text-gray-800 focus:outline-none focus:ring-2 focus:ring-red-300 resize-none placeholder:text-gray-400" placeholder="비 오는 밤, 탐정이 사무실에 홀로 앉아 있다"></textarea>
              </div>
              
              <div class="flex flex-col">
                <label class="text-sm font-semibold mb-2 text-gray-700">감정</label>
                <textarea ref="emotionRef" v-model="form.emotion" @input="autoGrow('emotionRef')" class="w-full min-h-[120px] px-3 py-2 border border-gray-200 rounded-md bg-white text-gray-800 focus:outline-none focus:ring-2 focus:ring-red-300 resize-none placeholder:text-gray-400" placeholder="회상, 후회, 고독"></textarea>
              </div>
              
              <div class="flex flex-col">
                <label class="text-sm font-semibold mb-2 text-gray-700">장르</label>
                <div class="border border-gray-200 rounded-md px-3 py-2 h-[120px] overflow-y-auto">
                  <label v-for="g in genreOptions" :key="g.id" class="flex items-center gap-2 text-gray-700 text-sm mb-2 last:mb-0">
                    <input type="checkbox" :value="g.id" v-model="form.genres" class="rounded border-gray-300 text-red-700 focus:ring-red-200" />
                    <span>{{ g.name }}</span>
                  </label>
                </div>
                <p class="text-xs text-gray-400 mt-1">여러 개 선택할 수 있어요</p>
              </div>
            </div>
            
            <button type="submit" :disabled="isGenerating" class="w-full btn-primary py-3 disabled:opacity-50 disabled:cursor-not-allowed">
              {{ isGenerating ? 'AI가 대본을 생성하는 중...' : '대본 생성하기' }}
            </button>
          </form>
        </div>
      </div>
    </transition>

    <!-- 상세 모달 -->
    <transition name="fade">
      <div v-if="showDetailModal && selectedScript" class="fixed inset-0 z-50 flex items-center justify-center bg-black/40">
        <div class="bg-white w-full max-w-3xl rounded-xl shadow-lg p-8 relative max-h-[90vh] overflow-y-auto">
          <button @click="closeDetailModal" class="absolute top-4 right-4 text-gray-400 hover:text-gray-600 text-2xl leading-none">&times;</button>
          
          <h2 class="text-2xl font-bold text-red-900 mb-2">{{ selectedScript.title }}</h2>
          <div class="flex items-center justify-between mb-4">
            <span v-if="selectedScript.genres?.length" class="text-sm text-gray-400">• {{ selectedScript.genres.join(', ') }}</span>
            <button @click="toggleLike" class="flex items-center gap-1 text-red-600 hover:scale-110 transition-transform">
              <Heart :size="20" :fill="isLiked ? 'currentColor' : 'none'" :stroke="'currentColor'" />
              <span class="text-sm font-semibold">{{ selectedScript.likes }}</span>
            </button>
          </div>
          
          <p class="text-gray-700 leading-relaxed mb-6 whitespace-pre-line">{{ selectedScript.content }}</p>
          
          <div class="bg-amber-50 rounded-lg p-4 text-sm text-gray-600 space-y-2">
            <div v-if="selectedScript.situation">
              <span class="font-semibold text-red-900">상황:</span> {{ selectedScript.situation }}
            </div>
            <div v-if="selectedScript.emotion">
              <span class="font-semibold text-red-900">감정:</span> {{ selectedScript.emotion }}
            </div>
          </div>
          
          <div class="mt-6 flex justify-end">
            <button @click="closeDetailModal" class="btn-primary">닫기</button>
          </div>
        </div>
      </div>
    </transition>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Heart } from 'lucide-vue-next'
import axios from 'axios'

const activeTab = ref('latest')
const showCreateModal = ref(false)
const showDetailModal = ref(false)
const selectedScript = ref(null)

const scripts = ref([])
/*
  {
    id: 1,
    title: '제목 1',
    summary: '이곳에 스크립트 요약이 들어갑니다.',
    likes: 1234,
    content: '비 오는 밤, 탐정이 홀로 사무실에 남아 사건 파일을 넘기고 있다.\n오랫동안 추적하던 범인의 얼굴이 어렴풋이 떠오르지만, 결정적 단서를 찾지 못한 채 시간만 흐른다.\n그때 문이 열리고...',
    situation: '비 오는 밤, 탐정이 사무실에 홀로 앉아 있다',
    emotion: '회상, 후회, 고독',
    genres: ['누아르', '스릴러']
  },
  {
    id: 2,
    title: '제목 2',
    summary: '미스터리한 사건의 전말을 다루는 스릴러 스크립트입니다.',
    likes: 987,
    content: '기자가 오래된 살인사건을 다시 파헤치기 시작한다.\n그녀가 마주한 것은 진실을 감추려는 거대한 조직의 흔적이었다...',
    situation: '오래된 미제 사건을 조사하는 기자',
    emotion: '집착, 긴장',
    genres: ['스릴러']
  },
  {
    id: 3,
    title: '제목 3',
    summary: '따뜻한 감동을 선사하는 가족 드라마의 한 장면입니다.',
    likes: 852,
    content: '아버지는 무뚝뚝했지만 누구보다 가족을 생각했다.\n오랜 오해 끝에 가족이 한자리에 모이게 되는데...',
    situation: '오랜만에 모인 가족 식탁',
    emotion: '그리움, 화해',
    genres: ['드라마', '가족']
  }
]*/

const form = ref({
  situation: '',
  emotion: '',
  genres: []
})

const genreOptions = ref([])

// 장르 목록 불러오기
onMounted(async () => {
  try {
    const res = await axios.get(`${import.meta.env.VITE_API_BASE_URL}/api/genres`)
    genreOptions.value = res.data.map(g => ({ id: g.id, name: g.nameKo, nameEn: g.nameEn }))
  } catch (err) {
    console.error('장르 조회 실패:', err)
  }

  try {
    const res = await axios.get(`${import.meta.env.VITE_API_BASE_URL}/api/scripts`)
    scripts.value = res.data.map(s => ({
      id: s.id,
      title: s.title,
      summary: s.summary || '요약 없음',
      likes: s.likeCount || 0,
      content: s.content,
      genres: s.genre ? [s.genre.nameKo] : []
    })).reverse()
  } catch (err) {
    console.error('대본 목록 조회 실패:', err)
  }
})

const situationRef = ref(null)
const emotionRef = ref(null)

const openCreateModal = () => {
  showCreateModal.value = true
  requestAnimationFrame(() => {
    autoGrow('situationRef')
    autoGrow('emotionRef')
  })
}

const closeCreateModal = () => {
  showCreateModal.value = false
}

const openDetailModal = (script) => {
  selectedScript.value = script
  showDetailModal.value = true
}

const closeDetailModal = () => {
  showDetailModal.value = false
  selectedScript.value = null
  isLiked.value = false
}

const isLiked = ref(false)

const toggleLike = () => {
  if (!selectedScript.value) return
  
  if (isLiked.value) {
    selectedScript.value.likes--
    isLiked.value = false
  } else {
    selectedScript.value.likes++
    isLiked.value = true
  }
  
  const scriptInList = scripts.value.find(s => s.id === selectedScript.value.id)
  if (scriptInList) {
    scriptInList.likes = selectedScript.value.likes
  }
}

const autoGrow = (refName) => {
  const el = refName === 'situationRef' ? situationRef.value : emotionRef.value
  if (!el) return
  el.style.height = 'auto'
  el.style.height = el.scrollHeight + 'px'
}

const isGenerating = ref(false)

const handleCreate = async () => {
  if (!form.value.situation || !form.value.emotion || form.value.genres.length === 0) {
    alert('상황, 감정, 장르를 모두 입력해주세요.')
    return
  }

  isGenerating.value = true
  try {
    const res = await axios.post(`${import.meta.env.VITE_API_BASE_URL}/api/ai/generate`, {
      userId: 1,
      genre: genreOptions.value.find(g => g.id === form.value.genres[0])?.nameEn || 'drama',
      situation: form.value.situation,
      emotion: form.value.emotion,
      length: 800
    })

    const newScript = {
      id: res.data.id,
      title: res.data.title,
      summary: form.value.emotion,
      likes: 0,
      content: res.data.content,
      situation: form.value.situation,
      emotion: form.value.emotion,
      genres: form.value.genres.map(gId => genreOptions.value.find(g => g.id === gId)?.name).filter(Boolean)
    }

    scripts.value.unshift(newScript)
    closeCreateModal()
    form.value = { situation: '', emotion: '', genres: [] }
  } catch (err) {
    console.error('대본 생성 실패:', err)
    alert('대본 생성에 실패했습니다. 다시 시도해주세요.')
  } finally {
    isGenerating.value = false
  }
}
</script>

<style scoped>
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.18s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>