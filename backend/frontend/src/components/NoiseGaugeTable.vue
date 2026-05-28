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
  accent: string;
  barClass: string;
}

const measurements = ref<Measurement[]>([]);

const statusConfig = {
  GREEN: {
    label: "Ruhig",
    badge: "badge badge--green",
    value: "text-emerald-600",
    accent: "var(--eg-green)",
    barClass: "bar--green",
  },
  YELLOW: {
    label: "Erhöht",
    badge: "badge badge--amber",
    value: "text-amber-600",
    accent: "var(--eg-amber)",
    barClass: "bar--amber",
  },
  RED: {
    label: "Zu Laut",
    badge: "badge badge--red",
    value: "text-rose-600",
    accent: "var(--eg-red)",
    barClass: "bar--red",
  },
} as const;

watch(() => props.history, (newList) => {
  if (!newList || newList.length === 0) {
    measurements.value = [];
    return;
  }

  // Auf genau 5 Werte begrenzen für eine fixe Tabellenhöhe
  const slicedList = newList.slice(0, 3);

  measurements.value = slicedList.map((item, idx) => {
    const backendStatus = String(item.status || "GREEN").toUpperCase();
    const config = statusConfig[backendStatus as keyof typeof statusConfig] ?? statusConfig.GREEN;
    const displayTime = item.time
        ? new Date(item.time).toLocaleTimeString("de-DE")
        : new Date().toLocaleTimeString("de-DE");

    return {
      id: item.time ? `${item.time}-${item.value}` : `${Date.now()}-${item.value}-${idx}`,
      timestamp: displayTime,
      value: Number(item.value || 0),
      statusLabel: config.label,
      badgeClass: config.badge,
      valueClass: config.value,
      accent: config.accent,
      barClass: config.barClass,
    };
  });
}, { deep: true, immediate: true });
</script>

<template>
  <div class="noise-table panel">
    <div class="noise-table__header">
      <div>
        <p class="section-label">Messprotokoll</p>
        <p class="noise-table__subtitle">Die neuesten Sensorereignisse</p>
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
          <th style="width: 45%">Messwert</th>
          <th style="width: 25%">Status</th>
        </tr>
        </thead>

        <TransitionGroup tag="tbody" name="row-list" class="fixed-tbody">
          <tr 
            v-for="m in measurements" 
            :key="m.id"
            :style="{ '--row-accent': m.accent }"
          >
            <td class="mono" style="width: 30%">
              <div class="time-cell-inner">
                <svg class="time-icon" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <circle cx="12" cy="12" r="10"></circle>
                  <polyline points="12 6 12 12 16 14"></polyline>
                </svg>
                <span>{{ m.timestamp }}</span>
              </div>
            </td>
            <td style="width: 45%">
              <div class="value-container">
                <div class="value-text">
                  <span :class="['value-cell', m.valueClass]">{{ m.value.toFixed(1) }}</span>
                  <span class="unit-cell">dB</span>
                </div>
                <div class="db-bar-wrapper">
                  <div 
                    class="db-bar" 
                    :class="m.barClass" 
                    :style="{ width: Math.min((m.value / 120) * 100, 100) + '%' }"
                  ></div>
                </div>
              </div>
            </td>
            <td style="width: 25%">
              <span :class="m.badgeClass">
                <span class="badge-dot"></span>
                {{ m.statusLabel }}
              </span>
            </td>
          </tr>
        </TransitionGroup>
      </table>

      <div v-if="measurements.length === 0" class="empty-state">
        <div class="pulse-dot"></div>
        <span class="empty-state-text">Warte auf Sensordaten...</span>
      </div>
    </div>
  </div>
</template>

<style scoped>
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
  overflow: hidden; /* Scrollbar ausblenden bei fixen 5 Zeilen */
  padding: 8px 20px 20px 20px;
}

/* WICHTIG: separate erlaubt Abstände zwischen Zeilen und border-radius */
table {
  width: 100%;
  border-collapse: separate;
  border-spacing: 0 8px;
  table-layout: fixed;
}

thead {
  position: sticky;
  top: 0;
  z-index: 2;
  background: var(--eg-panel-2);
}

/* Tabellenkopf-Zellen benötigen keine Abstände im spacing */
th {
  padding: 8px 12px 12px 12px;
  color: var(--eg-soft);
  font-family: "IBM Plex Mono", monospace;
  font-size: 0.66rem;
  font-weight: 700;
  letter-spacing: 0.12em;
  text-transform: uppercase;
  text-align: left;
}

td {
  padding: 14px 12px;
  color: var(--eg-muted);
  font-size: 0.9rem;
  font-weight: 600;
  border-top: 1px solid var(--eg-line);
  border-bottom: 1px solid var(--eg-line);
  background: rgba(255, 255, 255, 0.45);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  transition: background-color 0.2s ease, border-color 0.2s ease;
}

/* Die erste Zelle in der Zeile erhält die linke Abrundung und den farbigen Akzentbalken */
tr td:first-child {
  border-top-left-radius: 8px;
  border-bottom-left-radius: 8px;
  border-left: 4px solid var(--row-accent, var(--eg-green));
}

/* Die letzte Zelle erhält die rechte Abrundung und den rechten Rand */
tr td:last-child {
  border-top-right-radius: 8px;
  border-bottom-right-radius: 8px;
  border-right: 1px solid var(--eg-line);
}

