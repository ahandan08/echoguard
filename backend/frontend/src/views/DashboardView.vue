<script setup lang="ts">
import { onMounted, onUnmounted } from "vue";
import NoiseGauge from "@/components/NoiseGauge.vue";
import NoiseGaugeTable from "@/components/NoiseGaugeTable.vue";
import { useNoiseWebSocket } from "@/services/api"; 


const { noiseData, isConnected, connect, disconnect } = useNoiseWebSocket();

onMounted(() => {
  connect();
});

onUnmounted(() => {
  disconnect();
});
</script>

<template>
  <div class="min-h-screen bg-gradient-to-b from-white to-[#f8fafc] p-10 flex flex-col items-center">
    
    <header class="mb-2 text-center">
      <h1 class="font-bold text-slate-400 uppercase tracking-widest text-3xl">
        LIVE MONITOR
      </h1>
      <p v-if="!isConnected" class="text-orange-400 text-sm mt-2 animate-pulse">
        Verbinde mit Server...
      </p>
    </header>

    <div class="w-full bg-white max-w-2xl flex justify-center rounded-xl border border-slate-200 shadow-lg p-6 mb-2">
      <NoiseGauge :value="noiseData?.value ?? 0" :isConnected="isConnected" />
    </div>

    <div class="w-full  max-w-4xl mt-6 ">
      <NoiseGaugeTable :noiseData="noiseData" :isConnected="isConnected" />
    </div>

  </div>
</template>