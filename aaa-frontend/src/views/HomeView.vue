<template>
  <div class="min-h-screen">
    <!-- Hero Section - Fullscreen -->
    <section class="hero-fullscreen text-center flex items-center justify-center px-6 animate-fade-in relative" style="overflow: hidden;" @click="toggleCurtain">
      <!-- 상단 오버레이: 로고 & 로그인 -->
      <div class="absolute top-0 left-0 right-0 z-50 flex justify-between items-center p-4">
        <router-link to="/">
          <img src="/aaa 로고2.png" alt="AAA Logo" class="h-16 w-auto" />
        </router-link>
        <router-link v-if="!isLoggedIn" to="/login" class="px-6 py-2 text-white font-semibold hover:text-amber-300 transition-colors" style="text-shadow: 0 2px 4px rgba(0,0,0,0.5);">
          로그인
        </router-link>
        <button v-else @click.stop="logout" class="px-6 py-2 text-white font-semibold hover:text-amber-300 transition-colors" style="text-shadow: 0 2px 4px rgba(0,0,0,0.5);">
          로그아웃
        </button>
      </div>
      
      <!-- Curtains -->
      <div class="curtain-left" :class="{ 'curtain-open': curtainOpen }"></div>
      <div class="curtain-right" :class="{ 'curtain-open': curtainOpen }"></div>
      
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
              <router-link to="/scripts" class="btn-primary flex items-center justify-center gap-2">
                <ScrollText :size="20" />
                대본 둘러보기
              </router-link>
              <router-link to="/rooms" class="btn-outline flex items-center justify-center gap-2">
                <Video :size="20" />
                연습실 입장
              </router-link>
            </div>
          </div>
        </transition>
      </div>
      
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ScrollText, Video } from 'lucide-vue-next'

const router = useRouter()
const typedText = ref('')
const typingComplete = ref(false)
const curtainOpen = ref(false)
const isLoggedIn = ref(false)
const fullText = 'AI 작가와 완성하는\n당신의 무대'
let currentIndex = 0

const toggleCurtain = () => {
  curtainOpen.value = !curtainOpen.value
  if (curtainOpen.value && !typedText.value) {
    startTyping()
  }
}

const startTyping = () => {
  const typeWriter = () => {
    if (currentIndex < fullText.length) {
      typedText.value += fullText.charAt(currentIndex)
      currentIndex++
      setTimeout(typeWriter, 80)
    } else {
      setTimeout(() => {
        typingComplete.value = true
      }, 300)
    }
  }
  setTimeout(typeWriter, 500)
}

const logout = () => {
  if (confirm('로그아웃 하시겠습니까?')) {
    localStorage.removeItem('user')
    isLoggedIn.value = false
    alert('로그아웃 되었습니다.')
    router.push('/')
  }
}

onMounted(() => {
  const user = localStorage.getItem('user')
  if (user) isLoggedIn.value = true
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
  transition: transform 1.5s cubic-bezier(0.65, 0, 0.35, 1), clip-path 1.5s cubic-bezier(0.65, 0, 0.35, 1);
  cursor: pointer;
}

.curtain-left {
  left: 0;
  transform: translateX(0) scaleX(1);
  clip-path: polygon(0 0, 100% 0, 100% 100%, 0 100%);
  box-shadow: 5px 0 20px rgba(0, 0, 0, 0.8), inset -20px 0 40px rgba(0, 0, 0, 0.3);
}

.curtain-left.curtain-open {
  transform: translateX(-100%) scaleX(0.3);
  clip-path: polygon(0 0, 100% 0, 95% 100%, 0 100%);
}

.curtain-right {
  right: 0;
  transform: translateX(0) scaleX(1);
  clip-path: polygon(0 0, 100% 0, 100% 100%, 0 100%);
  box-shadow: -5px 0 20px rgba(0, 0, 0, 0.8), inset 20px 0 40px rgba(0, 0, 0, 0.3);
}

.curtain-right.curtain-open {
  transform: translateX(100%) scaleX(0.3);
  clip-path: polygon(0 0, 100% 0, 100% 100%, 5% 100%);
}
</style>