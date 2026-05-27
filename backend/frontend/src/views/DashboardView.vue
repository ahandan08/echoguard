<script setup lang="ts">
import { onMounted, onUnmounted, ref, watch, computed } from "vue";
import NoiseGauge from "@/components/NoiseGauge.vue";
import NoiseGaugeTable from "@/components/NoiseGaugeTable.vue";
import { useNoiseWebSocket, type NoiseData } from "@/services/api";

const { noiseValue, noiseData, isConnected, connect, disconnect } = useNoiseWebSocket();

const analysisHistory = ref<NoiseData[]>([]);
const peakValue = ref<number>(0);
const totalValueSum = ref<number>(0);
const valueCount = ref<number>(0);
const hasLiveStationData = ref(false);

const avgValue = computed(() => {
  return valueCount.value > 0 ? totalValueSum.value / valueCount.value : 0;
});

const stationReady = computed(() => hasLiveStationData.value || noiseValue.value > 0);

const stationStatusCopy = computed(() => {
  if (!isConnected.value) {
    return {
      label: "Backend-Verbindung wird aufgebaut",
      detail: "Der Leitstand verbindet sich mit dem EchoGuard-Server. Sobald die Verbindung steht, wird die Messstation automatisch gesucht.",
      step: "CONNECTING",
    };
  }

  return {
    label: "Messstation wird synchronisiert",
    detail: "Warte auf den ersten Sensorwert. Danach werden Pegelanzeige, Messprotokoll und Session-Statistiken freigeschaltet.",
    step: "WAITING FOR SENSOR",
  };
});

watch(noiseValue, (val) => {
  if (val > 0) {
    hasLiveStationData.value = true;
    if (val > peakValue.value) peakValue.value = val;
    totalValueSum.value += val;
    valueCount.value += 1;
  }
});

const statusStyle = computed(() => {
  const val = noiseValue.value;
  if (val >= 80) {
    return {
      dotClass: "bg-[#b53b44]",
      label: "Kritisch",
      desc: "Grenzwert erreicht oder überschritten",
      textClass: "text-rose-600",
      accent: "#b53b44",
    };
  }
  if (val >= 60) {
    return {
      dotClass: "bg-[#ba7621]",
      label: "Erhöht",
      desc: "Messbereich zwischen 60 und 80 dB",
      textClass: "text-amber-600",
      accent: "#ba7621",
    };
  }
  return {
    dotClass: "bg-[#1f8a59]",
    label: "Ruhig",
    desc: "Messbereich unter 60 dB",
    textClass: "text-emerald-600",
    accent: "#1f8a59",
  };
});

watch(noiseData, (newData) => {
  if (newData) {
    hasLiveStationData.value = true;
    analysisHistory.value = [{ ...newData }, ...analysisHistory.value].slice(0, 10);
  }
}, { deep: true });

onMounted(async () => {
  connect();

  try {
    if (import.meta.env.MODE === "test") return;
    const { fetchLatestAnalysisSingle } = await import("@/services/api");
    const initialData = await fetchLatestAnalysisSingle();
    if (initialData) {
      analysisHistory.value = [initialData];
    }
  } catch (error) {
    console.error("Fehler beim Laden der initialen Tabellendaten:", error);
  }
});

onUnmounted(() => disconnect());
</script>

<template>
  <section class="page-shell">
    <header class="page-header">
      <div>
        <p class="page-kicker">Live-Leitstand</p>
        <h1 class="page-title">Echtzeit-Monitor</h1>
        <p class="page-subtitle">
          Kontinuierliche Pegelueberwachung mit WebSocket-Signal, Session-Kennzahlen und den letzten Messpunkten.
        </p>
      </div>

      <div :class="['status-pill', isConnected ? 'text-emerald-600' : 'text-rose-600']">
        <span class="status-dot"></span>
        {{ isConnected ? 'System Online' : 'Verbindung unterbrochen' }}
      </div>
    </header>

    <section v-if="!stationReady" class="station-loader" aria-live="polite">
      <div class="station-loader__visual" aria-hidden="true">
        <span class="station-loader__ring station-loader__ring--outer"></span>
        <span class="station-loader__ring station-loader__ring--middle"></span>
        <span class="station-loader__core"></span>
      </div>

      <div class="station-loader__content">
        <p class="page-kicker">{{ stationStatusCopy.step }}</p>
        <h2>{{ stationStatusCopy.label }}</h2>
        <p>{{ stationStatusCopy.detail }}</p>

        <div class="station-loader__checks">
          <span :class="{ 'station-loader__check--active': isConnected }">
            <i></i>
            Backend {{ isConnected ? 'online' : 'nicht verbunden' }}
          </span>
          <span>
            <i></i>
            Sensorstream ausstehend
          </span>
          <span>
            <i></i>
            Statistiken werden vorbereitet
          </span>
        </div>
      </div>
    </section>

    <template v-else>
      <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4 mb-5">
      <article class="metric-card" style="--metric-accent: #1f8a59; --metric-color: #17201d">
        <p class="metric-label">Aktuell</p>
        <p class="metric-value">{{ noiseValue.toFixed(1) }}<span class="metric-unit">dB</span></p>
        <p class="metric-note">Live-Signal aus dem Sensorknoten</p>
      </article>

      <article class="metric-card" style="--metric-accent: #b53b44; --metric-color: #b53b44">
        <p class="metric-label">Peak</p>
        <p class="metric-value">{{ peakValue.toFixed(1) }}<span class="metric-unit">dB</span></p>
        <p class="metric-note">Hoechster Wert dieser Session</p>
      </article>

      <article class="metric-card" style="--metric-accent: #315e73; --metric-color: #17201d">
        <p class="metric-label">Durchschnitt</p>
        <p class="metric-value">{{ avgValue.toFixed(1) }}<span class="metric-unit">dB</span></p>
        <p class="metric-note">Laufender Mittelwert seit Seitenstart</p>
      </article>

      <article class="metric-card" :style="{ '--metric-accent': statusStyle.accent }">
        <p class="metric-label">Umgebung</p>
        <div class="mt-4 flex items-center gap-3">
          <span :class="['w-2.5 h-2.5 rounded-full shadow-sm', statusStyle.dotClass]"></span>
          <span :class="['text-xl font-bold', statusStyle.textClass]">{{ statusStyle.label }}</span>
        </div>
        <p class="metric-note">{{ statusStyle.desc }}</p>
      </article>
    </div>

    <div class="grid grid-cols-1 lg:grid-cols-12 gap-5 items-stretch">
      <section class="panel lg:col-span-5 min-h-[430px] flex flex-col">
        <div class="flex items-start justify-between gap-4">
          <div>
            <p class="section-label">Pegelanzeige</p>
            <p class="mt-2 text-sm text-[var(--eg-muted)]">
              Analoges Instrument fuer den aktuellen Schalldruckpegel.
            </p>
          </div>
          <span class="status-pill text-[var(--eg-blue)]">0-120 dB</span>
        </div>
        <div class="mt-6 flex flex-1 items-center">
          <NoiseGauge :value="noiseValue" :isConnected="isConnected" />
        </div>
      </section>

      <section class="lg:col-span-7 min-h-[430px]">
        <NoiseGaugeTable :history="analysisHistory" :isConnected="isConnected" />
      </section>
      </div>
    </template>
  </section>
