import { mount } from '@vue/test-utils'
import { describe, it, expect } from 'vitest'
import DatenschutzCard from '../DatenschutzCard.vue'
import ImpressumCard from '../ImpressumCard.vue'

describe('Rechtliche Text-Audits', () => {
  it('DatenschutzCard sollte das ML-Verfahren und DSGVO erwähnen', () => {
    const wrapper = mount(DatenschutzCard, {
      global: { stubs: { 'router-link': true } }
    })
    expect(wrapper.text()).toContain('Machine-Learning-Algorithmen')
    expect(wrapper.text()).toContain('DSGVO Österreich')
    expect(wrapper.text()).not.toContain('**') 
  })

  it('ImpressumCard sollte Kontaktdaten der Schule/Ersteller zeigen', () => {
    const wrapper = mount(ImpressumCard, {
      global: { stubs: { 'router-link': true } }
    })
    expect(wrapper.text()).toContain('Wexstraße 19-23')
    expect(wrapper.text()).toContain('1200 Wien')
    expect(wrapper.text()).toContain('echoguard@support.com')
  })
})