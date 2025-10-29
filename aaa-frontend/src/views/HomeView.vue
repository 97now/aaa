<template>
  <div class="min-h-screen">
    <!-- Hero Section -->
    <section class="text-center py-20 px-6">
      <h1 class="text-5xl font-bold mb-4">AI가 대본을 써주고, 당신은 연기합니다.</h1>
      <p class="text-xl text-gray-600 mb-8">배우 지망생을 위한 AI 기반 연기 연습 플랫폼.</p>
      
      <div class="flex justify-center space-x-4">
        <router-link to="/scripts/create" class="btn-primary">대본 생성하기</router-link>
        <router-link to="/rooms" class="btn-outline">연습 시작</router-link>
      </div>
    </section>

    <!-- Features -->
    <section class="max-w-7xl mx-auto px-6 py-12 grid grid-cols-1 md:grid-cols-3 gap-8">
      <div class="card text-center">
        <div class="text-4xl mb-4">✍️</div>
        <h3 class="text-xl font-bold mb-2">AI 대본 생성</h3>
        <p class="text-gray-600">AI 기술을 활용하여 다양한 장르와 상황의 대본을 즉시 생성해보세요.</p>
      </div>

      <div class="card text-center">
        <div class="text-4xl mb-4">📋</div>
        <h3 class="text-xl font-bold mb-2">대본 리스트</h3>
        <p class="text-gray-600">생성된 대본을 친구나 동료와 공유하고 함께 연습할 수 있습니다.</p>
      </div>

      <div class="card text-center">
        <div class="text-4xl mb-4">🎥</div>
        <h3 class="text-xl font-bold mb-2">1:1 화상 연기</h3>
        <p class="text-gray-600">실시간 화상 통화를 통해 건넌 코치와 1:1로 연기 피드백을 받아보세요.</p>
      </div>
    </section>

    <!-- Popular Scripts -->
    <section class="max-w-7xl mx-auto px-6 py-12">
      <h2 class="text-3xl font-bold mb-8">인기 영화 포스터</h2>
      <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
        <div class="card">
          <div class="bg-gray-300 h-64 rounded-lg mb-4 flex items-center justify-center">
            <span class="text-4xl">🎬</span>
          </div>
          <h3 class="font-bold text-lg">기생충</h3>
          <p class="text-gray-600 text-sm">2019</p>
        </div>

        <div class="card">
          <div class="bg-gray-300 h-64 rounded-lg mb-4 flex items-center justify-center">
            <span class="text-4xl">🎭</span>
          </div>
          <h3 class="font-bold text-lg">부산행</h3>
          <p class="text-gray-600 text-sm">2016</p>
        </div>

        <div class="card">
          <div class="bg-gray-300 h-64 rounded-lg mb-4 flex items-center justify-center">
            <span class="text-4xl">🎪</span>
          </div>
          <h3 class="font-bold text-lg">올드보이</h3>
          <p class="text-gray-600 text-sm">2003</p>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
</script>