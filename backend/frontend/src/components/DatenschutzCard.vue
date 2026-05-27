<template>
  <article class="legal-card">
    <div class="legal-card__summary">
      <p class="section-label">Schulprojekt-Hinweis</p>
      <p>
        EchoGuard verarbeitet keine Audioinhalte, sondern ausschliesslich abstrakte Messwerte zur Anzeige im
        Dashboard.
      </p>
    </div>

    <div class="legal-card__sections">
      <section>
        <h2>1. Allgemeine Informationen</h2>
        <p>
          Der Schutz von Daten hat bei diesem Schulprojekt einen hohen Stellenwert. Im Rahmen dieses Webauftritts
          werden so wenige Daten wie moeglich erhoben.
        </p>
      </section>

      <section>
        <h2>2. Datenverarbeitung und ML-Laermanalyse</h2>
        <p>
          Die Messstation erfasst den aktuellen Schalldruckpegel der Umgebung. Die erhobenen Werte werden mittels
          Machine-Learning-Algorithmen analysiert, um Muster zu erkennen und automatische Laermanalysen im Dashboard
          darzustellen.
        </p>
        <div class="legal-note">
          Es werden zu keinem Zeitpunkt Audioaufnahmen, Gespraeche oder personenbezogene Tondaten aufgezeichnet,
          gestreamt oder gespeichert. Die Analyse verarbeitet ausschliesslich anonyme Pegeldaten.
        </div>
      </section>

      <section>
        <h2>3. Live-Monitor und Statistiken</h2>
        <p>
          Die verarbeiteten Daten dienen der grafischen Darstellung auf der Plattform. Statistiken und Diagramme sind
          anonymisiert und lassen keine Rueckschluesse auf einzelne Personen oder konkrete Gespraeche zu.
        </p>
      </section>

      <section>
        <h2>4. Deine Rechte (DSGVO Österreich)</h2>
        <p>
          Bei Fragen zu Messwerten, ML-Analysen oder zur Website kannst du dich jederzeit an das Projekt-Team wenden.
          Grundsaetzlich bestehen Rechte auf Auskunft, Berichtigung, Loeschung und Einschraenkung.
        </p>
      </section>
    </div>

    <footer class="legal-card__footer">
      <span>Fragen zur Datensicherheit?</span>
      <router-link to="/help">Zur Hilfe</router-link>
    </footer>
  </article>
</template>

<style scoped>
.legal-card {
  border: 1px solid var(--eg-line);
  border-radius: var(--eg-radius);
  background: rgba(251, 252, 248, 0.94);
  box-shadow: var(--eg-shadow-soft);
  overflow: hidden;
}

.legal-card__summary {
  padding: 22px;
  border-bottom: 1px solid var(--eg-line);
  background: linear-gradient(90deg, rgba(31, 138, 89, 0.1), rgba(49, 94, 115, 0.06));
}

.legal-card__summary p:last-child {
  margin-top: 8px;
  color: var(--eg-ink);
  font-weight: 700;
}

.legal-card__sections {
  display: grid;
  gap: 0;
}

.legal-card__sections section {
  padding: 22px;
  border-bottom: 1px solid rgba(23, 32, 29, 0.07);
}

.legal-card h2 {
  color: var(--eg-ink);
  font-size: 0.92rem;
  font-weight: 700;
}

.legal-card p {
  margin-top: 9px;
  color: var(--eg-muted);
  font-size: 0.93rem;
}

.legal-note {
  margin-top: 14px;
  padding: 14px;
  border-left: 3px solid var(--eg-green);
  border-radius: 0 7px 7px 0;
  background: rgba(31, 138, 89, 0.08);
  color: var(--eg-green-dark);
  font-size: 0.88rem;
  font-weight: 700;
}

.legal-card__footer {
  padding: 18px 22px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  color: var(--eg-muted);
  font-size: 0.86rem;
  font-weight: 700;
}

.legal-card__footer a {
  color: var(--eg-green-dark);
  text-decoration: none;
}
</style>
