import { mount } from '@vue/test-utils'
import { describe, it, expect, vi, afterEach } from 'vitest'
import { ref } from 'vue'
import DashboardView from '../../views/DashboardView.vue'

vi.mock('echarts', () => ({
  init: vi.fn(() => ({
    setOption: vi.fn(),
    resize: vi.fn(),
    dispose: vi.fn()
  }))
}))

// Reaktive Variable für den Verbindungsstatus
const mockIsConnected = ref(true)

//  API und WebSockets mocken
vi.mock('@/services/api', () => ({
  useNoiseWebSocket: vi.fn(() => ({
    noiseValue: ref(45),
    noiseData: ref(null),
    isConnected: mockIsConnected,
    connect: vi.fn(),
    disconnect: vi.fn()
  }))
}))

describe('DashboardView.vue - Verbindungstest', () => {
  afterEach(() => {
    vi.clearAllMocks()
    vi.resetModules()
  })

  it('sollte den Status sofort auf Fehlermeldung umstellen, wenn die Verbindung abbricht', async () => {
    const wrapper = mount(DashboardView)

    expect(wrapper.text()).toContain('System Online')
    
    mockIsConnected.value = false
    await wrapper.vm.$nextTick()

    expect(wrapper.text()).toContain('Verbindung unterbrochen')
    expect(wrapper.text()).not.toContain('System Online')
    
    wrapper.unmount()
  })
})