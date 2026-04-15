<script setup lang="ts">
import { ref, watch} from 'vue';


const props = defineProps<{
noiseData:any;
  isConnected: boolean;
}>();

interface Measurement {
  timestamp: string;
  value: number;
  status: string;
  colorClass: string;
  textColor: string;
}

const measurements = ref<Measurement[]>([]);

/**
 * Status-Mapping: Hier wird der Status aus dem Backend ('GREEN', 'YELLOW', 'RED') 
 * auf deine UI-Labels und Tailwind-Klassen umgewandelt.  
 */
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


watch(() => props.noiseData, (newVal) => {
  if (!props.isConnected || !newVal) return; 
 // Zeitstempel formatieren (falls vorhanden) oder aktuellen Zeitpunkt verwenden
 const timestamp = newVal.time 
    ? new Date(newVal.time).toLocaleTimeString('de-DE') 
    : new Date().toLocaleTimeString('de-DE');

  const backendStatus = String(newVal.status || 'GREEN').toUpperCase();
  
  // Falls der Backend-Status unbekannt ist, defaulten wir auf 'GREEN'
  const config = statusConfig[backendStatus] ?? statusConfig['GREEN']!;

  // Neuen Wert oben einfügen
  measurements.value.unshift({
    timestamp: timestamp,
    value: newVal.value,
    status: config.label,
    colorClass: config.badge,
    textColor: config.text
  });

  // Liste begrenzen ????
  if (measurements.value.length > 50) {
    measurements.value.pop();
  }
}, { immediate: true, deep: true });


</script>

<template>
  <div class="w-full bg-white rounded-xl border border-slate-200 shadow-lg overflow-hidden flex flex-col max-h-[340px]">
    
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
              <span class="text-lg font-bold" :class="m.textColor">
                {{ m.value.toFixed(1) }}
              </span>
              <span class="text-xs text-slate-400 ml-1">dB</span>
            </td>
            
            <td class="w-1/3 px-6 py-4">
              <div class="flex justify-center">
                <div :class="['inline-flex items-center gap-2 px-3 py-1 rounded-full border text-[11px] font-semibold', m.colorClass]">
                  <span class="w-1.5 h-1.5 rounded-full bg-current"></span>
                  {{ m.status }}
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

<style scoped>
.scrollbar {
  scrollbar-gutter: stable;
}
.scrollbar::-webkit-scrollbar {
  width: 6px;
}
.scrollbar::-webkit-scrollbar-track {
  background: transparent;
}
.scrollbar::-webkit-scrollbar-thumb {
  background: #e2e8f0;
  border-radius: 10px;
}
.scrollbar::-webkit-scrollbar-thumb:hover {
  background: #cbd5e1;
}
</style>