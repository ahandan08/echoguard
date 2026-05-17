import { describe, it, expect } from 'vitest'
import router from '../../router/index' 

describe('Vue Router - Routen-Validierung', () => {
  it('sollte alle Kern-Pfade für EchoGuard registriert haben', () => {
    const routes = router.getRoutes()
    
    const paths = routes.map(r => r.path)
    
    expect(paths).toContain('/')
    expect(paths).toContain('/alerts')
    expect(paths).toContain('/help')
    expect(paths).toContain('/impressum')
    expect(paths).toContain('/datenschutz')
  })
})