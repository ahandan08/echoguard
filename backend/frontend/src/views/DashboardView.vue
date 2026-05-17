<script setup lang="ts">
import { onMounted, onUnmounted, ref, watch } from "vue";
import NoiseGauge from "@/components/NoiseGauge.vue";
import NoiseGaugeTable from "@/components/NoiseGaugeTable.vue";
import { useNoiseWebSocket, fetchLatestAnalysisSingle, type NoiseData } from "@/services/api"; 

const { noiseValue, noiseData, isConnected, connect, disconnect } = useNoiseWebSocket();

// Live-Werte
const analysisHistory = ref<NoiseData[]>([]);


watch(noiseData, (newData) => {
  if (newData) {
    console.log("LIVE-DATEN EMPFANGEN:", newData);
   
    analysisHistory.value = [{ ...newData }, ...analysisHistory.value].slice(0, 10);
  }
}, { deep: true });

onMounted(async () => {
  connect();

  try {
    const initialData = await fetchLatestAnalysisSingle();
    if (initialData) {
      analysisHistory.value = [initialData];
    }
  } catch (error) {
    console.error("Fehler beim Laden der initialen Tabellendaten:", error);
  }
});

onUnmounted(() => disconnect());
</script>

<template>
  <div class="min-h-screen bg-gradient-to-b from-white to-[#f8fafc] p-4 md:p-10 flex flex-col items-center">
    
    <header class="mb-8 text-center">
      <h1 class="font-bold text-slate-400 uppercase tracking-widest text-3xl">
        LIVE MONITOR
      </h1>
      <div class="flex items-center justify-center gap-2 mt-4">
        <span :class="['w-3 h-3 rounded-full', isConnected ? 'bg-green-500 animate-pulse' : 'bg-red-500']"></span>
        <p :class="['text-sm font-medium', isConnected ? 'text-green-600' : 'text-red-600']">
          {{ isConnected ? 'System Online' : 'Verbindung unterbrochen' }}
        </p>
      </div>
    </header>

    <div class="w-full max-w-2xl bg-white rounded-xl border border-slate-200 shadow-lg p-6 mb-6">
       <NoiseGauge :value="noiseValue" :isConnected="isConnected" />
    </div>

    <div class="w-full max-w-4xl">
      <NoiseGaugeTable 
        :history="analysisHistory" 
        :isConnected="isConnected" 
      />
    </div>

  </div>
</template>