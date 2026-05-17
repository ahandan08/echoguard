<template>
  <div class="impressum-page-wrapper">
    <div class="impressum-container">
      
      <h1 class="monitor-title">Impressum</h1>
      
      <ImpressumCard />
      
    </div>
  </div>
</template>

<script setup lang="ts">
import ImpressumCard from '@/components/ImpressumCard.vue'
</script>

<style scoped>
.impressum-page-wrapper {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 40px 20px;
  background-color: #f4f7f5; 
  min-height: 100vh;
  box-sizing: border-box;
  font-family: 'Inter', -apple-system, sans-serif;
}

.impressum-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  width: 100%;
  max-width: 700px;
}

.monitor-title {
  font-size: 1.875rem;       
  font-weight: 700;        
  color: #196D25;            
  text-transform: uppercase; 
  letter-spacing: 0.1em;    
  margin-bottom: 24px;       
  text-align: center;
}
</style>