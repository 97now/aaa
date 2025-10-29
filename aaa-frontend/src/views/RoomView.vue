<template>
  <div class="max-w-7xl mx-auto px-6 py-12">
    <h1 class="text-3xl font-bold mb-8 text-center">화상 연기 연습 (다중 참여)</h1>

    <div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
      <!-- 메인 화면 -->
      <div class="lg:col-span-2 card">
        <div class="bg-gray-900 rounded-lg h-96 flex items-center justify-center text-white">
          <div class="text-center">
            <div class="text-6xl mb-4">👤</div>
            <p class="text-lg">지준</p>
            <button class="mt-4 bg-red-500 px-4 py-2 rounded">내 카메라</button>
          </div>
        </div>
        
        <div class="grid grid-cols-2 gap-4 mt-4">
          <div class="bg-gray-800 rounded-lg h-32 flex items-center justify-center text-white">
            <p>서연</p>
          </div>
          <div class="bg-gray-800 rounded-lg h-32 flex items-center justify-center text-white">
            <p>참가자 3</p>
          </div>
        </div>
      </div>

      <!-- 대기 중인 방 목록 -->
      <div class="card">
        <h2 class="text-xl font-bold mb-4">연기 연습 대기실</h2>
        <p class="text-sm text-gray-600 mb-4">대기중인 방 목록</p>
        
        <div class="space-y-3">
          <div class="border rounded-lg p-4">
            <h3 class="font-bold">초보 배우 모여라</h3>
            <p class="text-sm text-gray-600">3/6명</p>
            <button class="btn-primary w-full mt-2 text-sm">입장</button>
          </div>

          <div class="border rounded-lg p-4">
            <h3 class="font-bold">오디션 준비방</h3>
            <p class="text-sm text-gray-600">2/4명</p>
            <button class="btn-primary w-full mt-2 text-sm">입장</button>
          </div>

          <div class="border rounded-lg p-4">
            <h3 class="font-bold">발성 연습해요</h3>
            <p class="text-sm text-gray-600">1/2명</p>
            <button class="btn-primary w-full mt-2 text-sm">입장</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
</script>