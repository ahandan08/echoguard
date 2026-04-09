<template>
  <nav class="bg-white-100">
    <div class="mx-auto max-w-8xl px-6">
      <div class="flex h-16 items-center justify-between">

        <!-- Logo + Name -->
        <div class="flex items-center space-x-3">
          <img class="h-16" src="/src/assets/logo.png" alt="Logo von EchoGuard" />
          <span class="text-lg font-semibold text-gray-800">
            EchoGuard
          </span>
        </div>

        <!-- Navigation -->
        <div class="flex space-x-6">
          <a
            v-for="item in navigation"
            :key="item.name"
            :href="item.href"
            class="text-gray-700 hover:text-black text-sm font-medium"
          >
            {{ item.name }}
          </a>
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
  {name: 'Warnung', href: '/warning'}
]
</script>

<style scoped>
</style>