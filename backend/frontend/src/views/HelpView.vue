<script setup lang="ts">
import { ref } from "vue";

interface FAQItem {
  question: string;
  answer: string;
  isOpen: boolean;
}

const faqs = ref<FAQItem[]>([
  {
    question: "Was ist EchoGuard?",
    answer: "EchoGuard ist ein Monitoring-System zur Echtzeit-Laermanalyse. Es erfasst Schalldruckpegel, bewertet Statusstufen und stellt Warnungen direkt im Leitstand dar.",
    isOpen: false,
  },
  {
    question: "Werden Gespraeche oder Audioaufnahmen gespeichert?",
    answer: "Nein. EchoGuard arbeitet mit abstrakten Dezibelwerten. Roh-Audio, Gespraeche oder personenbezogene Toninhalte werden nicht aufgezeichnet, uebertragen oder gespeichert.",
    isOpen: false,
  },
  {
    question: "Wie sind die Statusstufen definiert?",
    answer: "Ruhig liegt unter 60 dB, Erhoeht zwischen 60 und 80 dB und Kritisch ab 80 dB. Diese Grenzen werden konsistent fuer Dashboard, Warnungen und Statistiken verwendet.",
    isOpen: false,
  },
  {
    question: "Wie schnell aktualisiert sich das Frontend?",
    answer: "Messdaten werden ueber eine geteilte WebSocket-Verbindung empfangen. Bei Unterbrechungen verbindet sich der Client automatisch erneut und nutzt kurze Timeouts fuer API-Abfragen.",
    isOpen: false,
  },
]);

const toggleFaq = (index: number) => {
  const item = faqs.value[index];
  if (item) item.isOpen = !item.isOpen;
};
</script>

<template>
  <section class="page-shell page-shell-narrow">
    <header class="page-header">
      <div>
        <p class="page-kicker">Support Desk</p>
        <h1 class="page-title">Hilfe &amp; Dokumentation</h1>
        <p class="page-subtitle">Kurze Antworten fuer Betrieb, Datenschutz und technische Einordnung.</p>
      </div>
    </header>

    <section class="faq-list">
      <article v-for="(faq, idx) in faqs" :key="faq.question" class="faq-item">
        <button type="button" class="faq-item__button" @click="toggleFaq(idx)">
          <span>{{ faq.question }}</span>
          <svg :class="['faq-item__icon', { 'faq-item__icon--open': faq.isOpen }]" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
            <path d="M19 9l-7 7-7-7" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" />
          </svg>
        </button>

        <p v-show="faq.isOpen" class="faq-item__answer">{{ faq.answer }}</p>
      </article>
    </section>

    <section class="support-panel">
      <div>
        <p class="section-label">Kontakt</p>
        <h2>Technische Rueckfragen</h2>
        <p>Fuer Kalibrierung, Backend-Verbindung oder Messdaten bitte direkt das Projektteam kontaktieren.</p>
      </div>
      <div class="support-panel__actions">
        <a href="mailto:echoguard@support.com">Support kontaktieren</a>
        <router-link to="/datenschutz">Datenschutz</router-link>
      </div>
    </section>
  </section>
</template>

<style scoped>
.faq-list {
  display: grid;
  gap: 10px;
}

.faq-item {
  border: 1px solid var(--eg-line);
  border-radius: var(--eg-radius);
  background: rgba(251, 252, 248, 0.9);
  box-shadow: var(--eg-shadow-soft);
  overflow: hidden;
}

.faq-item__button {
  width: 100%;
  min-height: 58px;
  padding: 0 18px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  color: var(--eg-ink);
  font-weight: 700;
  text-align: left;
}

.faq-item__icon {
  width: 18px;
  height: 18px;
  color: var(--eg-muted);
  transition: transform 160ms ease;
  flex: 0 0 auto;
}

.faq-item__icon--open {
  transform: rotate(180deg);
}

.faq-item__answer {
  padding: 0 18px 18px;
  color: var(--eg-muted);
  font-size: 0.93rem;
}

.support-panel {
  margin-top: 22px;
  padding: 22px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 22px;
  border: 1px solid rgba(23, 32, 29, 0.16);
  border-radius: var(--eg-radius);
  background: #17201d;
  color: white;
  box-shadow: var(--eg-shadow);
}

.support-panel h2 {
  margin-top: 8px;
  font-size: 1.25rem;
  font-weight: 700;
}

.support-panel p {
  margin-top: 8px;
  color: rgba(255, 255, 255, 0.72);
}

.support-panel__actions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  flex: 0 0 auto;
}

.support-panel__actions a {
  min-height: 36px;
  display: inline-flex;
  align-items: center;
  padding: 0 12px;
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 7px;
  color: white;
  text-decoration: none;
  font-size: 0.82rem;
  font-weight: 700;
}

.support-panel__actions a:first-child {
  background: var(--eg-green);
  border-color: var(--eg-green);
}

@media (max-width: 700px) {
  .support-panel {
    align-items: flex-start;
    flex-direction: column;
  }
}
</style>
