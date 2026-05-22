<script setup lang="ts">
import { onMounted, onUnmounted, ref, watch, computed } from "vue";
import NoiseGauge from "@/components/NoiseGauge.vue";
import NoiseGaugeTable from "@/components/NoiseGaugeTable.vue";
import { useNoiseWebSocket, fetchLatestAnalysisSingle, type NoiseData } from "@/services/api"; 

const { noiseValue, noiseData, isConnected, connect, disconnect } = useNoiseWebSocket();

// Live-Werte
const analysisHistory = ref<NoiseData[]>([]);

// KPI States
const peakValue = ref<number>(0);
const totalValueSum = ref<number>(0);
const valueCount = ref<number>(0);

const avgValue = computed(() => {
  return valueCount.value > 0 ? (totalValueSum.value / valueCount.value) : 0;
});

// Update Peak and Average based on real-time data
watch(noiseValue, (val) => {
  if (val > 0) {
    if (val > peakValue.value) {
      peakValue.value = val;
    }
    totalValueSum.value += val;
    valueCount.value += 1;
  }
});

// Status configuration helper
const statusStyle = computed(() => {
  const val = noiseValue.value;
  if (val >= 80) {
    return {
      dotClass: 'bg-red-500 shadow-red-500/50 animate-pulse',
      label: 'Zu Laut',
      desc: 'Pegel kritisch (>= 80 dB)'
    };
  } else if (val >= 60) {
    return {
      dotClass: 'bg-amber-500 shadow-amber-500/50',
      label: 'Erhöht',
      desc: 'Mäßige Lautstärke (60-80 dB)'
    };
  } else {
    return {
      dotClass: 'bg-emerald-500 shadow-emerald-500/50',
      label: 'Ruhig',
      desc: 'Angenehme Umgebung (< 60 dB)'
    };
  }
});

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
  <div class="min-h-screen bg-slate-50/50 p-4 md:p-10 flex flex-col items-center">
    
    <!-- Title & System Status -->
    <header class="mb-10 text-center w-full max-w-6xl flex flex-col md:flex-row md:items-center md:justify-between border-b border-slate-100 pb-6">
      <div class="text-left">
        <h1 class="font-extrabold text-slate-800 tracking-tight text-3xl">
          Echtzeit-Monitor
        </h1>
        <p class="text-slate-500 text-sm mt-1">Live Lärmanalyse und Sensorüberwachung</p>
      </div>
      <div class="flex items-center gap-3 bg-white px-4 py-2 rounded-xl border border-slate-100 shadow-sm mt-4 md:mt-0 self-start md:self-auto">
        <span :class="['w-2.5 h-2.5 rounded-full relative flex', isConnected ? 'bg-emerald-500' : 'bg-red-500']">
          <span v-if="isConnected" class="animate-ping absolute inline-flex h-full w-full rounded-full bg-emerald-400 opacity-75"></span>
        </span>
        <p :class="['text-xs font-semibold uppercase tracking-wider', isConnected ? 'text-emerald-600' : 'text-red-600']">
          {{ isConnected ? 'System Online' : 'Verbindung getrennt' }}
        </p>
      </div>
    </header>

    <!-- KPI Dashboard Grid -->
    <div class="w-full max-w-6xl grid grid-cols-2 lg:grid-cols-4 gap-4 mb-8">
      <!-- Current Card -->
      <div class="bg-white p-5 rounded-2xl border border-slate-100 shadow-sm hover:shadow-md transition-all duration-200 flex flex-col justify-between">
        <span class="text-[10px] font-bold text-slate-400 uppercase tracking-widest">Aktuell</span>
        <div class="mt-2 flex items-baseline gap-1">
          <span class="text-3xl font-extrabold text-slate-800">{{ noiseValue.toFixed(1) }}</span>
          <span class="text-sm font-semibold text-slate-400">dB</span>
        </div>
        <span class="text-[10px] font-medium text-emerald-500 mt-2 flex items-center gap-1">
          <span class="w-1.5 h-1.5 rounded-full bg-emerald-500 animate-ping"></span> Live-Messung
        </span>
      </div>
      
      <!-- Peak Card -->
      <div class="bg-white p-5 rounded-2xl border border-slate-100 shadow-sm hover:shadow-md transition-all duration-200 flex flex-col justify-between">
        <span class="text-[10px] font-bold text-slate-400 uppercase tracking-widest">Spitzenwert (Peak)</span>
        <div class="mt-2 flex items-baseline gap-1">
          <span class="text-3xl font-extrabold text-red-500">{{ peakValue.toFixed(1) }}</span>
          <span class="text-sm font-semibold text-slate-400">dB</span>
        </div>
        <span class="text-[10px] font-medium text-slate-400 mt-2">Seit Sitzungsstart</span>
      </div>

      <!-- Avg Card -->
      <div class="bg-white p-5 rounded-2xl border border-slate-100 shadow-sm hover:shadow-md transition-all duration-200 flex flex-col justify-between">
        <span class="text-[10px] font-bold text-slate-400 uppercase tracking-widest">Durchschnitt</span>
        <div class="mt-2 flex items-baseline gap-1">
          <span class="text-3xl font-extrabold text-emerald-600">{{ avgValue.toFixed(1) }}</span>
          <span class="text-sm font-semibold text-slate-400">dB</span>
        </div>
        <span class="text-[10px] font-medium text-slate-400 mt-2">Laufende Berechnung</span>
      </div>

      <!-- Status Card -->
      <div class="bg-white p-5 rounded-2xl border border-slate-100 shadow-sm hover:shadow-md transition-all duration-200 flex flex-col justify-between">
        <span class="text-[10px] font-bold text-slate-400 uppercase tracking-widest">Lärm-Pegel</span>
        <div class="mt-2 flex items-center gap-2">
          <span :class="['w-3.5 h-3.5 rounded-full border-2 border-white shadow-sm', statusStyle.dotClass]"></span>
          <span class="text-xl font-bold text-slate-800">{{ statusStyle.label }}</span>
        </div>
        <span class="text-[10px] font-medium text-slate-400 mt-2 leading-none">{{ statusStyle.desc }}</span>
      </div>
    </div>

    <!-- Live Data Visualization Row -->
    <div class="w-full max-w-6xl grid grid-cols-1 lg:grid-cols-12 gap-8 items-start">
      <!-- Left: Gauge -->
      <div class="lg:col-span-5 bg-white rounded-2xl border border-slate-100 shadow-md p-6">
        <h3 class="text-xs font-bold text-slate-400 uppercase tracking-widest mb-4">Pegelanzeige</h3>
        <NoiseGauge :value="noiseValue" :isConnected="isConnected" />
      </div>

      <!-- Right: List Table -->
      <div class="lg:col-span-7">
        <NoiseGaugeTable 
          :history="analysisHistory" 
          :isConnected="isConnected" 
        />
      </div>
    </div>

  </div>
</template>