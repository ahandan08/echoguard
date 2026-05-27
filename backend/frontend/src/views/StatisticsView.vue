<template>
  <section class="page-shell page-shell-narrow">
    <header class="page-header">
      <div>
        <p class="page-kicker">History</p>
        <h1 class="page-title">Historische Statistiken</h1>
        <p class="page-subtitle">Dieser Bereich ist im aktuellen Projektstand noch nicht verfuegbar.</p>
      </div>
    </header>

    <section class="unfinished-panel">
      <div class="unfinished-panel__mark" aria-hidden="true">
        <span></span>
      </div>

      <div>
        <p class="section-label">Status</p>
        <h2>Unfertig</h2>
        <p>
          Die Statistikseite ist noch nicht umgesetzt, da Schindler Oliver nicht daran gearbeitet hat.
        </p>
      </div>
    </section>
  </section>
</template>

<style scoped>
.unfinished-panel {
  min-height: 360px;
  padding: 34px;
  display: grid;
  grid-template-columns: 150px 1fr;
  align-items: center;
  gap: 32px;
  border: 1px solid var(--eg-line);
  border-radius: var(--eg-radius);
  background: rgba(251, 252, 248, 0.94);
  box-shadow: var(--eg-shadow);
}

.unfinished-panel__mark {
  width: 138px;
  height: 138px;
  display: grid;
  place-items: center;
  border: 1px solid rgba(186, 118, 33, 0.24);
  border-radius: 999px;
  background: rgba(186, 118, 33, 0.08);
}

.unfinished-panel__mark span {
  width: 54px;
  height: 54px;
  border-radius: 999px;
  background: var(--eg-amber);
  box-shadow: 0 0 0 14px rgba(186, 118, 33, 0.12);
}

.unfinished-panel h2 {
  margin-top: 9px;
  color: var(--eg-ink);
  font-size: clamp(2rem, 4vw, 3.15rem);
  font-weight: 700;
  line-height: 1;
}

.unfinished-panel p:not(.section-label) {
  max-width: 560px;
  margin-top: 14px;
  color: var(--eg-muted);
  font-size: 1rem;
  font-weight: 600;
}

@media (max-width: 640px) {
  .unfinished-panel {
    grid-template-columns: 1fr;
  }

  .unfinished-panel__mark {
    width: 108px;
    height: 108px;
  }
}
</style>
