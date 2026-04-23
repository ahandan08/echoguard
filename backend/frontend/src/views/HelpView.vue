```vue
<script setup lang="ts">
import { ref, computed, nextTick } from 'vue'
import {
  BookOpenIcon,
  ExclamationTriangleIcon,
  ChartBarIcon,
  PlayIcon
} from '@heroicons/vue/24/outline'

type Card = {
  title: string
  desc: string
  icon: any
  id: string
}

const search = ref('')
const active = ref<number | null>(null)
const highlighted = ref<string | null>(null)

const cards: Card[] = [
  {
    id: 'anleitung',
    title: 'Anleitung',
    desc: 'Schritt-für-Schritt Hilfe zur Nutzung',
    icon: BookOpenIcon
  },
  {
    id: 'geraet',
    title: 'Gerät funktioniert nicht',
    desc: 'Fehlerbehebung für dein Gerät',
    icon: ExclamationTriangleIcon
  },
  {
    id: 'messwerte',
    title: 'Messwerte unplausibel',
    desc: 'Probleme mit Daten verstehen',
    icon: ChartBarIcon
  },
  {
    id: 'messung',
    title: 'Messungen starten nicht',
    desc: 'Startprobleme beheben',
    icon: PlayIcon
  }
]

const faq = [
  {
    question: 'Wo kann ich das Gerät verwenden?',
    answer: 'Du kannst es in Innenräumen unter normalen Bedingungen nutzen.'
  },
  {
    question: 'Warum startet meine Messung nicht?',
    answer: 'Überprüfe Stromversorgung, Verbindung und starte das Gerät neu.'
  },
  {
    question: 'Wie interpretiere ich die Werte?',
    answer: 'Die Werte hängen von Umgebung und Sensor ab.'
  }
]

const toggle = (i: number) => {
  active.value = active.value === i ? null : i
}

const handleCardClick = async (id: string) => {
  await nextTick()
  const el = document.getElementById(id)
  if (!el) return

  el.scrollIntoView({ behavior: 'smooth', block: 'start' })

  highlighted.value = id
  setTimeout(() => {
    highlighted.value = null
  }, 1500)
}

const sectionClass = (id: string) => [
  'p-10 md:p-12 rounded-2xl transition shadow-sm',
  highlighted.value === id
    ? 'bg-green-100 ring-2 ring-green-400'
    : 'bg-white'
]

const filteredCards = computed(() =>
  cards.filter(c =>
    c.title.toLowerCase().includes(search.value.toLowerCase())
  )
)

const filteredFaq = computed(() =>
  faq.filter(f =>
    f.question.toLowerCase().includes(search.value.toLowerCase())
  )
)
</script>

<template>
  <div class="min-h-screen bg-gray-50 text-gray-800">
    <!-- HERO -->
    <section class="bg-green-600 text-white py-20 px-4 text-center">
      <h1 class="text-4xl md:text-5xl font-semibold mb-8 leading-tight">
        Wobei benötigst du Hilfe?
      </h1>

      <input
        v-model="search"
        type="text"
        placeholder="Nach Antworten suchen..."
        class="w-full max-w-lg px-6 py-4 text-lg rounded-full bg-white text-gray-800 placeholder-gray-400 shadow-lg outline-none focus:ring-2 focus:ring-white/70"
      />
    </section>

    <!-- CARDS -->
    <section class="max-w-5xl mx-auto px-4 -mt-12 grid gap-6 sm:grid-cols-2">
      <div
        v-for="item in filteredCards"
        :key="item.id"
        @click="handleCardClick(item.id)"
        class="bg-white rounded-2xl p-6 shadow-md hover:shadow-xl hover:-translate-y-1 transition cursor-pointer group"
      >
        <div class="w-14 h-14 flex items-center justify-center rounded-full bg-green-100 text-green-600 mb-4 group-hover:scale-110 transition">
          <component :is="item.icon" class="w-7 h-7" />
        </div>

        <h3 class="md:text-3xl font-semibold mb-4">
          {{ item.title }}
        </h3>
        <p class="text-gray-500 text-base md:text-lg">
          {{ item.desc }}
        </p>
      </div>
    </section>

    <!-- EMPTY STATE -->
    <div
      v-if="!filteredCards.length && !filteredFaq.length"
      class="text-center text-gray-400 mt-12 text-lg"
    >
      Keine Ergebnisse gefunden
    </div>

    <!-- CONTENT SECTIONS -->
    <section class="max-w-4xl mx-auto px-6 py-24 space-y-16">

      <div id="anleitung" :class="sectionClass('anleitung')">
        <h2 class="text-2xl md:text-3xl font-semibold mb-4">Anleitung</h2>
        <p class="text-base md:text-lg leading-relaxed text-gray-700">
          Hier findest du eine Schritt-für-Schritt Anleitung zur Nutzung des Geräts.
        </p>
      </div>

      <div id="geraet" :class="sectionClass('geraet')">
        <h2 class="text-2xl md:text-3xl font-semibold mb-4">Gerät funktioniert nicht</h2>
        <p class="text-base md:text-lg leading-relaxed text-gray-700">
          Überprüfe Stromversorgung, Verbindung und starte das Gerät neu.
        </p>
      </div>

      <div id="messwerte" :class="sectionClass('messwerte')">
        <h2 class="text-2xl md:text-3xl font-semibold mb-4">Messwerte unplausibel</h2>
        <p class="text-base md:text-lg leading-relaxed text-gray-700">
          Prüfe die Kalibrierung und beachte die Umgebungsbedingungen.
        </p>
      </div>

      <div id="messung" :class="sectionClass('messung')">
        <h2 class="text-2xl md:text-3xl font-semibold mb-4">Messungen starten nicht</h2>
        <p class="text-base md:text-lg leading-relaxed text-gray-700">
          Stelle sicher, dass alle Sensoren korrekt verbunden sind.
        </p>
      </div>

    </section>

    <!-- FAQ -->
    <section class="max-w-3xl mx-auto px-4 pb-20">
      <h2 class="text-3xl font-semibold mb-8">
        Häufig gestellte Fragen
      </h2>

      <div class="space-y-4">
        <div
          v-for="(q, index) in filteredFaq"
          :key="index"
          class="bg-white rounded-xl shadow-sm"
        >
          <button
            @click="toggle(index)"
            class="w-full flex justify-between items-center px-6 py-5 text-left"
          >
            <span class="font-medium text-base md:text-lg">
              {{ q.question }}
            </span>

            <span
              class="transition-transform"
              :class="{ 'rotate-180': active === index }"
            >
              ⌄
            </span>
          </button>

          <transition name="fade">
            <div
              v-if="active === index"
              class="px-6 pb-5 text-gray-600 text-base leading-relaxed"
            >
              {{ q.answer }}
            </div>
          </transition>
        </div>
      </div>
    </section>
  </div>
</template>

<style>
.fade-enter-active,
.fade-leave-active {
  transition: all 0.25s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
  transform: translateY(-5px);
}
</style>
```
