<template>
  <div class="min-h-screen">
    <!-- Hero Section - Fullscreen -->
    <section class="hero-fullscreen text-center flex items-center justify-center px-6 animate-fade-in relative" style="overflow: hidden;">
      <!-- Curtains -->
      <div class="curtain-left"></div>
      <div class="curtain-right"></div>
      
      <video autoplay muted loop playsinline class="absolute inset-0 w-full h-full object-cover" style="filter: blur(4px); transform: scale(1.1);">
        <source src="/___202511041435.mp4" type="video/mp4">
      </video>
      <div class="absolute inset-0 bg-gradient-to-b from-black/30 to-red-900/20"></div>
      <div class="max-w-4xl mx-auto z-10 relative">
        <h1 class="font-bold mb-12 flex flex-col items-center justify-center gap-4" style="filter: drop-shadow(0 2px 8px rgba(0,0,0,0.4)) drop-shadow(0 1px 3px rgba(0,0,0,0.3));">
          <span v-for="(line, index) in typedText.split('\n')" :key="index" :class="index === 0 ? 'text-4xl md:text-5xl text-white' : 'text-7xl md:text-9xl bg-gradient-to-r from-red-600 via-amber-500 to-amber-300 bg-clip-text text-transparent'" style="line-height: 1.2; display: block;">{{ line }}</span>
        </h1>
        
        <transition name="fade-up">
          <div v-if="typingComplete">
            <div class="flex flex-col sm:flex-row justify-center gap-4 mt-8">
              <router-link to="/scripts" class="btn-primary">
                📋 대본 둘러보기
              </router-link>
              <router-link to="/rooms" class="btn-outline">
                ✨ 연습 시작
              </router-link>
            </div>
          </div>
        </transition>
      </div>
      
    </section>

    <!-- Features -->
    <section class="max-w-7xl mx-auto px-6 py-20 bg-amber-50" style="scroll-snap-align: start; min-height: 100vh;">
      <h2 class="text-4xl font-bold text-center mb-16 animate-slide-up text-red-900">주요 기능</h2>
      <div class="grid grid-cols-1 md:grid-cols-3 gap-8">
        <div class="card text-center group border-2 border-amber-200">
          <div class="text-6xl mb-6 transform group-hover:scale-110 transition-transform duration-300">✍️</div>
          <h3 class="text-2xl font-bold mb-3 text-red-700">AI 대본 생성</h3>
          <p class="text-gray-600 leading-relaxed">
            AI 기술을 활용하여 다양한 장르와 상황의 대본을 즉시 생성해보세요
          </p>
        </div>

        <div class="card text-center group border-2 border-amber-200">
          <div class="text-6xl mb-6 transform group-hover:scale-110 transition-transform duration-300">📋</div>
          <h3 class="text-2xl font-bold mb-3 text-red-700">대본 라이브러리</h3>
          <p class="text-gray-600 leading-relaxed">
            생성된 대본을 저장하고 친구들과 공유하며 함께 연습할 수 있습니다
          </p>
        </div>

        <div class="card text-center group border-2 border-amber-200">
          <div class="text-6xl mb-6 transform group-hover:scale-110 transition-transform duration-300">🎥</div>
          <h3 class="text-2xl font-bold mb-3 text-red-700">실시간 연기 연습</h3>
          <p class="text-gray-600 leading-relaxed">
            화상 통화로 파트너와 1:1 연기 연습 및 피드백을 받아보세요
          </p>
        </div>
      </div>
    </section>

    <!-- Popular Scripts -->
    <section class="bg-stone-100 py-20" style="scroll-snap-align: start; min-height: 100vh;">
      <div class="max-w-7xl mx-auto px-6">
        <div class="flex justify-between items-center mb-12">
          <h2 class="text-4xl font-bold text-red-900">인기 대본</h2>
          <button class="text-red-700 hover:text-red-800 font-semibold flex items-center gap-2">
            전체보기 →
          </button>
        </div>
        
        <div class="grid grid-cols-1 md:grid-cols-3 gap-8">
          <div class="card group cursor-pointer">
            <div class="bg-gradient-to-br from-purple-400 to-purple-600 h-72 rounded-xl mb-4 flex items-center justify-center overflow-hidden relative">
              <span class="text-7xl">🎬</span>
              <div class="absolute inset-0 bg-black bg-opacity-0 group-hover:bg-opacity-20 transition-all duration-300"></div>
            </div>
            <div class="flex gap-2 mb-3">
              <span class="px-3 py-1 bg-purple-100 text-purple-700 rounded-full text-sm font-semibold">스릴러</span>
              <span class="px-3 py-1 bg-amber-100 text-amber-700 rounded-full text-sm font-semibold">긴장</span>
            </div>
            <h3 class="font-bold text-xl mb-2 group-hover:text-red-700 transition-colors">기생충</h3>
            <p class="text-gray-600 text-sm mb-3">계급 간의 갈등과 긴장감이 폭발하는 순간...</p>
            <div class="flex items-center justify-between text-sm text-gray-500">
              <span>❤️ 1,234</span>
              <span>2019</span>
            </div>
          </div>

          <div class="card group cursor-pointer">
            <div class="bg-gradient-to-br from-red-400 to-red-600 h-72 rounded-xl mb-4 flex items-center justify-center overflow-hidden relative">
              <span class="text-7xl">🎭</span>
              <div class="absolute inset-0 bg-black bg-opacity-0 group-hover:bg-opacity-20 transition-all duration-300"></div>
            </div>
            <div class="flex gap-2 mb-3">
              <span class="px-3 py-1 bg-red-100 text-red-700 rounded-full text-sm font-semibold">액션</span>
              <span class="px-3 py-1 bg-amber-100 text-amber-700 rounded-full text-sm font-semibold">공포</span>
            </div>
            <h3 class="font-bold text-xl mb-2 group-hover:text-red-700 transition-colors">부산행</h3>
            <p class="text-gray-600 text-sm mb-3">생존을 위한 절박한 선택의 순간들...</p>
            <div class="flex items-center justify-between text-sm text-gray-500">
              <span>❤️ 987</span>
              <span>2016</span>
            </div>
          </div>

          <div class="card group cursor-pointer">
            <div class="bg-gradient-to-br from-gray-700 to-gray-900 h-72 rounded-xl mb-4 flex items-center justify-center overflow-hidden relative">
              <span class="text-7xl">🎪</span>
              <div class="absolute inset-0 bg-black bg-opacity-0 group-hover:bg-opacity-20 transition-all duration-300"></div>
            </div>
            <div class="flex gap-2 mb-3">
              <span class="px-3 py-1 bg-gray-100 text-gray-700 rounded-full text-sm font-semibold">복수극</span>
              <span class="px-3 py-1 bg-amber-100 text-amber-700 rounded-full text-sm font-semibold">분노</span>
            </div>
            <h3 class="font-bold text-xl mb-2 group-hover:text-red-700 transition-colors">올드보이</h3>
            <p class="text-gray-600 text-sm mb-3">15년의 감금 끝에 마주한 진실...</p>
            <div class="flex items-center justify-between text-sm text-gray-500">
              <span>❤️ 2,103</span>
              <span>2003</span>
            </div>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'

