<script setup lang="ts">
import { ref, watch } from 'vue';

const props = defineProps<{
  history: any[]; // Array von NoiseData
  isConnected: boolean;
}>();

interface Measurement {
  timestamp: string;
  value: number;
  statusLabel: string;
  badgeClass: string;
  textColour: string;
}

const measurements = ref<Measurement[]>([]);


const statusConfig: Record<string, { label: string, badge: string, text: string }> = {
  'GREEN': {
    label: 'Ruhig',
    badge: 'text-emerald-600 border-emerald-200 bg-emerald-50',
    text: 'text-emerald-600'
  },
  'YELLOW': {
    label: 'Erhöht',
    badge: 'text-amber-600 border-amber-200 bg-amber-50',
    text: 'text-amber-600'
  },
  'RED': {
    label: 'Zu Laut',
    badge: 'text-rose-600 border-rose-200 bg-rose-50',
    text: 'text-rose-600'
  } 
};


watch(() => props.history, (newList) => {
  if (!newList || newList.length === 0) return;

measurements.value = newList.map(item => {
    const backendStatus = String(item.status || 'GREEN').toUpperCase();
    
    const config = statusConfig[backendStatus] ?? statusConfig['GREEN']!;

    const displayTime = item.time 
      ? new Date(item.time).toLocaleTimeString('de-DE') 
      : new Date().toLocaleTimeString('de-DE');

    return {
      timestamp: displayTime,
      value: Number(item.value || 0),
      statusLabel: config.label,
      badgeClass: config.badge,
      textColour: config.text
    };
  });
}, { deep: true, immediate: true });
</script>

<template>
  <div class="w-full bg-white rounded-xl border border-slate-200 shadow-lg overflow-hidden flex flex-col max-h-[400px]">
    <table class="w-full text-left table-fixed border-b border-slate-100">
      <thead class="bg-slate-50">
        <tr>
          <th class="w-1/3 px-6 py-4 text-[10px] font-bold text-slate-400 uppercase tracking-widest text-center">Zeitstempel</th>
          <th class="w-1/3 px-6 py-4 text-[10px] font-bold text-slate-400 uppercase tracking-widest text-center">Messwert</th>
          <th class="w-1/3 px-6 py-4 text-[10px] font-bold text-slate-400 uppercase tracking-widest text-center">Status</th>
        </tr>
      </thead>
    </table>

    <div class="overflow-y-auto flex-grow scrollbar">
      <table class="w-full text-left table-fixed">
        <tbody class="divide-y divide-slate-100">
          <tr v-for="(m, index) in measurements" :key="index" class="hover:bg-slate-50 transition-colors">
            <td class="w-1/3 px-6 py-4 text-sm text-slate-400 font-mono text-center">
              {{ m.timestamp }}
            </td>
            
            <td class="w-1/3 px-6 py-4 text-center">
              <span class="text-lg font-bold" :class="m.textColour">
                {{ m.value.toFixed(1) }}
              </span>
              <span class="text-xs text-slate-400 ml-1">dB</span>
            </td>
            
            <td class="w-1/3 px-6 py-4">
              <div class="flex justify-center">
                <div :class="['inline-flex items-center gap-2 px-3 py-1 rounded-full border text-[11px] font-semibold', m.badgeClass]">
                  <span class="w-1.5 h-1.5 rounded-full bg-current"></span>
                  {{ m.statusLabel }}
                </div>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
      
      <div v-if="measurements.length === 0" class="p-10 text-center text-slate-400 text-sm italic">
        Warte auf Sensordaten...
      </div>
    </div>
  </div>
</template>