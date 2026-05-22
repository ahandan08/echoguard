<template>
  <nav class="sticky top-0 z-50 bg-white/80 backdrop-blur-md border-b border-slate-100/80 shadow-sm transition-all duration-200">
    <div class="mx-auto max-w-7xl px-6">
      <div class="flex h-16 items-center justify-between">

        <!-- Logo + Name -->
        <router-link to="/" class="flex items-center space-x-3 group">
          <img class="h-10 w-auto transition-transform duration-300 group-hover:scale-105" src="/src/assets/logo.png" alt="Logo von EchoGuard" />
          <span class="text-xl font-bold bg-gradient-to-r from-emerald-600 to-green-500 bg-clip-text text-transparent">
            EchoGuard
          </span>
        </router-link>

        <!-- Navigation -->
        <div class="flex space-x-6 items-center">
          <router-link
            v-for="item in navigation"
            :key="item.name"
            :to="item.href"
            class="text-slate-600 hover:text-emerald-600 text-sm font-semibold transition-all duration-200 px-1 py-1 relative after:absolute after:bottom-0 after:left-0 after:h-[2px] after:w-0 after:bg-emerald-500 after:transition-all after:duration-200 hover:after:w-full"
            active-class="text-emerald-650 after:!w-full font-bold"
          >
            {{ item.name }}
          </router-link>
        </div>

      </div>
    </div>
  </nav>
</template>

<script setup lang="ts">
const navigation = [
  { name: 'Dashboard', href: '/' },
  { name: 'Statistiken', href: '/statistics' },
  { name: 'Warnungen', href: '/alerts' },
  { name: 'Hilfe', href: '/help' },
]
</script>

<style scoped>
</style>