</template>

<style scoped>
.station-loader {
  min-height: 520px;
  display: grid;
  grid-template-columns: minmax(220px, 0.74fr) 1fr;
  align-items: center;
  gap: 34px;
  padding: 34px;
  border: 1px solid var(--eg-line);
  border-radius: var(--eg-radius);
  background:
    linear-gradient(135deg, rgba(251, 252, 248, 0.96), rgba(238, 242, 236, 0.9)),
    repeating-linear-gradient(90deg, rgba(23, 32, 29, 0.04) 0 1px, transparent 1px 18px);
  box-shadow: var(--eg-shadow);
  overflow: hidden;
}

.station-loader__visual {
  position: relative;
  width: min(330px, 72vw);
  aspect-ratio: 1;
  margin: 0 auto;
  display: grid;
  place-items: center;
}

.station-loader__ring,
.station-loader__core {
  position: absolute;
  border-radius: 999px;
}

.station-loader__ring {
  border: 1px solid rgba(31, 138, 89, 0.2);
  animation: station-scan 2.4s ease-in-out infinite;
}

.station-loader__ring--outer {
  inset: 0;
}

.station-loader__ring--middle {
  inset: 46px;
  animation-delay: 0.36s;
  border-color: rgba(49, 94, 115, 0.22);
}

.station-loader__core {
  width: 74px;
  height: 74px;
  background: #17201d;
  box-shadow:
    0 0 0 10px rgba(23, 32, 29, 0.06),
    0 0 0 24px rgba(31, 138, 89, 0.08);
}

.station-loader__core::after {
  content: "";
  position: absolute;
  inset: 28px;
  border-radius: 999px;
  background: var(--eg-green);
  box-shadow: 0 0 26px rgba(31, 138, 89, 0.8);
}

.station-loader__content h2 {
  margin-top: 10px;
  color: var(--eg-ink);
  font-size: clamp(1.7rem, 3vw, 2.6rem);
  font-weight: 700;
  line-height: 1.05;
}

.station-loader__content > p:not(.page-kicker) {
  max-width: 580px;
  margin-top: 14px;
  color: var(--eg-muted);
  font-size: 1rem;
}

.station-loader__checks {
  margin-top: 26px;
  display: grid;
  gap: 10px;
}

.station-loader__checks span {
  min-height: 38px;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 0 13px;
  border: 1px solid rgba(23, 32, 29, 0.08);
  border-radius: 7px;
  background: rgba(255, 255, 255, 0.48);
  color: var(--eg-muted);
  font-family: "IBM Plex Mono", monospace;
  font-size: 0.72rem;
  font-weight: 700;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

.station-loader__checks i {
  width: 8px;
  height: 8px;
  border-radius: 999px;
  background: var(--eg-soft);
  box-shadow: 0 0 0 4px rgba(137, 149, 143, 0.12);
}

.station-loader__check--active {
  color: var(--eg-green-dark) !important;
}

.station-loader__check--active i {
  background: var(--eg-green);
  box-shadow: 0 0 0 4px rgba(31, 138, 89, 0.13);
}

@keyframes station-scan {
  0% {
    opacity: 0.35;
    transform: scale(0.92);
  }
  50% {
    opacity: 1;
    transform: scale(1);
  }
  100% {
    opacity: 0.35;
    transform: scale(0.92);
  }
}

@media (max-width: 780px) {
  .station-loader {
    grid-template-columns: 1fr;
    padding: 24px;
  }

  .station-loader__visual {
    width: min(260px, 74vw);
  }
}
</style>
