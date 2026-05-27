<script setup lang="ts">
import { computed } from "vue";
import { type NoiseEventDto } from "@/services/api";

const props = defineProps<{
  event: NoiseEventDto;
}>();

const formatTime = (iso: string) => {
  return new Date(iso).toLocaleTimeString("de-DE", { hour: "2-digit", minute: "2-digit" });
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
      <span class="warning-card__dot"></span>
    </div>

    <div class="warning-card__body">
      <div class="warning-card__meta">
        <span>{{ formatTime(event.start_time) }} Uhr</span>
        <span>ID #{{ event.event_id }}</span>
      </div>

      <div class="warning-card__content">
        <div>
          <p class="warning-card__title">{{ style.copy }}</p>
          <p class="warning-card__detail">
            Maximalwert
            <strong>{{ event.max_db.toFixed(1) }} dB</strong>
            <span v-if="event.avg_db"> · Durchschnitt {{ event.avg_db.toFixed(1) }} dB</span>
          </p>
        </div>

        <span class="warning-card__badge">{{ style.label }}</span>
      </div>
    </div>
  </article>
</template>

<style scoped>
.warning-card {
  --event-color: var(--eg-green);
  display: grid;
  grid-template-columns: 40px 1fr;
  border-bottom: 1px solid rgba(23, 32, 29, 0.07);
  background: rgba(255, 255, 255, 0.28);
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

.warning-card__rail::after {
  content: "";
  position: absolute;
  top: 0;
  bottom: 0;
  width: 1px;
  background: var(--eg-line);
}

.warning-card__dot {
  position: relative;
  z-index: 1;
  width: 10px;
  height: 10px;
  border: 2px solid var(--eg-panel);
  border-radius: 999px;
  background: var(--event-color);
  box-shadow: 0 0 0 4px color-mix(in srgb, var(--event-color) 14%, transparent);
}

.warning-card__body {
  padding: 18px 20px 18px 0;
}

.warning-card__meta {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  color: var(--eg-soft);
  font-family: "IBM Plex Mono", monospace;
  font-size: 0.68rem;
  font-weight: 700;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

.warning-card__content {
  margin-top: 8px;
  display: flex;
  align-items: start;
  justify-content: space-between;
  gap: 16px;
}

.warning-card__title {
  color: var(--eg-ink);
  font-size: 0.95rem;
  font-weight: 700;
}

.warning-card__detail {
  margin-top: 6px;
  color: var(--eg-muted);
  font-size: 0.82rem;
}

.warning-card__detail strong {
  color: var(--event-color);
  font-family: "IBM Plex Mono", monospace;
  font-weight: 700;
}

.warning-card__badge {
  display: inline-flex;
  min-height: 26px;
  align-items: center;
  padding: 0 9px;
  border: 1px solid color-mix(in srgb, var(--event-color) 28%, white);
  border-radius: 999px;
  background: color-mix(in srgb, var(--event-color) 9%, white);
  color: var(--event-color);
  font-family: "IBM Plex Mono", monospace;
  font-size: 0.66rem;
  font-weight: 700;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  white-space: nowrap;
}

@media (max-width: 560px) {
  .warning-card__content {
    flex-direction: column;
  }
}
</style>
