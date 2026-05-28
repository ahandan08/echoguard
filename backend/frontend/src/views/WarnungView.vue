<script setup lang="ts">
import { ref, onMounted, computed, onUnmounted } from "vue";
// Wir importieren die passenden Funktionen für deine Endpunkte
import { fetchRecentEvents, fetchDailyWarnings } from "@/services/api"; 
import WarningCard from "@/components/WarningCard.vue";

const events = ref<any[]>([]); // Nutze hier deinen Typ, z.B. NoiseEventDto[]
const searchQuery = ref("");
const filterStatus = ref("ALL");

let pollingInterval: ReturnType<typeof setInterval> | null = null;

const filteredEvents = computed(() => {
  return events.value.filter((event) => {
    // Da deine DB-Spalte "event_id" heißt, mappt das Backend es meist als eventId oder event_id
    const id = event.eventId || event.event_id;
    const matchesSearch = id ? id.toString().includes(searchQuery.value) : true;
    
    // Falls dein Backend kein "status" Feld im Event hat, filtert er hier nur nach der Suche
    const matchesFilter = filterStatus.value === "ALL" || event.status === filterStatus.value;
    return matchesSearch && matchesFilter;
  });
});

// Holt die aktuellsten Ereignisse vom REST-Endpunkt (/api/noise/events/recent)
const updateLiveEvents = async () => {
  try {
    const recentEvents = await fetchRecentEvents();
    if (recentEvents && recentEvents.length > 0) {
      // Wir überschreiben die Liste mit den aktuellsten Daten vom Server
      events.value = recentEvents;
    }
  } catch (err) {
    console.error("Fehler beim Polling der aktuellen Events:", err);
  }
};

onMounted(async () => {
  // 1. Initialer Ladevorgang beim Starten der Seite
  try {
    const backendData = await fetchDailyWarnings();
    if (backendData && backendData.length > 0) {
      events.value = backendData;
    } else {
      // Fallback/Mockdaten, falls die DB noch komplett leer ist
      events.value = [
        {
          eventId: 9001,
          startTime: new Date(Date.now() - 1000 * 60 * 5).toISOString(),
          endTime: null,
          maxDb: 94.2,
          avgDb: 88.0,
          status: "RED",
        },
        {
          eventId: 9002,
          startTime: new Date(Date.now() - 1000 * 60 * 20).toISOString(),
          endTime: null,
          maxDb: 73.5,
          avgDb: 66.1,
          status: "YELLOW",
        },
      ];
    }
  } catch (err) {
    console.error("Fehler beim Initialisieren der Ansicht:", err);
  }

  // 2. Regelmäßiges Update alle 3 Sekunden über den /recent Endpunkt
  pollingInterval = setInterval(updateLiveEvents, 3000);
});

onUnmounted(() => {
  if (pollingInterval) {
    clearInterval(pollingInterval);
  }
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
        <TransitionGroup name="fade-list" tag="div">
          <WarningCard v-for="event in filteredEvents" :key="event.event_id" :event="event" />
        </TransitionGroup>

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
  text-align: center;
}

/* Animationen für die Vorfalls-Liste */
.fade-list-enter-active,
.fade-list-leave-active {
  transition: all 0.4s cubic-bezier(0.25, 0.8, 0.25, 1);
}

.fade-list-enter-from {
  opacity: 0;
  transform: translateY(-20px);
}

.fade-list-leave-to {
  opacity: 0;
  transform: translateY(20px);
}

.fade-list-move {
  transition: transform 0.4s cubic-bezier(0.25, 0.8, 0.25, 1);
}
</style>
