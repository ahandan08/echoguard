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
  series: [{
    type: 'gauge',
    startAngle: 180,
    endAngle: 0,
    min: 0,
    max: 120,
    splitNumber: 12,
    radius: '110%',
    center: ['50%', '65%'],
    itemStyle: { color: '#B3DA49' },
    progress: { show: true, roundCap: true, width: 18 },
    axisLabel: {
      distance: 25,       
      color: '#999',
      fontSize: 13
    },
    pointer: {
      icon: 'path://M2090.36389,615.30999 L2090.36389,615.30999 C2091.48372,615.30999 2092.40383,616.194028 2092.44859,617.312956 L2096.90698,728.755929 C2097.05155,732.369577 2094.2393,735.416212 2090.62566,735.56078 C2090.53845,735.564269 2090.45117,735.566014 2090.36389,735.566014 L2090.36389,735.566014 C2086.74736,735.566014 2083.81557,732.63423 2083.81557,729.017692 C2083.81557,728.930412 2083.81732,728.84314 2083.82081,728.755929 L2088.2792,617.312956 C2088.32396,616.194028 2089.24407,615.30999 2090.36389,615.30999 Z',
      length: '80%', width: 15, offsetCenter: [0, '5%']
    },
    axisLine: {
      lineStyle: {
        width: 18,
        color: [
          [0.33, '#B3DA49'], 
          [0.66, '#49982F'],
          [1, '#2E6F40']     
        ]
      }
    },
    detail: {
      valueAnimation: true,
      formatter: (v: number) => `{value|${v.toFixed(1)}}{unit| dB}`,
      rich: {
        value: { fontSize: 50, fontWeight: 'bold', color: '#777' },
        unit: { fontSize: 20, color: '#999', padding: [0, 0, -20, 5] }
      },
      offsetCenter: [0, '30%']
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
    window.addEventListener('resize', () => chartInstance?.resize());
  }
});
onUnmounted(() => {
  chartInstance?.dispose();
});
</script>

<template>

<div class="gauge-wrapper">

<div ref="chartRef" class="chart-container"></div>

<div :class="['status-dot', isConnected ? 'online' : 'offline']"></div>

</div>

</template>

<style scoped>
.gauge-wrapper { position: relative; width: 100%; height: 350px; }
.chart-container { width: 100%; height: 100%; }
.status-dot {
  position: absolute; top: 10px; right: 10px;
  width: 15px; height: 15px; border-radius: 50%;
}
</style>