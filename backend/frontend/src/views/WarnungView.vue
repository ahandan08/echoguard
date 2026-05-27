<script setup lang="ts">
import { ref, onMounted, computed, watch, onUnmounted } from "vue";
import { fetchDailyWarnings, type NoiseEventDto, useNoiseWebSocket } from "@/services/api";
import WarningCard from "@/components/WarningCard.vue";

const events = ref<NoiseEventDto[]>([]);
const searchQuery = ref("");
const filterStatus = ref("ALL");

const { noiseData, connect, disconnect } = useNoiseWebSocket();

const filteredEvents = computed(() => {
  return events.value.filter((event) => {
    const matchesSearch = event.event_id ? event.event_id.toString().includes(searchQuery.value) : true;
    const matchesFilter = filterStatus.value === "ALL" || event.status === filterStatus.value;
    return matchesSearch && matchesFilter;
  });
});

watch(noiseData, (newData) => {
  if (newData && (newData.status === "RED" || newData.status === "YELLOW")) {
    const liveWarning: NoiseEventDto = {
      event_id: Date.now(),
      start_time: newData.time || new Date().toISOString(),
      end_time: null,
      max_db: newData.value,
      avg_db: newData.value,
      status: newData.status as NoiseEventDto["status"],
    };

    events.value = [liveWarning, ...events.value];
  }
});

onMounted(async () => {
  connect();

  try {
    const backendData = await fetchDailyWarnings();
    if (backendData && backendData.length > 0) {
      events.value = backendData.filter((event) => event.status === "RED" || event.status === "YELLOW");
    } else {
      events.value = [
        {
          event_id: 9001,
          start_time: new Date(Date.now() - 1000 * 60 * 5).toISOString(),
          end_time: null,
          max_db: 94.2,
          avg_db: 88.0,
          status: "RED",
        },
        {
          event_id: 9002,
          start_time: new Date(Date.now() - 1000 * 60 * 20).toISOString(),
          end_time: null,
          max_db: 73.5,
          avg_db: 66.1,
          status: "YELLOW",
        },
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
  <section class="page-shell page-shell-narrow">
    <header class="page-header">
      <div>
        <p class="page-kicker">Incident Log</p>
        <h1 class="page-title">Warnungen &amp; Vorfälle</h1>
        <p class="page-subtitle">Protokollierte Pegelereignisse mit ID, Messzeit und Schweregrad.</p>
      </div>
      <span class="status-pill text-[var(--eg-blue)]">{{ filteredEvents.length }} Ereignisse</span>
    </header>

    <section class="panel mb-5">
      <div class="grid grid-cols-1 sm:grid-cols-[1fr_190px] gap-3">
        <label class="relative block">
          <span class="sr-only">Suche nach ID</span>
          <input
            v-model="searchQuery"
            type="text"
            placeholder="Suche nach ID..."
            class="field-control py-2.5 pl-10 pr-4"
          />
          <span class="absolute left-3 top-1/2 -translate-y-1/2 text-[var(--eg-soft)]">
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
              <path d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" />
            </svg>
          </span>
        </label>

        <label class="relative block">
          <span class="sr-only">Status filtern</span>
          <select v-model="filterStatus" class="field-control py-2.5 pl-4 pr-9 appearance-none">
            <option value="ALL">Alle Vorfälle</option>
            <option value="RED">Kritisch</option>
            <option value="YELLOW">Erhöht</option>
          </select>
          <span class="pointer-events-none absolute right-3 top-1/2 -translate-y-1/2 text-[var(--eg-soft)]">
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
              <path d="M19 9l-7 7-7-7" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" />
            </svg>
          </span>
        </label>
      </div>
    </section>

    <section class="panel incident-panel">
      <div class="incident-panel__head">
        <div>
          <p class="section-label">Protokollverlauf</p>
          <p class="incident-panel__sub">Heute erfasste Grenzwertnähe und Überschreitungen</p>
        </div>
      </div>

      <div class="incident-list">
        <WarningCard v-for="event in filteredEvents" :key="event.event_id" :event="event" />

        <div v-if="filteredEvents.length === 0" class="empty-copy">
          Keine Lärm-Vorfälle für diesen Filter gefunden.
        </div>
      </div>
    </section>
  </section>
</template>

<style scoped>
.incident-panel {
  padding: 0;
  overflow: hidden;
}

.incident-panel__head {
  padding: 20px;
  border-bottom: 1px solid var(--eg-line);
}

.incident-panel__sub {
  margin-top: 5px;
  color: var(--eg-muted);
  font-size: 0.86rem;
}

.incident-list {
  position: relative;
  display: grid;
}

.empty-copy {
  padding: 34px 20px;
  color: var(--eg-muted);
  font-weight: 600;
}
</style>
