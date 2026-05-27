<template>
  <header class="site-header">
    <div class="site-header__inner">
      <router-link to="/" class="brand-link" aria-label="EchoGuard Dashboard">
        <span class="brand-mark">
          <img src="/src/assets/logo.png" alt="" />
        </span>
        <span>
          <span class="brand-title">EchoGuard</span>
          <span class="brand-subtitle">Noise Operations</span>
        </span>
      </router-link>

      <nav class="primary-nav" aria-label="Hauptnavigation">
        <router-link
          v-for="item in navigation"
          :key="item.name"
          :to="item.href"
          class="primary-nav__item"
          active-class="primary-nav__item--active"
        >
          <span class="primary-nav__code">{{ item.code }}</span>
          <span>{{ item.name }}</span>
        </router-link>
      </nav>
    </div>
  </header>
</template>

<script setup lang="ts">
const navigation = [
  { code: '01', name: 'Dashboard', href: '/' },
  { code: '02', name: 'Statistiken', href: '/statistics' },
  { code: '03', name: 'Warnungen', href: '/alerts' },
  { code: '04', name: 'Hilfe', href: '/help' },
]
</script>

<style scoped>
.site-header {
  position: sticky;
  top: 0;
  z-index: 50;
  border-bottom: 1px solid rgba(23, 32, 29, 0.1);
  background: rgba(247, 249, 244, 0.88);
  backdrop-filter: blur(18px);
}

.site-header__inner {
  width: 100%;
  max-width: 1180px;
  min-height: 68px;
  margin: 0 auto;
  padding: 0 20px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 22px;
}

.brand-link {
  display: inline-flex;
  align-items: center;
  gap: 12px;
  color: var(--eg-ink);
  text-decoration: none;
  flex: 0 0 auto;
}

.brand-mark {
  width: 38px;
  height: 38px;
  display: grid;
  place-items: center;
  border: 1px solid rgba(23, 32, 29, 0.12);
  border-radius: 8px;
  background: #fffefa;
  box-shadow: inset 0 0 0 3px rgba(31, 138, 89, 0.08);
}

.brand-mark img {
  width: 25px;
  height: 25px;
  object-fit: contain;
}

.brand-title,
.brand-subtitle {
  display: block;
  line-height: 1.05;
}

.brand-title {
  font-size: 1.02rem;
  font-weight: 700;
  letter-spacing: 0;
}

.brand-subtitle {
  margin-top: 4px;
  color: var(--eg-muted);
  font-family: "IBM Plex Mono", monospace;
  font-size: 0.66rem;
  font-weight: 700;
  letter-spacing: 0.11em;
  text-transform: uppercase;
}

.primary-nav {
  display: flex;
  align-items: center;
  gap: 4px;
  min-width: 0;
  overflow-x: auto;
  scrollbar-width: none;
}

.primary-nav::-webkit-scrollbar {
  display: none;
}

.primary-nav__item {
  min-height: 38px;
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 0 12px;
  border: 1px solid transparent;
  border-radius: 7px;
  color: var(--eg-muted);
  text-decoration: none;
  font-size: 0.86rem;
  font-weight: 700;
  white-space: nowrap;
  transition: color 160ms ease, border-color 160ms ease, background 160ms ease;
}

.primary-nav__item:hover,
.primary-nav__item--active {
  border-color: rgba(31, 138, 89, 0.2);
  background: rgba(255, 255, 255, 0.64);
  color: var(--eg-ink);
}

.primary-nav__item--active .primary-nav__code {
  color: var(--eg-green-dark);
}

.primary-nav__code {
  color: var(--eg-soft);
  font-family: "IBM Plex Mono", monospace;
  font-size: 0.67rem;
}

@media (max-width: 760px) {
  .site-header__inner {
    min-height: 92px;
    align-items: stretch;
    flex-direction: column;
    justify-content: center;
    gap: 10px;
  }

  .primary-nav {
    margin: 0 -14px;
    padding: 0 14px 2px;
  }
}
</style>
