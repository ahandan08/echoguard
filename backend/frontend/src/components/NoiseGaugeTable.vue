<script setup lang="ts">
import { ref, watch } from "vue";

const props = defineProps<{
  history: any[];
  isConnected: boolean;
}>();

interface Measurement {
  id: string;
  timestamp: string;
  value: number;
  statusLabel: string;
  badgeClass: string;
  valueClass: string;
}

const measurements = ref<Measurement[]>([]);

const statusConfig = {
  GREEN: {
    label: "Ruhig",
    badge: "badge badge--green",
    value: "text-emerald-600",
  },
  YELLOW: {
    label: "Erhöht",
    badge: "badge badge--amber",
    value: "text-amber-600",
  },
  RED: {
    label: "Zu Laut",
    badge: "badge badge--red",
    value: "text-rose-600",
  },
} as const;

watch(() => props.history, (newList) => {
  if (!newList || newList.length === 0) {
    measurements.value = [];
    return;
  }

  measurements.value = newList.map((item, idx) => {
    const backendStatus = String(item.status || "GREEN").toUpperCase();
    const config = statusConfig[backendStatus as keyof typeof statusConfig] ?? statusConfig.GREEN;
    const displayTime = item.time
        ? new Date(item.time).toLocaleTimeString("de-DE")
        : new Date().toLocaleTimeString("de-DE");

    return {
      id: item.time ? `${item.time}-${item.value}-${idx}` : `${Date.now()}-${item.value}-${idx}`,
      timestamp: displayTime,
      value: Number(item.value || 0),
      statusLabel: config.label,
      badgeClass: config.badge,
      valueClass: config.value,
    };
  });
}, { deep: true, immediate: true });
</script>

<template>
  <div class="noise-table panel">
    <div class="noise-table__header">
      <div>
        <p class="section-label">Messprotokoll</p>
        <p class="noise-table__subtitle">Die letzten validierten Sensorereignisse</p>
      </div>
      <span :class="['status-pill', isConnected ? 'text-emerald-600' : 'text-rose-600']">
        <span class="status-dot"></span>
        {{ measurements.length }} Eintraege
      </span>
    </div>

    <div class="noise-table__scroll">
      <table>
        <thead>
        <tr>
          <th style="width: 30%">Zeit</th>
          <th style="width: 35%">Messwert</th>
          <th style="width: 35%">Status</th>
        </tr>
        </thead>

        <TransitionGroup tag="tbody" name="row-list" class="fixed-tbody">
          <tr v-for="m in measurements" :key="m.id">
            <td class="mono" style="width: 30%">{{ m.timestamp }}</td>
            <td style="width: 35%">
              <span :class="['value-cell', m.valueClass]">{{ m.value.toFixed(1) }}</span>
              <span class="unit-cell">dB</span>
            </td>
            <td style="width: 35%">
              <span :class="m.badgeClass">{{ m.statusLabel }}</span>
            </td>
          </tr>
        </TransitionGroup>
      </table>

      <div v-if="measurements.length === 0" class="empty-state">
        Warte auf Sensordaten...
      </div>
    </div>
  </div>
</template>

<style scoped>
/* Bestehende Layout-Styles beibehalten */
.noise-table {
  height: 100%;
  min-height: 430px;
  display: flex;
  flex-direction: column;
  padding: 0;
  overflow: hidden;
}

.noise-table__header {
  display: flex;
  align-items: start;
  justify-content: space-between;
  gap: 16px;
  padding: 20px;
  border-bottom: 1px solid var(--eg-line);
}

.noise-table__subtitle {
  margin-top: 5px;
  color: var(--eg-muted);
  font-size: 0.86rem;
}

.noise-table__scroll {
  flex: 1;
  overflow: auto;
}

/* WICHTIG: fixed zwingt die Tabelle, sich an die Prozentangaben zu halten */
table {
  width: 100%;
  border-collapse: collapse;
  table-layout: fixed;
}

thead {
  position: sticky;
  top: 0;
  z-index: 1;
  background: var(--eg-panel-2);
}

th,
td {
  padding: 13px 20px;
  border-bottom: 1px solid rgba(23, 32, 29, 0.07);
  text-align: left;
  /* Verhindert Textumbruch, der die Zeilenhöhe verändern würde */
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

th {
  color: var(--eg-soft);
  font-family: "IBM Plex Mono", monospace;
  font-size: 0.66rem;
  font-weight: 700;
  letter-spacing: 0.12em;
  text-transform: uppercase;
}

td {
  color: var(--eg-muted);
  font-size: 0.9rem;
  font-weight: 600;
}

tbody tr {
  background: rgba(255, 255, 255, 0.38);
  transition: background 140ms ease, opacity 0.24s ease, transform 0.24s ease;
}

tbody tr:hover {
  background: rgba(31, 138, 89, 0.05);
}

.mono,
.value-cell {
  font-family: "IBM Plex Mono", monospace;
}

.value-cell {
  font-size: 1rem;
  font-weight: 700;
}

.unit-cell {
  margin-left: 4px;
  color: var(--eg-soft);
  font-size: 0.75rem;
  font-weight: 700;
}

.badge {
  display: inline-flex;
  align-items: center;
  min-height: 25px;
  padding: 0 9px;
  border: 1px solid;
  border-radius: 999px;
  font-family: "IBM Plex Mono", monospace;
  font-size: 0.66rem;
  font-weight: 700;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

.badge--green {
  border-color: rgba(31, 138, 89, 0.22);
  background: rgba(31, 138, 89, 0.08);
  color: var(--eg-green-dark);
}

.badge--amber {
  border-color: rgba(186, 118, 33, 0.26);
  background: rgba(186, 118, 33, 0.09);
  color: var(--eg-amber);
}

.badge--red {
  border-color: rgba(181, 59, 68, 0.26);
  background: rgba(181, 59, 68, 0.08);
  color: var(--eg-red);
}

.empty-state {
  padding: 54px 20px;
  color: var(--eg-muted);
  text-align: center;
  font-weight: 600;
}

/* --- ANIMATIONS-FIX FÜR STATISCHE GRÖSSEN --- */

.row-list-enter-active,
.row-list-leave-active {
  transition: all 0.24s ease;
}

/* Wenn ein Element gelöscht wird, nimm es aus dem Fluss, damit nichts springt */
.row-list-leave-active {
  position: absolute;
  width: 100%; /* Behält die Breite beim Rausflog bei */
}

.row-list-enter-from {
  opacity: 0;
  transform: translateY(-8px);
}

.row-list-leave-to {
  opacity: 0;
  transform: translateY(8px);
}

.row-list-move {
  transition: transform 0.24s ease;
}

@media (max-width: 640px) {
  .noise-table__header {
    flex-direction: column;
  }

  th,
  td {
    padding: 12px 10px;
    font-size: 0.78rem;
  }
}
</style>