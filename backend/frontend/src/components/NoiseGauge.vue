<script setup lang="ts">
import { ref, onMounted, onUnmounted, watch } from "vue";
import * as echarts from "echarts";

const props = defineProps<{
  value: number;
  isConnected: boolean;
}>();
const chartRef = ref<HTMLElement | null>(null);
let chartInstance: echarts.ECharts | null = null;

const getOption = (val: number) => ({
  animation: true,
  animationDuration: 300,
  animationDurationUpdate: 150, // Fast transition to prevent lag in real-time
  animationEasingUpdate: 'linear' as any,
  series: [{
    type: 'gauge',
    startAngle: 200,
    endAngle: -20,
    min: 0,
    max: 120,
    splitNumber: 12,
    radius: '105%',
    center: ['50%', '55%'],
    itemStyle: {
      color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
        { offset: 0, color: '#B3DA49' },   // Ruhig (Lime Green)
        { offset: 0.5, color: '#49982F' }, // Erhöht (Mid Green)
        { offset: 1, color: '#2E6F40' }    // Zu Laut (Dark Green)
      ])
    },
    progress: { show: true, roundCap: true, width: 14 },
    axisLabel: {
      distance: 18,       
      color: '#94a3b8',
      fontSize: 11
    },
    pointer: {
      icon: 'path://M2090.36389,615.30999 L2090.36389,615.30999 C2091.48372,615.30999 2092.40383,616.194028 2092.44859,617.312956 L2096.90698,728.755929 C2097.05155,732.369577 2094.2393,735.416212 2090.62566,735.56078 C2090.53845,735.564269 2090.45117,735.566014 2090.36389,735.566014 L2090.36389,735.566014 C2086.74736,735.566014 2083.81557,732.63423 2083.81557,729.017692 C2083.81557,728.930412 2083.81732,728.84314 2083.82081,728.755929 L2088.2792,617.312956 C2088.32396,616.194028 2089.24407,615.30999 2090.36389,615.30999 Z',
      length: '75%', 
      width: 10, 
      offsetCenter: [0, '5%'],
      itemStyle: {
        color: '#475569'
      }
    },
    axisLine: {
      lineStyle: {
        width: 14,
        color: [
          [1, '#f1f5f9'] // Subtle track background
        ]
      }
    },
    splitLine: {
      length: 8,
      lineStyle: {
        width: 1.5,
        color: '#cbd5e1'
      }
    },
    axisTick: {
      length: 4,
      lineStyle: {
        width: 1,
        color: '#cbd5e1'
      }
    },
    detail: {
      valueAnimation: false, // Turn off value animation to keep it synced with real-time pointer
      formatter: (v: number) => `{value|${v.toFixed(1)}}{unit| dB}`,
      rich: {
        value: { fontSize: 38, fontWeight: '800', color: '#1e293b', fontFamily: 'monospace' },
        unit: { fontSize: 16, fontWeight: '600', color: '#64748b', padding: [0, 0, -8, 2] }
      },
      offsetCenter: [0, '35%']
    },
    data: [{ value: val }]
  }]
});

watch(() => props.value, (newVal) => {
  if (chartInstance) {
    chartInstance.setOption({
      series: [{
        data: [{ value: Number(newVal || 0) }]
      }]
    });
  }
});

onMounted(() => {
  if (chartRef.value) {
    chartInstance = echarts.init(chartRef.value);
    chartInstance.setOption(getOption(props.value));
    
    // Resize observer for reliability
    const resizeObserver = new ResizeObserver(() => {
      chartInstance?.resize();
    });
    resizeObserver.observe(chartRef.value);
    
    onUnmounted(() => {
      resizeObserver.disconnect();
      chartInstance?.dispose();
    });
  }
});
</script>

<template>
  <div class="gauge-wrapper flex justify-center items-center">
    <div ref="chartRef" class="chart-container"></div>
  </div>
</template>

<style scoped>
.gauge-wrapper { position: relative; width: 100%; height: 280px; }
.chart-container { width: 100%; height: 100%; }
</style>