<script setup lang="ts">
  defineProps<{}>()

  import { ref, computed } from 'vue'

/* SIMPLE ICONS (Heroicons style inline) */
const BookIcon = {
  template: `<svg fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
    <path d="M12 6v12M6 6h12" />
  </svg>`
}

const WarningIcon = {
  template: `<svg fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
    <path d="M12 9v4m0 4h.01M10.29 3.86l-7.4 12.8A1 1 0 004 18h16a1 1 0 00.87-1.5l-7.4-12.8a1 1 0 00-1.74 0z"/>
  </svg>`
}

const ChartIcon = {
  template: `<svg fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
    <path d="M3 3v18h18M9 17V9m4 8V5m4 12v-6"/>
  </svg>`
}

const PlayIcon = {
  template: `<svg fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
    <path d="M5 3l14 9-14 9V3z"/>
  </svg>`
}

const search = ref('')
const active = ref(null)

const cards = [
  {
    title: 'Anleitung',
    desc: 'Schritt-für-Schritt Hilfe zur Nutzung',
    icon: BookIcon
  },
  {
    title: 'Gerät funktioniert nicht',
    desc: 'Fehlerbehebung für dein Gerät',
    icon: WarningIcon
  },
  {
    title: 'Messwerte unplausibel',
    desc: 'Probleme mit Daten verstehen',
    icon: ChartIcon
  },
  {
    title: 'Messungen starten nicht',
    desc: 'Startprobleme beheben',
    icon: PlayIcon
  }
]

const faq = [
  {
    question: 'Wo kann ich das Gerät verwenden?',
    answer: 'Du kannst es in Innenräumen und unter normalen Bedingungen nutzen.'
  },
  {
    question: 'Warum startet meine Messung nicht?',
    answer: 'Überprüfe Stromversorgung und Verbindung.'
  },
  {
    question: 'Wie interpretiere ich die Werte?',
    answer: 'Die Werte hängen von Umgebung und Sensor ab.'
  }
]

const toggle = (i) => {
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
        :key="item.title"
        class="bg-white rounded-2xl p-6 shadow-md hover:shadow-xl transition duration-200 cursor-pointer group"
      >
        <div
          class="w-12 h-12 flex items-center justify-center rounded-full bg-green-100 text-green-600 mb-4 group-hover:scale-110 transition"
        >
          <!-- Icon -->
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

    <!-- FAQ -->
    <section class="max-w-3xl mx-auto px-4 py-12">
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
            class="w-full flex justify-between items-center px-5 py-4 text-left"
          >
            <span class="font-medium">
              {{ q.question }}
            </span>

            <svg
              class="w-5 h-5 transition-transform"
              :class="{ 'rotate-180': active === index }"
              fill="none"
              stroke="currentColor"
              stroke-width="2"
              viewBox="0 0 24 24"
            >
              <path stroke-linecap="round" stroke-linejoin="round" d="M19 9l-7 7-7-7" />
            </svg>
          </button>

          <transition name="fade">
            <div
              v-if="active === index"
              class="px-5 pb-4 text-gray-600 text-sm"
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
  transition: all 0.2s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
  transform: translateY(-5px);
}
</style>
```