const typedText = ref('')
const typingComplete = ref(false)
const fullText = 'AI 작가와 완성하는\n당신의 무대'
let currentIndex = 0

onMounted(() => {
  const typeWriter = () => {
    if (currentIndex < fullText.length) {
      typedText.value += fullText.charAt(currentIndex)
      currentIndex++
      setTimeout(typeWriter, 80)
    } else {
      // 타이핑 완료 후 나머지 요소 등장
      setTimeout(() => {
        typingComplete.value = true
      }, 300)
    }
  }
  
  setTimeout(typeWriter, 500)
})
</script>

<style scoped>
.fade-up-enter-active {
  transition: all 0.6s ease-out;
}

.fade-up-enter-from {
  opacity: 0;
  transform: translateY(20px);
}

.fade-up-enter-to {
  opacity: 1;
  transform: translateY(0);
}

.curtain-left,
.curtain-right {
  position: absolute;
  top: 0;
  width: 50%;
  height: 100%;
  background: repeating-linear-gradient(
    90deg,
    #8B0000 0px,
    #A52A2A 10px,
    #8B0000 20px,
    #6B0000 30px,
    #8B0000 40px
  );
  z-index: 1000;
  box-shadow: inset 0 0 50px rgba(0, 0, 0, 0.5);
}

.curtain-left {
  left: 0;
  animation: curtainOpenLeft 2.5s cubic-bezier(0.65, 0, 0.35, 1) forwards;
  box-shadow: 5px 0 20px rgba(0, 0, 0, 0.8), inset -20px 0 40px rgba(0, 0, 0, 0.3);
}

.curtain-right {
  right: 0;
  animation: curtainOpenRight 2.5s cubic-bezier(0.65, 0, 0.35, 1) forwards;
  box-shadow: -5px 0 20px rgba(0, 0, 0, 0.8), inset 20px 0 40px rgba(0, 0, 0, 0.3);
}

@keyframes curtainOpenLeft {
  0% {
    transform: translateX(0) scaleX(1);
    clip-path: polygon(0 0, 100% 0, 100% 100%, 0 100%);
  }
  100% {
    transform: translateX(-100%) scaleX(0.3);
    clip-path: polygon(0 0, 100% 0, 95% 100%, 0 100%);
  }
}

@keyframes curtainOpenRight {
  0% {
    transform: translateX(0) scaleX(1);
    clip-path: polygon(0 0, 100% 0, 100% 100%, 0 100%);
  }
  100% {
    transform: translateX(100%) scaleX(0.3);
    clip-path: polygon(0 0, 100% 0, 100% 100%, 5% 100%);
  }
}
</style>