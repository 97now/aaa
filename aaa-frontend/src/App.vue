<template>
  <div id="app">
    <Navbar v-if="!isHomePage" />
    <router-view />
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import Navbar from './components/Navbar.vue'

const route = useRoute()
const isHomePage = computed(() => route.path === '/')
</script>

<style>
#app {
  min-height: 100vh;
}
</style>