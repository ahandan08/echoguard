<template>
  <header class="site-header">
    <div class="site-header__inner">
      <router-link to="/" class="brand-link" aria-label="EchoGuard Dashboard">
        <span class="brand-mark">
          <img src="/src/assets/logo.png" alt="EchoGuard" />
        </span>
        <span class="brand-title">EchoGuard</span>
      </router-link>

      <nav class="primary-nav" aria-label="Hauptnavigation">
        <router-link
          v-for="item in navigation"
          :key="item.name"
          :to="item.href"
          class="primary-nav__item"
          active-class="primary-nav__item--active"
        >
          <span>{{ item.name }}</span>
        </router-link>
      </nav>
    </div>
  </header>
</template>

<script setup lang="ts">
const navigation = [
  { name: 'Dashboard', href: '/' },
  { name: 'Statistiken', href: '/statistics' },
  { name: 'Warnungen', href: '/alerts' },
  { name: 'Hilfe', href: '/help' },
]
</script>

<style scoped>
.site-header {
  position: sticky;
  top: 0;
  z-index: 50;
  border-bottom: 1px solid rgba(23, 32, 29, 0.06);
  background: rgba(247, 249, 244, 0.8);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
}

.site-header__inner {
  width: 100%;
  max-width: 1180px;
  min-height: 64px;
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
  transition: opacity 150ms ease;
}

.brand-link:hover {
  opacity: 0.9;
}

.brand-mark {
  width: 36px;
  height: 36px;
  display: grid;
  place-items: center;
  border: 1px solid rgba(23, 32, 29, 0.08);
  border-radius: 8px;
  background: #ffffff;
  box-shadow: 0 2px 8px rgba(31, 138, 89, 0.06);
}

.brand-mark img {
  width: 22px;
  height: 22px;
  object-fit: contain;
}

.brand-title {
  font-size: 1.15rem;
  font-weight: 700;
  letter-spacing: -0.01em;
  background: linear-gradient(135deg, var(--eg-ink) 40%, var(--eg-green-dark) 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

.primary-nav {
  display: flex;
  align-items: center;
  gap: 6px;
  min-width: 0;
  overflow-x: auto;
  scrollbar-width: none;
}

.primary-nav::-webkit-scrollbar {
  display: none;
}

.primary-nav__item {
  min-height: 36px;
  display: inline-flex;
  align-items: center;
  padding: 0 16px;
  border-radius: 6px;
  color: var(--eg-muted);
  text-decoration: none;
  font-size: 0.88rem;
  font-weight: 600;
  white-space: nowrap;
  transition: all 180ms cubic-bezier(0.25, 0.8, 0.25, 1);
}

.primary-nav__item:hover {
  color: var(--eg-ink);
  background: rgba(23, 32, 29, 0.04);
}

.primary-nav__item--active {
  background: var(--eg-green);
  color: #ffffff !important;
  box-shadow: 0 4px 12px rgba(31, 138, 89, 0.2);
}

@media (max-width: 760px) {
  .site-header__inner {
    min-height: 84px;
    align-items: center;
    flex-direction: column;
    justify-content: center;
    gap: 8px;
    padding: 12px 20px;
  }

  .primary-nav {
    margin: 0 -14px;
    padding: 0 14px 2px;
  }
}
</style>
