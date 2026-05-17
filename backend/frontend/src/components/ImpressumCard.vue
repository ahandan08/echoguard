<template>
  <div class="impressum-card">
    <header class="impressum-header">
      <div class="status-badge">Informationen</div>
      <p class="lead">Details über die Ersteller des Projekts <strong class="brand-text">EchoGuard</strong>.</p>
    </header>

    <div class="content-grid">
      <section class="info-section">
        <h2>Projekt-Team</h2>
        <div class="data-item">
          <p>EchoGuard Team</p>
          <p>Wexstraße 19-23</p>
          <p>1200 Wien, Österreich</p>
        </div>
      </section>

      <section class="info-section">
        <h2>Kontakt</h2>
        <div class="contact-list">
          <div class="contact-item">
            <span class="label">Tel:</span>
            <a href="tel:+43123456789" class="contact-link">01234 / 56789</a>
          </div>
          <div class="contact-item">
            <span class="label">Mail:</span>
            <a href="mailto:echoguard@support.com" class="contact-link">echoguard@support.com</a>
          </div>
        </div>
      </section>
    </div>

    <section class="info-section help-box">
      <h2>Support & Hilfe</h2>
      <p>
        Du hast Fragen zu EchoGuard oder benötigst Hilfe bei der Nutzung? 
        Besuche gerne unsere <router-link to="/help" class="help-link">Help-Seite</router-link> 
        oder wende dich direkt per Mail an unseren Support.
      </p>
    </section>

    <footer class="impressum-footer">
      <p>© EchoGuard Projekt - Alle Inhalte unterliegen dem Urheberrecht.</p>
    </footer>
  </div>
</template>

<script setup lang="ts">
</script>

<style scoped>
.impressum-card {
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

.content-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 30px;
  margin-bottom: 30px;
  border-bottom: 1px solid #f3f4f6;
  padding-bottom: 30px;
}

.info-section h2 {
  font-size: 14px;
  text-transform: uppercase;
  letter-spacing: 1px;
  color: #196D25;
  margin-bottom: 15px;
  font-weight: 700;
}

.info-section p {
  margin: 4px 0;
  color: #4b5563;
}

.contact-item {
  color: #4b5563;
}
.contact-item .label {
  font-weight: 600;
  margin-right: 8px;
}
.contact-link {
  color: #4b5563 !important; 
  font-weight: normal;
  transition: all 0.2s;
}
.contact-link:hover {
  color: #196D25 !important;
  background-color: #f0f7db;
  border-radius: 4px;
  padding: 0 4px;
}

.help-box {
  background: #f9fafb;
  padding: 20px;
  border-radius: 12px;
  font-size: 14px;
  color: #6b7280;
  border-left: 4px solid #B3DA49;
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

.impressum-footer {
  margin-top: 40px;
  text-align: center;
  font-size: 13px;
  color: #9ca3af;
  border-top: 1px solid #f3f4f6;
  padding-top: 20px;
}

@media (max-width: 600px) {
  .content-grid {
    grid-template-columns: 1fr;
    gap: 20px;
  }
  .impressum-card {
    padding: 25px;
  }
}
</style>