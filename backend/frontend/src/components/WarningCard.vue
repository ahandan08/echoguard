<script setup lang="ts">
import { computed } from "vue";
import { type NoiseEventDto } from "@/services/api";

const props = defineProps<{
  event: NoiseEventDto;
}>();

const formatDateTime = (iso: string) => {
  if (!iso) return "";
  try {
    const date = new Date(iso);
    // Formatiert als "TT.MM., HH:MM Uhr", z.B. "17.05., 12:00 Uhr"
    return date.toLocaleDateString("de-DE", {
      day: "2-digit",
      month: "2-digit",
      hour: "2-digit",
      minute: "2-digit"
    }) + " Uhr";
  } catch (e) {
    return iso;
  }
};

const eventStatus = computed(() => {
  if (props.event.status) return props.event.status;
  if (props.event.max_db >= 80) return "RED";
  if (props.event.max_db >= 60) return "YELLOW";
  return "GREEN";
});

const style = computed(() => {
  switch (eventStatus.value) {
    case "RED":
      return {
        className: "warning-card--red",
        label: "Kritisch",
        copy: "Der Grenzwert wurde kritisch überschritten.",
      };
    case "YELLOW":
      return {
        className: "warning-card--amber",
        label: "Erhöht",
        copy: "Es wurde eine erhöhte Lautstärke registriert.",
      };
    default:
      return {
        className: "warning-card--green",
        label: "Ruhig",
        copy: "Der Schalldruckpegel ist im Normalbereich.",
      };
  }
});
</script>

<template>
  <article :class="['warning-card', style.className]">
    <div class="warning-card__rail">
      <div class="warning-card__line"></div>
      <span class="warning-card__dot"></span>
    </div>

    <div class="warning-card__body">
      <div class="warning-card__header-row">
        <div class="warning-card__meta">
          <svg class="meta-icon" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <rect x="3" y="4" width="18" height="18" rx="2" ry="2"></rect>
            <line x1="16" y1="2" x2="16" y2="6"></line>
            <line x1="8" y1="2" x2="8" y2="6"></line>
            <line x1="3" y1="10" x2="21" y2="10"></line>
          </svg>
          <span class="meta-time">{{ formatDateTime(event.start_time) }}</span>
          <span class="meta-separator">·</span>
          <span class="meta-id">ID #{{ event.event_id }}</span>
        </div>
        <span class="warning-card__badge">
          <span class="badge-dot"></span>
          {{ style.label }}
        </span>
      </div>

      <div class="warning-card__content">
        <div class="warning-card__desc-wrapper">
          <p class="warning-card__title">{{ style.copy }}</p>
          <p class="warning-card__detail">
            Maximalpegel: 
            <span class="db-val">{{ event.max_db.toFixed(1) }} dB</span>
            <template v-if="event.avg_db">
              <span class="detail-sep">·</span>
              Durchschnitt: <span class="db-val db-val--avg">{{ event.avg_db.toFixed(1) }} dB</span>
            </template>
          </p>
        </div>
      </div>
    </div>
  </article>
</template>

<style scoped>
.warning-card {
  --event-color: var(--eg-green);
  display: grid;
  grid-template-columns: 48px 1fr;
  border-bottom: 1px solid rgba(23, 32, 29, 0.06);
  background: rgba(255, 255, 255, 0.28);
  transition: background-color 0.2s ease, transform 0.2s ease;
}

.warning-card:hover {
  background: rgba(255, 255, 255, 0.6);
  transform: translateX(2px);
}

.warning-card--amber {
  --event-color: var(--eg-amber);
}

.warning-card--red {
  --event-color: var(--eg-red);
}

.warning-card__rail {
  position: relative;
  display: flex;
  justify-content: center;
  padding-top: 24px;
}

.warning-card__line {
  position: absolute;
  top: 0;
  bottom: 0;
  width: 2px;
  background: var(--eg-line);
}

.warning-card__dot {
  position: relative;
  z-index: 2;
  width: 10px;
  height: 10px;
  border: 2px solid var(--eg-panel);
  border-radius: 999px;
  background: var(--event-color);
  box-shadow: 0 0 0 4px color-mix(in srgb, var(--event-color) 12%, transparent);
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.warning-card:hover .warning-card__dot {
  transform: scale(1.25);
  box-shadow: 0 0 0 6px color-mix(in srgb, var(--event-color) 20%, transparent);
}

.warning-card--red .warning-card__dot {
  animation: pulse-red-dot 2s infinite;
}

@keyframes pulse-red-dot {
  0% {
    box-shadow: 0 0 0 0 rgba(181, 59, 68, 0.5);
  }
  70% {
    box-shadow: 0 0 0 6px rgba(181, 59, 68, 0);
  }
  100% {
    box-shadow: 0 0 0 0 rgba(181, 59, 68, 0);
  }
}

.warning-card__body {
  padding: 20px 24px 20px 0;
}

.warning-card__header-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.warning-card__meta {
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--eg-soft);
  font-family: "IBM Plex Mono", monospace;
  font-size: 0.68rem;
  font-weight: 700;
  letter-spacing: 0.04em;
  text-transform: uppercase;
}

.meta-icon {
  width: 12px;
  height: 12px;
  stroke: currentColor;
  opacity: 0.6;
}

.meta-time {
  color: var(--eg-ink);
}

.meta-separator {
  color: var(--eg-line);
}

.meta-id {
  color: var(--eg-soft);
}

.warning-card__content {
  margin-top: 8px;
}

.warning-card__title {
  color: var(--eg-ink);
  font-size: 0.95rem;
  font-weight: 700;
  line-height: 1.4;
}

.warning-card__detail {
  margin-top: 6px;
  color: var(--eg-muted);
  font-size: 0.82rem;
  font-weight: 600;
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 6px;
}

.db-val {
  color: var(--event-color);
  font-family: "IBM Plex Mono", monospace;
  font-weight: 700;
}

.db-val--avg {
  color: var(--eg-muted);
}

.detail-sep {
  color: var(--eg-line);
}

.warning-card__badge {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  min-height: 24px;
  padding: 0 10px;
  border: 1px solid color-mix(in srgb, var(--event-color) 22%, white);
  border-radius: 999px;
  background: color-mix(in srgb, var(--event-color) 8%, white);
  color: var(--event-color);
  font-family: "IBM Plex Mono", monospace;
  font-size: 0.66rem;
  font-weight: 700;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  white-space: nowrap;
}

.badge-dot {
  width: 6px;
  height: 6px;
  border-radius: 999px;
  background: currentColor;
}

@media (max-width: 560px) {
  .warning-card__header-row {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }
}
</style>
