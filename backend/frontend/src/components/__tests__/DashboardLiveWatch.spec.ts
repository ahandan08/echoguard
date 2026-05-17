import { mount } from '@vue/test-utils'
import { describe, it, expect, vi } from 'vitest'
import { ref } from 'vue'
import DashboardView from '../../views/DashboardView.vue'

// ECharts blockieren
vi.mock('echarts', () => ({
  init: vi.fn(() => ({ setOption: vi.fn(), resize: vi.fn(), dispose: vi.fn() }))
}))

// Reaktiver Datenstrom für den Test
const mockNoiseData = ref<any>(null)

vi.mock('@/services/api', () => ({
  useNoiseWebSocket: vi.fn(() => ({
    noiseValue: ref(40),
    noiseData: mockNoiseData, // Hier füttern wir gleich Testdaten rein
    isConnected: ref(true),
    connect: vi.fn(),
    disconnect: vi.fn()
  }))
}))

describe('DashboardView.vue - Historien-Limitierung', () => {
  it('sollte maximal 10 Einträge in der Historie speichern, um Speicher-Overhead zu vermeiden', async () => {
    const wrapper = mount(DashboardView)

    // Wir simulieren, dass der Sensor nacheinander 12 neue Messwerte schickt
    for (let i = 1; i <= 12; i++) {
      mockNoiseData.value = {
        value: 50 + i,
        status: 'GREEN',
        time: new Date().toISOString()
      }
      // Vue Zeit geben, den Watcher auszuführen
      await wrapper.vm.$nextTick()
    }

    // Wir holen uns die Tabellen-Komponente aus dem Wrapper
    const tableComponent = wrapper.findComponent({ name: 'NoiseGaugeTable' })
    
    // Überprüfung über die Props: Die Liste darf niemals länger als 10 sein
    expect(tableComponent.props('history').length).toBe(10)
  })
})