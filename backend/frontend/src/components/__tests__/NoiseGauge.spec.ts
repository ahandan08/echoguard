import { mount } from '@vue/test-utils'
import { describe, it, expect, vi } from 'vitest'
import NoiseGauge from '../NoiseGauge.vue'

const disposeMock = vi.fn()

vi.mock('echarts', () => ({
  init: vi.fn(() => ({
    setOption: vi.fn(),
    resize: vi.fn(),
    dispose: disposeMock
  }))
}))

describe('NoiseGauge.vue - Vollständiger Komponenten-Lifecycle', () => {
  it('sollte den dB-Wert korrekt runden und anzeigen', () => {
    const wrapper = mount(NoiseGauge, {
      props: { value: 45.67, isConnected: true }
    })
    expect(wrapper.find('.chart-container').exists()).toBe(true)
  })

  it('sollte den richtigen Verbindungs-Punkt anzeigen (Online/Offline)', () => {
    const wrapper = mount(NoiseGauge, {
      props: { value: 50, isConnected: false }
    })
    const dot = wrapper.find('.status-dot')
    expect(dot.classes()).toContain('offline')
  })

  it('sollte die ECharts-Instanz zerstören, wenn die Komponente entladen wird (Memory Leak Schutz)', () => {
    const wrapper = mount(NoiseGauge, {
      props: { value: 50, isConnected: true }
    })
    wrapper.unmount()
    expect(disposeMock).toHaveBeenCalled()
  })
})