<template>
  <nav class="bg-gray-100 border-b border-gray-300">
    <div class="mx-auto max-w-8xl px-6">
      <div class="flex h-16 items-center justify-between">

        <!-- Logo + Name -->
        <div class="flex items-center space-x-3">
          <img class="h-10" src="/src/assets/logo.png" alt="Logo" />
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
            class="text-gray-700 hover:text-black text-sm font-medium underline"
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
  { name: 'Dashboard', href: '#' },
  { name: 'Statistiken', href: '#' },
  { name: 'Mitteilungen', href: '#' },
  { name: 'Hilfe', href: '#' },
]
</script>

<style scoped>
</style>