<template>
  <section class="page-shell page-shell-narrow">
    <header class="page-header">
      <div>
        <p class="page-kicker">Legal</p>
        <h1 class="page-title">Datenschutz</h1>
        <p class="page-subtitle">Transparenz zur Verarbeitung von anonymen Pegeldaten im Schulprojekt.</p>
      </div>
    </header>

    <PrivacyCard />
  </section>
</template>

<script setup lang="ts">
import PrivacyCard from "@/components/DatenschutzCard.vue";
</script>
