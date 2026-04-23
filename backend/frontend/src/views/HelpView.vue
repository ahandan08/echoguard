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

/* CARDS mit IDs */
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

/* FAQ bleibt gleich */
const faq = [
  {
    question: 'Wo kann ich das Gerät verwenden?',
    answer: 'Du kannst es in Innenräumen nutzen.'
  },
  {
    question: 'Warum startet meine Messung nicht?',
    answer: 'Überprüfe Stromversorgung und Verbindung.'
  }
]

/* Scroll Funktion */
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

const toggle = (i: number) => {
  active.value = active.value === i ? null : i
}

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
    <section class="bg-green-600 text-white py-16 px-4 text-center">
      <h1 class="text-3xl md:text-4xl font-semibold mb-6">
        Wobei benötigst du Hilfe?
      </h1>

      <input
        v-model="search"
        type="text"
        placeholder="Nach Antworten suchen..."
        class="w-full max-w-md px-5 py-3 rounded-full text-gray-800 outline-none shadow-md"
      />
    </section>

    <!-- CARDS -->
    <section class="max-w-5xl mx-auto px-4 -mt-10 grid gap-6 sm:grid-cols-2">
      <div
        v-for="item in filteredCards"
        :key="item.id"
        @click="handleCardClick(item.id)"
        class="bg-white rounded-2xl p-6 shadow-md hover:shadow-xl hover:-translate-y-1 transition cursor-pointer group"
      >
        <div class="w-12 h-12 flex items-center justify-center rounded-full bg-green-100 text-green-600 mb-4 group-hover:scale-110 transition">
          <component :is="item.icon" class="w-6 h-6" />
        </div>

        <h3 class="font-semibold text-lg mb-1">
          {{ item.title }}
        </h3>
        <p class="text-gray-500 text-sm">
          {{ item.desc }}
        </p>
      </div>
    </section>

    <!-- CONTENT SECTIONS -->
    <section class="max-w-3xl mx-auto px-4 py-16 space-y-12">

      <!-- Anleitung -->
      <div
        id="anleitung"
        :class="sectionClass('anleitung')"
      >
        <h2 class="text-xl font-semibold mb-3">Anleitung</h2>
        <p>Hier steht deine Schritt-für-Schritt Anleitung...</p>
      </div>

      <!-- Gerät -->
      <div
        id="geraet"
        :class="sectionClass('geraet')"
      >
        <h2 class="text-xl font-semibold mb-3">Gerät funktioniert nicht</h2>
        <p>Checke Strom, Verbindung und Neustart...</p>
      </div>

      <!-- Messwerte -->
      <div
        id="messwerte"
        :class="sectionClass('messwerte')"
      >
        <h2 class="text-xl font-semibold mb-3">Messwerte unplausibel</h2>
        <p>Kalibrierung prüfen und Umgebung beachten...</p>
      </div>

      <!-- Messung -->
      <div
        id="messung"
        :class="sectionClass('messung')"
      >
        <h2 class="text-xl font-semibold mb-3">Messungen starten nicht</h2>
        <p>Sensor prüfen und App neu starten...</p>
      </div>

    </section>

    <!-- FAQ -->
    <section class="max-w-3xl mx-auto px-4 pb-16">
      <h2 class="text-2xl font-semibold mb-6">
        Häufig gestellte Fragen
      </h2>

      <div class="space-y-3">
        <div
          v-for="(q, index) in filteredFaq"
          :key="index"
          class="bg-white rounded-xl shadow-sm"
        >
          <button
            @click="toggle(index)"
            class="w-full flex justify-between items-center px-5 py-4"
          >
            <span>{{ q.question }}</span>

            <span :class="{ 'rotate-180': active === index }">⌄</span>
          </button>

          <transition name="fade">
            <div v-if="active === index" class="px-5 pb-4 text-gray-600">
              {{ q.answer }}
            </div>
          </transition>
        </div>
      </div>
    </section>
  </div>
</template>

<script lang="ts">
export default {
  methods: {
    sectionClass(id: string) {
      return [
        'p-6 rounded-xl transition',
        this.highlighted === id
          ? 'bg-green-100 ring-2 ring-green-400'
          : 'bg-white'
      ]
    }
  }
}
</script>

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
