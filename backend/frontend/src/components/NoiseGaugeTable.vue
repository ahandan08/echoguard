<script setup lang="ts">
import { ref, watch } from 'vue';

const props = defineProps<{
  history: any[]; // Array von NoiseData
  isConnected: boolean;
}>();

interface Measurement {
  id: string; // Unique ID for keying transitions
  timestamp: string;
  value: number;
  statusLabel: string;
  bgColour: string;
  borderColour: string;
  textColour: string;
}

const measurements = ref<Measurement[]>([]);

const statusConfig: Record<string, { label: string, bg: string, border: string, text: string }> = {
  'GREEN': {
    label: 'Ruhig',
    bg: '#B3DA4915',
    border: '#B3DA4940',
    text: '#6b900a' // Slightly darker for accessibility/contrast on white bg
  },
  'YELLOW': {
    label: 'Erhöht',
    bg: '#49982F15',
    border: '#49982F40',
    text: '#387c20' // Slightly darker for readability
  },
  'RED': {
    label: 'Zu Laut',
    bg: '#2E6F4012', 
    border: '#2E6F4035', 
    text: '#1b4d2a'
  } 
};


watch(() => props.history, (newList) => {
  if (!newList || newList.length === 0) {
    measurements.value = [];
    return;
  }

  measurements.value = newList.map((item, idx) => {
    const backendStatus = String(item.status || 'GREEN').toUpperCase();
    const config = statusConfig[backendStatus] ?? statusConfig['GREEN']!;
    const displayTime = item.time 
      ? new Date(item.time).toLocaleTimeString('de-DE') 
      : new Date().toLocaleTimeString('de-DE');

    return {
      // Use time + value + index as a fallback key for unique identification
      id: item.time ? `${item.time}-${item.value}-${idx}` : `${Date.now()}-${item.value}-${idx}`,
      timestamp: displayTime,
      value: Number(item.value || 0),
      statusLabel: config.label,
      borderColour: config.border,
      bgColour: config.bg,
      textColour: config.text
    };
  });
}, { deep: true, immediate: true });
</script>

<template>
  <div class="w-full bg-white rounded-2xl border border-slate-100 shadow-md overflow-hidden flex flex-col max-h-[340px]">
    <table class="w-full text-left table-fixed border-b border-slate-100">
      <thead class="bg-slate-50">
        <tr>
          <th class="w-1/3 px-6 py-3.5 text-[10px] font-bold text-slate-400 uppercase tracking-widest text-center">Zeitstempel</th>
          <th class="w-1/3 px-6 py-3.5 text-[10px] font-bold text-slate-400 uppercase tracking-widest text-center">Messwert</th>
          <th class="w-1/3 px-6 py-3.5 text-[10px] font-bold text-slate-400 uppercase tracking-widest text-center">Status</th>
        </tr>
      </thead>
    </table>

    <div class="overflow-y-auto flex-grow scrollbar">
      <table class="w-full text-left table-fixed">
        <!-- TransitionGroup used as tbody to animate new rows in real-time -->
        <TransitionGroup 
          tag="tbody" 
          name="row-list" 
          class="divide-y divide-slate-100"
        >
          <tr 
            v-for="m in measurements" 
            :key="m.id" 
            class="hover:bg-slate-50/80 transition-colors duration-200"
          >
            <td class="w-1/3 px-6 py-3 text-sm text-slate-500 font-mono text-center">
              {{ m.timestamp }}
            </td>
            
            <td class="w-1/3 px-6 py-3 text-center">
              <span class="text-base font-extrabold" :style="{ color: m.textColour }">
                {{ m.value.toFixed(1) }}
              </span>
              <span class="text-xs text-slate-400 ml-1">dB</span>
            </td>
            
            <td class="w-1/3 px-6 py-3">
              <div class="flex justify-center">
                <div 
                  class="inline-flex items-center gap-1.5 px-2.5 py-0.5 rounded-full border text-[10px] font-bold" 
                  :style="{ backgroundColor: m.bgColour, borderColor: m.borderColour, color: m.textColour }"
                >
                  <span class="w-1.5 h-1.5 rounded-full bg-current"></span>
                  {{ m.statusLabel }}
                </div>
              </div>
            </td>
          </tr>
        </TransitionGroup>
      </table>
      
      <div v-if="measurements.length === 0" class="p-10 text-center text-slate-400 text-sm italic">
        Warte auf Sensordaten...
      </div>
    </div>
  </div>
</template>

<style scoped>
/* List transitions for real-time updates */
.row-list-enter-active,
.row-list-leave-active {
  transition: all 0.3s ease;
}
.row-list-enter-from {
  opacity: 0;
  transform: translateY(-12px);
}
.row-list-leave-to {
  opacity: 0;
  transform: translateY(12px);
}
.row-list-move {
  transition: transform 0.3s ease;
}

/* Custom scrollbar styling for premium look */
.scrollbar::-webkit-scrollbar {
  width: 5px;
}
.scrollbar::-webkit-scrollbar-track {
  background: transparent;
}
.scrollbar::-webkit-scrollbar-thumb {
  background: #cbd5e1;
  border-radius: 4px;
}
.scrollbar::-webkit-scrollbar-thumb:hover {
  background: #94a3b8;
}
</style>