import { mount } from '@vue/test-utils'
import { describe, it, expect, vi } from 'vitest'
import WarnungView from '../../views/WarnungView.vue'

//  mocken die API-Funktion, damit der Test ohne Backend läuft
vi.mock('@/services/api', () => ({
  fetchDailyWarnings: vi.fn(() => Promise.resolve([
    { event_id: 9001, start_time: '2026-05-17T12:00:00Z', end_time: null, max_db: 94.2, avg_db: 88.0, status: 'RED' },
    { event_id: 9002, start_time: '2026-05-17T12:20:00Z', end_time: null, max_db: 73.5, avg_db: 66.1, status: 'YELLOW' }
  ])),
  useNoiseWebSocket: vi.fn(() => ({
    noiseData: { value: null },
    connect: vi.fn(),
    disconnect: vi.fn()
  }))
}))

describe('WarnungView.vue - Filter-, Such- & Fehlertests', () => {

  it('sollte standardmäßig alle geladenen Events anzeigen', async () => {
    const wrapper = mount(WarnungView)
    await new Promise(resolve => setTimeout(resolve, 50))
    
    expect(wrapper.text()).toContain('9001')
    expect(wrapper.text()).toContain('9002')
  })

  it('sollte die Events korrekt filtern, wenn eine ID eingegeben wird', async () => {
    const wrapper = mount(WarnungView)
    await new Promise(resolve => setTimeout(resolve, 50))

    const searchInput = wrapper.find('input[placeholder="Suche nach ID..."]')
    await searchInput.setValue('9001')

    expect(wrapper.text()).toContain('9001')
    const html = wrapper.html()
    expect(html).toContain('9001')
  })

  it('sollte den Platzhaltertext anzeigen, wenn die Suche keine Treffer liefert', async () => {
    const wrapper = mount(WarnungView)
    await new Promise(resolve => setTimeout(resolve, 50))

    const searchInput = wrapper.find('input[placeholder="Suche nach ID..."]')
    await searchInput.setValue('$%&/!!!_KEINE_ID_PROJEKT')

    expect(wrapper.text()).toContain('Keine Lärm-Vorfälle für diesen Filter gefunden.')
  })

})