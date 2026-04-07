<script setup lang="ts">
import { ref } from "vue";
import NoiseGauge from "@/components/NoiseGauge.vue"; // Nur die Gauge importieren

const testValue = ref(55);
const isConnected = ref(true);
</script>

<template>
  <div style="padding: 20px;">
    <h1>Gauge Test</h1>
    <NoiseGauge :value="testValue" :isConnected="isConnected" />
  </div>
</template>