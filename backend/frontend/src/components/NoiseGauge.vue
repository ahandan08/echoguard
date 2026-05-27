<script setup lang="ts">
import { ref, onMounted, onUnmounted, watch } from "vue";
import * as echarts from "echarts";

const props = defineProps<{
  value: number;
  isConnected: boolean;
}>();
const chartRef = ref<HTMLElement | null>(null);
import { type ECharts } from "echarts";
let chartInstance: ECharts | null = null;
let resizeObserver: ResizeObserver | null = null;
const resizeChart = () => chartInstance?.resize();

const getGaugeColor = (val: number) => {
  if (val >= 80) return '#b53b44';
  if (val >= 60) return '#ba7621';
  return '#1f8a59';
};

let currentGaugeColor = getGaugeColor(props.value);

const getOption = (val: number) => ({
  animation: true,
  animationDuration: 300,
  animationDurationUpdate: 150,
  animationEasingUpdate: 'linear' as any,
  series: [{
    id: 'noise-gauge',
    type: 'gauge',
    startAngle: 200,
    endAngle: -20,
    min: 0,
    max: 120,
    splitNumber: 12,
    radius: '105%',
    center: ['50%', '55%'],
    itemStyle: {
      color: getGaugeColor(val)
    },
    progress: {
      show: true,
      roundCap: true,
      width: 14,
      itemStyle: {
        color: getGaugeColor(val)
      }
    },
    axisLabel: {
      distance: 18,       
      color: '#89958f',
      fontSize: 11,
      fontFamily: 'IBM Plex Mono, monospace'
    },
    pointer: {
      icon: 'path://M2090.36389,615.30999 L2090.36389,615.30999 C2091.48372,615.30999 2092.40383,616.194028 2092.44859,617.312956 L2096.90698,728.755929 C2097.05155,732.369577 2094.2393,735.416212 2090.62566,735.56078 C2090.53845,735.564269 2090.45117,735.566014 2090.36389,735.566014 L2090.36389,735.566014 C2086.74736,735.566014 2083.81557,729.017692 2083.81557,729.017692 C2083.81557,728.930412 2083.81732,728.84314 2083.82081,728.755929 L2088.2792,617.312956 C2088.32396,616.194028 2089.24407,615.30999 2090.36389,615.30999 Z',
      length: '75%', 
      width: 10, 
      offsetCenter: [0, '5%'],
      itemStyle: {
        color: '#17201d'
      }
    },
    axisLine: {
      lineStyle: {
        width: 14,
        color: [
          [1, '#e4e9e1']
        ]
      }
    },
    splitLine: {
      length: 8,
      lineStyle: {
        width: 1.5,
        color: '#cbd5c5'
      }
    },
    axisTick: {
      length: 4,
      lineStyle: {
        width: 1,
        color: '#cbd5c5'
      }
    },
    detail: {
      valueAnimation: false,
      formatter: (v: number) => `{value|${v.toFixed(1)}}{unit| dB}`,
      rich: {
        value: { fontSize: 38, fontWeight: '700', color: '#17201d', fontFamily: 'IBM Plex Mono, monospace' },
        unit: { fontSize: 15, fontWeight: '700', color: '#65716c', fontFamily: 'IBM Plex Sans, sans-serif', padding: [0, 0, -8, 2] }
      },
      offsetCenter: [0, '35%']
    },
    data: [{
      value: val,
      itemStyle: {
        color: getGaugeColor(val)
      }
    }]
  }]
});

watch(() => props.value, (newVal) => {
  if (chartInstance) {
    const nextValue = Number(newVal || 0);
    const nextColor = getGaugeColor(nextValue);

    if (nextColor !== currentGaugeColor) {
      currentGaugeColor = nextColor;
      chartInstance.setOption(getOption(nextValue), {
        notMerge: true,
        lazyUpdate: false
      });
      return;
    }

    chartInstance.setOption({
      series: [{
        id: 'noise-gauge',
        itemStyle: {
          color: nextColor
        },
        progress: {
          itemStyle: {
            color: nextColor
          }
        },
        data: [{
          value: nextValue,
          itemStyle: {
            color: nextColor
          }
        }]
      }]
    }, {
      lazyUpdate: false
    });
  }
});

onMounted(() => {
  if (chartRef.value) {
    chartInstance = echarts.init(chartRef.value);
    currentGaugeColor = getGaugeColor(props.value);
    chartInstance.setOption(getOption(props.value));
    
    if (typeof ResizeObserver !== 'undefined') {
      resizeObserver = new ResizeObserver(resizeChart);
      resizeObserver.observe(chartRef.value);
    } else {
      window.addEventListener('resize', resizeChart);
    }
    
    onUnmounted(() => {
      resizeObserver?.disconnect();
      window.removeEventListener('resize', resizeChart);
      chartInstance?.dispose();
    });
  }
});
</script>

<template>
  <div class="gauge-wrapper flex justify-center items-center">
    <span :class="['gauge-status-dot status-dot', isConnected ? 'online' : 'offline']" aria-hidden="true"></span>
    <div ref="chartRef" class="chart-container"></div>
  </div>
</template>

<style scoped>
.gauge-wrapper { position: relative; width: 100%; height: 280px; }
.chart-container { width: 100%; height: 100%; }
.gauge-status-dot {
  position: absolute;
  right: 10px;
  top: 8px;
  z-index: 2;
}
.gauge-status-dot.online {
  color: var(--eg-green);
}
.gauge-status-dot.offline {
  color: var(--eg-red);
}
</style>
