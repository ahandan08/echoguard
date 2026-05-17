<script setup lang="ts">
import { ref, onMounted, computed, watch, onUnmounted } from 'vue';
import { fetchDailyWarnings, type NoiseEventDto, useNoiseWebSocket } from '@/services/api';
import WarningCard from '@/components/WarningCard.vue';

const events = ref<NoiseEventDto[]>([]);
const searchQuery = ref('');
const filterStatus = ref('ALL'); 

const { noiseData, connect, disconnect } = useNoiseWebSocket();

// Filtert die Liste nach ID und Dropdown-Auswahl
const filteredEvents = computed(() => {
  return events.value.filter(e => {
    const matchesSearch = e.event_id ? e.event_id.toString().includes(searchQuery.value) : true;
    const matchesFilter = filterStatus.value === 'ALL' || e.status === filterStatus.value;
    
    return matchesSearch && matchesFilter;
  });
});

// Fängt Live-Analysen ab von RED und YELLOW
watch(noiseData, (newData) => {
  if (newData && (newData.status === 'RED' || newData.status === 'YELLOW')) {
    const tempId = Date.now(); 
    
    const liveWarning: NoiseEventDto = {
      event_id: tempId,
      start_time: newData.time || new Date().toISOString(),
      end_time: null,
      max_db: newData.value,
      avg_db: newData.value,
      status: newData.status
    };

    events.value = [liveWarning, ...events.value];
  }
});

onMounted(async () => {
  connect(); 
  
  try {
    const backendData = await fetchDailyWarnings(); 
    if (backendData && backendData.length > 0) {
     
      events.value = backendData.filter(e => e.status === 'RED' || e.status === 'YELLOW');
    } else {
    
      events.value = [
        {
          event_id: 9001,
          start_time: new Date(Date.now() - 1000 * 60 * 5).toISOString(), 
          end_time: null,
          max_db: 94.2, 
          avg_db: 88.0,
          status: 'RED' // Zu Laut
        },
        {
          event_id: 9002,
          start_time: new Date(Date.now() - 1000 * 60 * 20).toISOString(), 
          end_time: null,
          max_db: 73.5, 
          avg_db: 66.1,
          status: 'YELLOW' // Erhöht
        }
      ];
    }
  } catch (err) {
    console.error("Fehler beim Initialisieren der Ansicht:", err);
  }
});

onUnmounted(() => {
  disconnect(); 
});
</script>

<template>
  <div class="bg-[#F8F9FB] min-h-screen p-4 md:p-8">
    <div class="max-w-5xl mx-auto bg-white rounded-lg shadow-sm border border-gray-200">
      
      <div class="p-4 border-b border-gray-100 flex flex-col md:flex-row gap-4 items-center">
        <div class="relative flex-grow w-full">
          <span class="absolute inset-y-0 left-0 pl-3 flex items-center text-gray-400">
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" stroke-width="2"/></svg>
          </span>
          <input v-model="searchQuery" type="text" placeholder="Suche nach ID..." 
                 class="w-full pl-10 pr-4 py-2 text-sm border border-gray-200 rounded-md focus:outline-none focus:ring-1 focus:ring-blue-500" />
        </div>
        
        <select v-model="filterStatus" class="border border-gray-200 rounded-md py-2 px-4 text-sm text-gray-600 outline-none bg-white">
          <option value="ALL">Alle Status</option>
          <option value="RED">Zu Laut </option>
          <option value="YELLOW">Erhöht </option>
        </select>
      </div>

      <div class="p-6">
        <div class="flex items-center gap-4 mb-2"> 
          <div class="bg-gray-100 rounded-full p-1.5 z-10 text-emerald-500"> 
            <svg class="w-3 h-3" fill="currentColor" viewBox="0 0 20 20"><path d="M5.293 7.293a1 1 0 011.414 0L10 10.586l3.293-3.293a1 1 0 111.414 1.414l-4 4a1 1 0 01-1.414 0l-4-4a1 1 0 010-1.414z"/></svg>
          </div>
          <span class="font-bold text-gray-700 text-sm">Heute</span>
          <div class="ml-auto text-[10px] font-bold text-gray-400 bg-gray-50 px-2 py-0.5 rounded-full border border-gray-100">
            {{ filteredEvents.length }} Ereignisse
          </div>
        </div>

        <div class="relative ml-[11px] border-l-2 border-gray-100 pt-6 pb-10 space-y-12">
          
          <WarningCard 
            v-for="event in filteredEvents" 
            :key="event.event_id" 
            :event="event" 
          />
          
          <div v-if="filteredEvents.length === 0" class="pl-10 text-sm text-gray-400 italic">
            Keine Lärm-Vorfälle für diesen Filter gefunden.
          </div>
        </div>
      </div>

    </div>
  </div>
</template>