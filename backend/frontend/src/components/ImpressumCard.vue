<template>
  <article class="contact-card">
    <section class="contact-card__hero">
      <p class="section-label">Projekttraeger</p>
      <h2>EchoGuard Team</h2>
      <p>Wexstraße 19-23<br />1200 Wien, Österreich</p>
    </section>

    <section class="contact-grid">
      <div>
        <p class="contact-label">Telefon</p>
        <a href="tel:+43123456789">01234 / 56789</a>
      </div>
      <div>
        <p class="contact-label">E-Mail</p>
        <a href="mailto:echoguard@support.com">echoguard@support.com</a>
      </div>
      <div>
        <p class="contact-label">Projekt</p>
        <span>Schulprojekt fuer Echtzeit-Laermmonitoring</span>
      </div>
      <div>
        <p class="contact-label">Standort</p>
        <span>Wien, Österreich</span>
      </div>
    </section>

    <footer class="contact-card__footer">
      <span>Support &amp; Hilfe</span>
      <router-link to="/help">Zur Hilfe</router-link>
    </footer>
  </article>
</template>

<style scoped>
.contact-card {
  border: 1px solid var(--eg-line);
  border-radius: var(--eg-radius);
  background: rgba(251, 252, 248, 0.94);
  box-shadow: var(--eg-shadow-soft);
  overflow: hidden;
}

.contact-card__hero {
  padding: 24px;
  border-bottom: 1px solid var(--eg-line);
  background: linear-gradient(90deg, rgba(23, 32, 29, 0.06), rgba(31, 138, 89, 0.08));
}

.contact-card__hero h2 {
  margin-top: 8px;
  color: var(--eg-ink);
  font-size: 1.35rem;
  font-weight: 700;
}

.contact-card__hero p:last-child {
  margin-top: 10px;
  color: var(--eg-muted);
  font-weight: 600;
}

.contact-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.contact-grid > div {
  min-height: 108px;
  padding: 20px 24px;
  border-right: 1px solid rgba(23, 32, 29, 0.07);
  border-bottom: 1px solid rgba(23, 32, 29, 0.07);
}

.contact-grid > div:nth-child(2n) {
  border-right: 0;
}

.contact-label {
  color: var(--eg-soft);
  font-family: "IBM Plex Mono", monospace;
  font-size: 0.68rem;
  font-weight: 700;
  letter-spacing: 0.12em;
  text-transform: uppercase;
}

.contact-grid a,
.contact-grid span {
  display: inline-block;
  margin-top: 10px;
  color: var(--eg-ink);
  text-decoration: none;
  font-weight: 700;
}

.contact-grid a:hover {
  color: var(--eg-green-dark);
}

.contact-card__footer {
  padding: 18px 24px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  color: var(--eg-muted);
  font-size: 0.86rem;
  font-weight: 700;
}

.contact-card__footer a {
  color: var(--eg-green-dark);
  text-decoration: none;
}

@media (max-width: 620px) {
  .contact-grid {
    grid-template-columns: 1fr;
  }

  .contact-grid > div,
  .contact-grid > div:nth-child(2n) {
    border-right: 0;
  }
}
</style>
