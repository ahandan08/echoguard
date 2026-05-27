<script setup lang="ts">
import { RouterView } from 'vue-router'
import Header from './components/Header.vue'
import Footer from './components/Footer.vue'
</script>

<template>
  <div class="app-shell">
    <Header />
    <main class="main-shell">
      <RouterView />
    </main>
    <Footer />
  </div>
</template>
