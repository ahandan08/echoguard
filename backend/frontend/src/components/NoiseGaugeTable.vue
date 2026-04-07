<script setup lang="ts">
import { ref, watch } from 'vue';

// 1. Empfange die Daten vom Parent (Dashboard)
const props = defineProps<{
  currentValue: number;
  isConnected: boolean;
}>();

interface Measurement {
  timestamp: string;
  value: number;
  status: string;
  colorClass: string;
}

const measurements = ref<Measurement[]>([]);

watch(() => props.currentValue, (newVal) => {
  if (!props.isConnected) return; 

  const now = new Date().toLocaleTimeString('de-DE');
  
  // Status bestimmen
  let status = 'Grün';
  let color = 'text-green-400 border-green-400/50 bg-green-400/10';
  
  if (newVal > 75) {
    status = 'Kritisch';
    color = 'text-red-400 border-red-400/50 bg-red-400/10';
  } else if (newVal > 60) {
    status = 'Dunkelgrün';
    color = 'text-emerald-500 border-emerald-500/50 bg-emerald-500/10';
  }

  // Neuen Wert oben einfügen
  measurements.value.unshift({
    timestamp: now,
    value: newVal,
    status: status,
    colorClass: color
  });

  // Liste begrenzen 
  if (measurements.value.length > 8) {
    measurements.value.pop();
  }
});
</script>
<template>
  <div class="w-full bg-white rounded-xl border border-slate-200 shadow-lg overflow-hidden">
    <table class="w-full text-left">
      <thead class="bg-slate-50">
        <tr>
          <th class="px-6 py-3 text-[10px] font-bold text-slate-400 uppercase tracking-widest">Zeitstempel</th>
          <th class="px-6 py-3 text-[10px] font-bold text-slate-400 uppercase tracking-widest">Messwert</th>
          <th class="px-6 py-3 text-[10px] font-bold text-slate-400 uppercase tracking-widest">Status</th>
        </tr>
      </thead>
      <tbody class="divide-y divide-slate-100">
        <tr v-for="(m, index) in measurements" :key="index" class="hover:bg-slate-50 transition-colors">
          <td class="px-6 py-4 text-sm text-slate-400 font-mono">{{ m.timestamp }}</td>
          
          <td class="px-6 py-4">
            <span class="text-lg font-bold text-emerald-600">{{ m.value.toFixed(1) }}</span>
            <span class="text-xs text-slate-400 ml-1">dB</span>
          </td>
          
          <td class="px-6 py-4">
            <div :class="['inline-flex items-center gap-2 px-3 py-1 rounded-full border text-[11px] font-semibold', m.colorClass]">
              <span class="w-1.5 h-1.5 rounded-full bg-current"></span>
              {{ m.status }}
            </div>
          </td>
        </tr>
      </tbody>
    </table>
    
    <div v-if="measurements.length === 0" class="p-10 text-center text-slate-400 text-sm italic">
      Warte auf Sensordaten...
    </div>
  </div>
</template>