/* Hover-Effekte auf Tabellenzeilen */
tbody tr {
  cursor: pointer;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

tbody tr:hover {
  transform: translateY(-2px);
}

tbody tr:hover td {
  background: rgba(255, 255, 255, 0.9);
  border-top-color: color-mix(in srgb, var(--row-accent, var(--eg-green)) 40%, var(--eg-line));
  border-bottom-color: color-mix(in srgb, var(--row-accent, var(--eg-green)) 40%, var(--eg-line));
}

tbody tr:hover td:last-child {
  border-right-color: color-mix(in srgb, var(--row-accent, var(--eg-green)) 40%, var(--eg-line));
}

/* Zeit-Spalten Styling */
.time-cell-inner {
  display: flex;
  align-items: center;
  gap: 8px;
  font-family: "IBM Plex Mono", monospace;
  color: var(--eg-ink);
}

.time-icon {
  width: 14px;
  height: 14px;
  stroke: var(--eg-soft);
  flex-shrink: 0;
}

/* Messwert-Visualisierungsleiste */
.value-container {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.value-text {
  display: flex;
  align-items: baseline;
}

.mono,
.value-cell {
  font-family: "IBM Plex Mono", monospace;
}

.value-cell {
  font-size: 1.05rem;
  font-weight: 700;
}

.unit-cell {
  margin-left: 4px;
  color: var(--eg-soft);
  font-size: 0.75rem;
  font-weight: 700;
}

.db-bar-wrapper {
  width: 100%;
  height: 6px;
  background: rgba(23, 32, 29, 0.06);
  border-radius: 99px;
  overflow: hidden;
}

.db-bar {
  height: 100%;
  border-radius: 99px;
  transition: width 0.5s cubic-bezier(0.25, 0.8, 0.25, 1);
}

.bar--green {
  background: linear-gradient(90deg, #3bb57c, var(--eg-green));
}

.bar--amber {
  background: linear-gradient(90deg, #f0a23a, var(--eg-amber));
}

.bar--red {
  background: linear-gradient(90deg, #f75c68, var(--eg-red));
}

/* Badge Styling */
.badge {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  min-height: 25px;
  padding: 0 10px;
  border: 1px solid;
  border-radius: 999px;
  font-family: "IBM Plex Mono", monospace;
  font-size: 0.66rem;
  font-weight: 700;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

.badge-dot {
  width: 6px;
  height: 6px;
  border-radius: 999px;
  background: currentColor;
}

.badge--green {
  border-color: rgba(31, 138, 89, 0.22);
  background: rgba(31, 138, 89, 0.08);
  color: var(--eg-green-dark);
  box-shadow: 0 2px 6px rgba(31, 138, 89, 0.05);
}

.badge--amber {
  border-color: rgba(186, 118, 33, 0.26);
  background: rgba(186, 118, 33, 0.09);
  color: var(--eg-amber);
  box-shadow: 0 2px 6px rgba(186, 118, 33, 0.05);
}

.badge--red {
  border-color: rgba(181, 59, 68, 0.26);
  background: rgba(181, 59, 68, 0.08);
  color: var(--eg-red);
  box-shadow: 0 2px 6px rgba(181, 59, 68, 0.05);
}

/* Empty State */
.empty-state {
  padding: 54px 20px;
  color: var(--eg-muted);
  text-align: center;
  font-weight: 600;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
}

.pulse-dot {
  width: 8px;
  height: 8px;
  border-radius: 99px;
  background-color: var(--eg-green);
  box-shadow: 0 0 0 0 rgba(31, 138, 89, 0.4);
  animation: pulse-dot-anim 1.6s infinite;
}

@keyframes pulse-dot-anim {
  0% {
    transform: scale(0.95);
    box-shadow: 0 0 0 0 rgba(31, 138, 89, 0.7);
  }
  70% {
    transform: scale(1);
    box-shadow: 0 0 0 6px rgba(31, 138, 89, 0);
  }
  100% {
    transform: scale(0.95);
    box-shadow: 0 0 0 0 rgba(31, 138, 89, 0);
  }
}

/* --- ANIMATIONS-FIX FÜR STATISCHE GRÖSSEN --- */

.fixed-tbody {
  position: relative;
}

.row-list-enter-active,
.row-list-leave-active {
  transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1);
}

/* Wenn ein Element gelöscht wird, nimm es aus dem Fluss, damit nichts springt */
.row-list-leave-active {
  position: absolute;
  width: 100%; /* Behält die Breite beim Rausfliegen bei */
}

/* Highlight / Pulse Animation für neue Zeilen */
@keyframes row-highlight {
  0% {
    background: rgba(31, 138, 89, 0.22);
    transform: scale(0.98);
    opacity: 0.5;
  }
  50% {
    background: rgba(31, 138, 89, 0.1);
  }
  100% {
    background: rgba(255, 255, 255, 0.45);
    transform: scale(1);
    opacity: 1;
  }
}

.row-list-enter-active td {
  animation: row-highlight 0.8s cubic-bezier(0.25, 0.8, 0.25, 1);
}

.row-list-enter-from {
  opacity: 0;
  transform: translateY(-16px);
}

.row-list-leave-to {
  opacity: 0;
  transform: translateY(16px);
}

.row-list-move {
  transition: transform 0.4s cubic-bezier(0.25, 0.8, 0.25, 1);
}

@media (max-width: 640px) {
  .noise-table__header {
    flex-direction: column;
  }

  .noise-table__scroll {
    padding: 8px 10px 10px 10px;
  }

  td {
    padding: 10px 8px;
    font-size: 0.78rem;
  }

  .db-bar-wrapper {
    display: none; /* Auf kleinen Geräten ausblenden um Platz zu sparen */
  }
}
</style>