<script setup lang="ts">
import { ref, watch} from 'vue';


const props = defineProps<{
  currentValue: number;
  isConnected: boolean;
}>();

interface Measurement {
  timestamp: string;
  value: number;
  status: string;
  colorClass: string;
  textColor: string;
}

const measurements = ref<Measurement[]>([
    /** 
 {
    timestamp: "14:05:22",
    value: 82.4,
    status: "Zu Laut",
    colorClass: "text-[#196D25] border-[#196D25]/30 bg-[#196D25]/10",
    textColor: "text-[#196D25]"
  },
  {
    timestamp: "14:04:10",
    value: 55.2,
    status: "Ruhig",
    colorClass: "text-[#B3DA49] border-[#B3DA49]/30 bg-[#B3DA49]/10",
    textColor: "text-[#B3DA49]"
  },
  {
    timestamp: "14:05:22",
    value: 82.4,
    status: "Zu Laut",
    colorClass: "text-[#196D25] border-[#196D25]/30 bg-[#196D25]/10",
    textColor: "text-[#196D25]"
  },
  {
    timestamp: "14:04:10",
    value: 55.2,
    status: "Ruhig",
    colorClass: "text-[#B3DA49] border-[#B3DA49]/30 bg-[#B3DA49]/10",
    textColor: "text-[#B3DA49]"
  },
    {
        timestamp: "14:03:45",
        value: 68.9,
        status: "Erhöht",
        colorClass: "text-[#49982F] border-[#49982F]/30 bg-[#49982F]/10",
        textColor: "text-[#49982F]"
    }
    ,
 {    timestamp: "14:02:30",
    value: 72.1,
    status: "Erhöht",
    colorClass: "text-[#49982F] border-[#49982F]/30 bg-[#49982F]/10",
    textColor: "text-[#49982F]"
  }*/
]);

const getColorData = (val: number) => {
  if (val <= 60) {
    return {
      status: 'Ruhig',
      badge: 'text-[#B3DA49] border-[#B3DA49]/30 bg-[#B3DA49]/10',
      text: 'text-[#B3DA49]'
    };
  } else if (val <= 80) {
    return {
      status: 'Erhöht',
      badge: 'text-[#49982F] border-[#49982F]/30 bg-[#49982F]/10',
      text: 'text-[#49982F]'
    };
  } else {
    return {
      status: 'Zu Laut',
      badge: 'text-[#196D25] border-[#196D25]/30 bg-[#196D25]/10',
      text: 'text-[#196D25]'
    };
  }
};


watch(() => props.currentValue, (newVal) => {
  if (!props.isConnected) return; 

  const now = new Date().toLocaleTimeString('de-DE');
 const data = getColorData(newVal);

  // Neuen Wert oben einfügen
  measurements.value.unshift({
    timestamp: now,
    value: newVal,
    status: data.status,
    colorClass: data.badge,
    textColor: data.text
  });

  // Liste begrenzen ????
  if (measurements.value.length > 50) {
    measurements.value.pop();
  }
});
</script><template>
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

    <div class="overflow-y-auto flex-grow custom-scrollbar">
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
.custom-scrollbar {
  scrollbar-gutter: stable;
}
.custom-scrollbar::-webkit-scrollbar {
  width: 6px;
}
.custom-scrollbar::-webkit-scrollbar-track {
  background: transparent;
}
.custom-scrollbar::-webkit-scrollbar-thumb {
  background: #e2e8f0;
  border-radius: 10px;
}
.custom-scrollbar::-webkit-scrollbar-thumb:hover {
  background: #cbd5e1;
}
</style>