import { mount } from '@vue/test-utils'
import { describe, it, expect } from 'vitest'
import NoiseGaugeTable from '../NoiseGaugeTable.vue'

describe('NoiseGaugeTable.vue - Gesamte Tabellen-Logik', () => {
  
  it('sollte verschiedene Sensor-Zustände korrekt übersetzen und stylen', async () => {
    const mixedHistory = [
      { value: 42.0, status: 'GREEN', time: '2026-05-17T12:00:00.000Z' },
      { value: 72.5, status: 'YELLOW', time: '2026-05-17T12:05:00.000Z' },
      { value: 98.1, status: 'RED', time: '2026-05-17T12:10:00.000Z' }
    ]

    const wrapper = mount(NoiseGaugeTable, {
      props: {
        history: mixedHistory,
        isConnected: true
      }
    })

   
    expect(wrapper.text()).toContain('Ruhig')
    expect(wrapper.text()).toContain('Erhöht')
    expect(wrapper.text()).toContain('Zu Laut')


    expect(wrapper.text()).toContain('42.0')
    expect(wrapper.text()).toContain('72.5')
    expect(wrapper.text()).toContain('98.1')

    const redValueElement = wrapper.find('.text-rose-600')
    expect(redValueElement.exists()).toBe(true)
    expect(redValueElement.text()).toContain('98.1')
  })

  it('sollte einen Platzhalter anzeigen, wenn noch keine Sensordaten da sind', () => {
    const wrapper = mount(NoiseGaugeTable, {
      props: {
        history: [],
        isConnected: true
      }
    })
    expect(wrapper.text()).toContain('Warte auf Sensordaten...')
  })

  it('sollte mit extremen dB-Werten (0 dB und 150 dB) fehlerfrei umgehen', () => {
    const extremeHistory = [
      { value: 0.0, status: 'GREEN', time: '2026-05-17T12:00:00.000Z' },
      { value: 150.0, status: 'RED', time: '2026-05-17T12:05:00.000Z' }
    ]

    const wrapper = mount(NoiseGaugeTable, {
      props: {
        history: extremeHistory,
        isConnected: true
      }
    })


    expect(wrapper.text()).toContain('0.0')
    expect(wrapper.text()).toContain('150.0')
    
    
    expect(wrapper.text()).toContain('Ruhig')
    expect(wrapper.text()).toContain('Zu Laut')
  })

})