<script setup lang="ts">
import { computed } from 'vue'; 
import { type NoiseEventDto } from '@/services/api';

const props = defineProps<{ 
  event: NoiseEventDto 
}>();

const formatTime = (iso: string) => {
  return new Date(iso).toLocaleTimeString('de-DE', { hour: '2-digit', minute: '2-digit' });
};


const eventStatus = computed(() => {
  if (props.event.status) return props.event.status;
  if (props.event.max_db >= 80) return 'RED';
  if (props.event.max_db > 40) return 'YELLOW'; 
  return 'GREEN';
});

const style = computed(() => {
  const s = eventStatus.value;
  
  switch (s) {
    case 'RED': 
      return { 
        dot: '#2E6F40', 
        bg: '#2E6F4012', 
        border: '#2E6F4035', 
        text: '#1B4D2A', 
        label: 'Zu Laut' 
      };
    case 'YELLOW': 
      return { dot: '#49982F', bg: '#49982F15', border: '#49982F30', text: '#49982F', label: 'Erhöht' };
    default: 
      return { dot: '#B3DA49', bg: '#B3DA4915', border: '#B3DA4930', text: '#B3DA49', label: 'Ruhig' };
  }
});
</script>

<template>
  <div class="relative">
    <div class="flex items-center mb-2 pl-6">
      <div 
        class="absolute -left-[11px] w-4 h-4 rounded-full border-[3px] border-white shadow-sm z-10 transition-colors duration-500"
        :style="{ backgroundColor: style.dot }" 
      ></div>
      
      <span class="text-xs text-gray-400 font-bold tracking-wide">
        {{ formatTime(event.start_time) }} Uhr
      </span>
    </div>

    <div 
      class="rounded-xl border p-5 transition-all duration-300 ml-1"
      :style="{ backgroundColor: style.bg, borderColor: style.border }"
    >
      <div class="flex items-start justify-between">
        <div class="flex gap-4">
          <div>
            <div class="text-[13px] leading-tight text-gray-800">
              <span class="font-bold">Lärm-Analyse</span> 
              <span class="text-gray-500 mx-1">ID #{{ event.event_id }}</span> 
            </div>
            
            <p class="text-gray-700 text-[14px] mt-2 font-semibold leading-snug">
              {{ eventStatus === 'RED' ? 'Es ist gerade viel zu laut!' : (eventStatus === 'YELLOW' ? 'Die Lautstärke ist erhöht.' : 'Die Lautstärke ist in Ordnung.') }}
            </p>

            <p class="text-gray-400 text-[11px] mt-2 uppercase tracking-tighter font-bold">
              Messwert: {{ event.max_db.toFixed(1) }} dB
            </p>
          </div>
        </div>

        <div 
          class="px-2 py-0.5 rounded text-[10px] font-black uppercase border"
          :style="{ color: style.text, borderColor: style.border, backgroundColor: 'white' }"
        >
          {{ style.label }}
        </div>
      </div>
    </div>
  </div>
</template>