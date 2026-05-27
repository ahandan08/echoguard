<template>
  <footer class="site-footer">
    <div class="site-footer__inner">
      <div>
        <p class="site-footer__label">EchoGuard</p>
        <p class="site-footer__copy">Laermmonitoring fuer Schul- und Projektraeume.</p>
      </div>

      <nav class="site-footer__links" aria-label="Rechtliches und Support">
        <router-link to="/impressum">Impressum</router-link>
        <router-link to="/datenschutz">Datenschutz</router-link>
        <router-link to="/help">Hilfe</router-link>
        <a href="https://github.com/CxYeat/echoguard" target="_blank" rel="noopener">GitHub</a>
      </nav>

      <p class="site-footer__year">&copy; {{ new Date().getFullYear() }}</p>
    </div>
  </footer>
</template>

<style scoped>
.site-footer {
  border-top: 1px solid rgba(23, 32, 29, 0.1);
  background: rgba(247, 249, 244, 0.72);
}

.site-footer__inner {
  width: 100%;
  max-width: 1180px;
  min-height: 84px;
  margin: 0 auto;
  padding: 18px 20px;
  display: grid;
  grid-template-columns: 1fr auto auto;
  align-items: center;
  gap: 22px;
}

.site-footer__label {
  color: var(--eg-ink);
  font-weight: 700;
}

.site-footer__copy,
.site-footer__year {
  color: var(--eg-muted);
  font-size: 0.82rem;
}

.site-footer__links {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: 14px;
}

.site-footer__links a {
  color: var(--eg-muted);
  text-decoration: none;
  font-size: 0.82rem;
  font-weight: 700;
  transition: color 160ms ease;
}

.site-footer__links a:hover {
  color: var(--eg-green-dark);
}

.site-footer__year {
  font-family: "IBM Plex Mono", monospace;
  font-weight: 700;
}

@media (max-width: 720px) {
  .site-footer__inner {
    grid-template-columns: 1fr;
    align-items: start;
  }

  .site-footer__links {
    justify-content: start;
  }
}
</style>
