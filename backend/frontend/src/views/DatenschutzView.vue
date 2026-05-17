<template>
  <div class="privacy-page-wrapper">
    <div class="privacy-container">
      
      <h1 class="monitor-title">Datenschutz</h1>
      
      <PrivacyCard />
      
    </div>
  </div>
</template>

<script setup lang="ts">
import PrivacyCard from '@/components/DatenschutzCard.vue'
</script>

<style scoped>
.privacy-page-wrapper {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 40px 20px;
  background-color: #f4f7f5; 
  min-height: 100vh;
  box-sizing: border-box;
  font-family: 'Inter', -apple-system, sans-serif;
}

.privacy-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  width: 100%;
  max-width: 700px;
}

.monitor-title {
  font-size: 1.875rem;       /* text-3xl */
  font-weight: 700;          /* font-bold */
  color: #196D25;            /* Dein edles Monitor-Tiefgrün */
  text-transform: uppercase; /* uppercase */
  letter-spacing: 0.15em;    /* tracking-widest */
  margin-bottom: 24px;       
  text-align: center;
}
</style>