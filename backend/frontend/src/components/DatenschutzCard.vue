<template>
  <div class="privacy-card">
    <header class="privacy-header">
      <div class="status-badge">Schulprojekt-Hinweis</div>
      <p class="lead">Informationen darüber, wie <strong class="brand-text">EchoGuard</strong> mit Daten umgeht.</p>
    </header>

    <div class="privacy-content">
      
      <section class="privacy-section">
        <h2>1. Allgemeine Informationen</h2>
        <p>
          Der Schutz von Daten hat bei diesem Schulprojekt einen hohen Stellenwert. Da es sich um eine reine Bildungsarbeit handelt, werden im Rahmen dieses Webauftritts so wenige Daten wie möglich erhoben.
        </p>
      </section>

      <section class="privacy-section">
        <h2>2. Datenverarbeitung und ML-Lärmanalyse</h2>
        <p>
          Unsere Messstation erfasst den aktuellen Schalldruckpegel der Umgebung für reine Live-Messungen. Die erhobenen Werte werden mittels Machine-Learning-Algorithmen (ML) analysiert, um Muster zu erkennen und automatische Lärmanalysen in Form von Statistiken auf dem Dashboard anzuzeigen.
        </p>
        <div class="important-note">
          <span class="note-title">Wichtig:</span> Es werden zu keinem Zeitpunkt Audioaufnahmen, Gespräche oder sonstige personenbezogene Tondaten aufgezeichnet, gestreamt oder gespeichert. Die ML-Analyse verarbeitet ausschließlich anonyme Pegeldaten.
        </div>
      </section>

      <section class="privacy-section">
        <h2>3. Live-Monitor und Statistiken</h2>
        <p>
          Die im System verarbeiteten Daten dienen ausschließlich der grafischen Darstellung auf unserer Plattform. Die gezeigten Statistiken und Diagramme sind vollständig anonymisiert und lassen keinerlei Rückschlüsse auf einzelne Personen oder konkrete Gespräche zu.
        </p>
      </section>

      <section class="privacy-section">
        <h2>4. Deine Rechte (DSGVO Österreich)</h2>
        <p>
          Da es sich um ein Schulprojekt handelt, kannst du dich bei Fragen zu den angezeigten Messwerten, den ML-Analysen oder zur Website jederzeit an das Projekt-Team wenden. Dir stehen grundsätzlich die Rechte auf Auskunft, Berichtigung, Löschung und Einschränkung zu.
        </p>
      </section>

    </div>

    <section class="info-section help-box">
      <h2>Fragen zur Datensicherheit?</h2>
      <p>
        Wenn Sie nähere Informationen zum Schutz der Privatsphäre oder der Anonymisierung der Messdaten benötigen, besuchen Sie unsere 
        <router-link to="/help" class="help-link">Help-Seite</router-link> oder wenden Sie sich direkt an unser Projekt-Team.
      </p>
    </section>

    <footer class="privacy-footer">
      <p>© EchoGuard Projekt - Erstellt nach bestem Wissen für Bildungszwecke.</p>
    </footer>
  </div>
</template>

<script setup lang="ts">

</script>

<style scoped>
.privacy-card {
  width: 100%;
  background: #ffffff;
  padding: 40px;
  border-radius: 16px;
  box-shadow: 0 10px 30px rgba(25, 109, 37, 0.05);
  border-top: 5px solid #49982F;
  box-sizing: border-box;
}

.status-badge {
  display: inline-block;
  background: #f0f7db;
  color: #196D25;
  font-size: 12px;
  font-weight: 700;
  padding: 4px 12px;
  border-radius: 20px;
  margin-bottom: 12px;
  text-transform: uppercase;
  border: 1px solid #B3DA49;
}

.brand-text {
  color: #196D25;
}

.lead {
  color: #6b7280;
  font-size: 16px;
  margin-bottom: 30px;
}

.privacy-content {
  margin-bottom: 30px;
}

.privacy-section {
  margin-bottom: 24px;
}

.privacy-section h2 {
  font-size: 15px;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  color: #196D25;
  margin-bottom: 10px;
  font-weight: 700;
}

.privacy-section p {
  font-size: 14px;
  line-height: 1.6;
  color: #4b5563;
  margin: 0;
}

.important-note {
  background-color: #f0f7db;
  border-left: 4px solid #49982F;
  padding: 12px 16px;
  border-radius: 0 8px 8px 0;
  margin-top: 12px;
  font-size: 14px;
  color: #196D25;
  line-height: 1.5;
}

.note-title {
  font-weight: 700;
  margin-right: 4px;
}

.help-box {
  background: #f9fafb;
  padding: 20px;
  border-radius: 12px;
  font-size: 14px;
  color: #6b7280;
  border-left: 4px solid #B3DA49;
}

.help-box h2 {
  font-size: 14px;
  text-transform: uppercase;
  letter-spacing: 1px;
  color: #196D25;
  margin-bottom: 10px;
  font-weight: 700;
}

.help-box p {
  margin: 0;
  line-height: 1.5;
}

.help-link {
  color: #49982F;
  font-weight: 700;
  text-decoration: underline !important;
  transition: all 0.2s;
}

.help-link:hover {
  color: #196D25;
  background-color: #f0f7db;
  border-radius: 4px;
  padding: 0 4px;
}

.privacy-footer {
  margin-top: 40px;
  text-align: center;
  font-size: 13px;
  color: #9ca3af;
  border-top: 1px solid #f3f4f6;
  padding-top: 20px;
}

@media (max-width: 600px) {
  .privacy-card {
    padding: 25px;
  }
}
</style>