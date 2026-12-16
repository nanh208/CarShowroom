import { describe, it, expect, beforeEach, vi } from 'vitest'
import { ref } from 'vue'
import { createPinia, setActivePinia } from 'pinia'

function setupDomMocks() {
  const ls = new Map()
  const ss = new Map()
  const docEl = {
    dataset: {},
    style: {
      props: {},
      setProperty(k, v) { this.props[k] = String(v) }
    }
  }
  globalThis.localStorage = {
    getItem: key => (ls.has(key) ? ls.get(key) : null),
    setItem: (key, val) => ls.set(key, String(val)),
    removeItem: key => ls.delete(key),
    clear: () => ls.clear()
  }
  globalThis.sessionStorage = {
    getItem: key => (ss.has(key) ? ss.get(key) : null),
    setItem: (key, val) => ss.set(key, String(val)),
    removeItem: key => ss.delete(key),
    get length() { return ss.size },
    key: idx => Array.from(ss.keys())[idx] ?? null
  }
  globalThis.document = {
    documentElement: docEl,
    title: '',
    querySelector: () => null,
    addEventListener() {},
    removeEventListener() {}
  }
  globalThis.location = { pathname: '/', search: '', hash: '', href: 'http://localhost/' }
  globalThis.history = { state: {}, replaceState() {}, pushState() {} }
  globalThis.window = {
    location: globalThis.location,
    history: globalThis.history,
    addEventListener() {},
    removeEventListener() {},
    scrollTo() {}
  }
  return { ls, ss, docEl }
}

describe('stores/prefs.js wishlist, compare, recent and toast helpers', () => {
  beforeEach(() => {
    setupDomMocks()
    setActivePinia(createPinia())
  })

  it('toggles wishlist items and trims stored fields', async () => {
    const { usePrefs, toasts } = await import('../src/stores/prefs.js')
    const prefs = usePrefs()
    prefs.wish = []
    toasts.length = 0

    prefs.toggleWish({ id: 1, name: 'GT-R R34', price: 350000, grp: 'VEHICLE', extraUnused: 'drop' })
    expect(prefs.isWished(1)).toBe(true)
    expect(prefs.wish[0].extraUnused).toBeUndefined()
    expect(toasts.at(-1).text).toContain('thêm vào danh sách yêu thích')

    prefs.toggleWish({ id: 1, name: 'GT-R R34' })
    expect(prefs.isWished(1)).toBe(false)
    expect(toasts.at(-1).text).toContain('bỏ khỏi danh sách yêu thích')
  })

  it('enforces same-group and 3-item compare limits', async () => {
    const { usePrefs, toasts } = await import('../src/stores/prefs.js')
    const prefs = usePrefs()
    prefs.clearCompare()
    toasts.length = 0

    prefs.toggleCompare({ id: 1, name: 'Car 1', grp: 'VEHICLE' })
    prefs.toggleCompare({ id: 2, name: 'Car 2', grp: 'VEHICLE' })
    prefs.toggleCompare({ id: 9, name: 'Battery', grp: 'ACCESSORY' })
    expect(prefs.compare).toHaveLength(2)
    expect(toasts.at(-1).kind).toBe('error')

    prefs.toggleCompare({ id: 3, name: 'Car 3', grp: 'VEHICLE' })
    prefs.toggleCompare({ id: 4, name: 'Car 4', grp: 'VEHICLE' })
    expect(prefs.compare.map(x => x.id)).toEqual([1, 2, 3])
    expect(toasts.at(-1).text).toContain('tối đa 3')

    prefs.toggleCompare({ id: 2 })
    expect(prefs.compare.map(x => x.id)).toEqual([1, 3])
    prefs.clearCompare()
    expect(prefs.compare).toHaveLength(0)
  })

  it('deduplicates recently viewed products up to 8 entries', async () => {
    const { usePrefs } = await import('../src/stores/prefs.js')
    const prefs = usePrefs()
    prefs.recent = []

    for (let i = 1; i <= 10; i++) {
      prefs.viewed({ id: i, name: `Model ${i}`, grp: 'VEHICLE' })
    }
    expect(prefs.recent).toHaveLength(8)
    expect(prefs.recent[0].id).toBe(10)

    prefs.viewed({ id: 5, name: 'Model 5', grp: 'VEHICLE' })
    expect(prefs.recent[0].id).toBe(5)
    expect(prefs.recent.filter(x => x.id === 5)).toHaveLength(1)
  })

  it('merges local and server preferences on syncFromServer when authenticated', async () => {
    const { ls } = setupDomMocks()
    ls.set('token', 'jwt-123')
    const apiMod = await import('../src/api.js')
    const getSpy = vi.spyOn(apiMod.default, 'get').mockImplementation(url => {
      if (url === '/account/prefs') return Promise.resolve({ data: { wishlist: [2], compare: [2] } })
      if (url === '/public/wishlist') {
        return Promise.resolve({
          data: [
            { id: 1, name: 'Local', grp: 'VEHICLE' },
            { id: 2, name: 'Server', grp: 'VEHICLE' }
          ]
        })
      }
      if (url === '/account/viewed') return Promise.resolve({ data: [{ id: 2, name: 'Server', grp: 'VEHICLE' }] })
      return Promise.resolve({ data: {} })
    })
    const putSpy = vi.spyOn(apiMod.default, 'put').mockResolvedValue({ data: {} })
    const postSpy = vi.spyOn(apiMod.default, 'post').mockResolvedValue({ data: {} })

    const { usePrefs } = await import('../src/stores/prefs.js')
    const prefs = usePrefs()
    prefs.wish = [{ id: 1, name: 'Local', grp: 'VEHICLE' }]
    prefs.compare = [{ id: 1, name: 'Local', grp: 'VEHICLE' }]
    prefs.recent = [{ id: 1, name: 'Local', grp: 'VEHICLE' }]

    await prefs.syncFromServer()
    expect(prefs.wish.map(x => x.id)).toEqual([2, 1])
    expect(prefs.compare.map(x => x.id)).toEqual([2, 1])
    expect(prefs.recent.map(x => x.id)).toEqual([2])

    getSpy.mockRestore()
    putSpy.mockRestore()
    postSpy.mockRestore()
  })
})

describe('stores/theme.js & stores/ui.js', () => {
  beforeEach(() => {
    setupDomMocks()
  })

  it('applies appearance settings and toggles theme cleanly', async () => {
    const themeMod = await import('../src/stores/theme.js')
    const start = themeMod.theme.value
    themeMod.toggleTheme()
    expect(themeMod.theme.value).toBe(start === 'v1' ? 'v2' : 'v1')
    themeMod.toggleTheme()
    expect(themeMod.theme.value).toBe(start)

    expect(themeMod.FONT_STEPS).toEqual([0.9, 1, 1.125, 1.25])
    expect(themeMod.BG_DEFAULT.bgOverlay).toBe(0.78)

    themeMod.applyAppearance({ mode: 'dark', fontScale: 1.125, density: 'compact' })
    expect(themeMod.mode.value).toBe('dark')
    expect(themeMod.fontScale.value).toBe(1.125)
    expect(themeMod.density.value).toBe('compact')
  })

  it('initializes UI drawer and quick-view refs', async () => {
    const ui = await import('../src/stores/ui.js')
    expect(ui.navOpen.value).toBe(false)
    expect(ui.cartOpen.value).toBe(false)
    expect(ui.quickViewId.value).toBeNull()
    ui.quickViewId.value = 42
    expect(ui.quickViewId.value).toBe(42)
  })
})

describe('composables/usePaged.js filtering, sorting and pagination', () => {
  it('filters Vietnamese text ignoring accents, sorts, and pages items', async () => {
    const { usePaged } = await import('../src/composables/usePaged.js')
    const rows = ref([
      { id: 1, name: 'Xe đua Ferrari', price: 500 },
      { id: 2, name: 'Pin sạc LiPo', price: 200 },
      { id: 3, name: 'Xe địa hình Crawler', price: 900 },
      { id: 4, name: 'Mô hình Porsche', price: 700 },
      { id: 5, name: 'Điều khiển Futaba', price: 1200 }
    ])

    const pg = usePaged(rows, {
      size: 2,
      fields: r => [r.name],
      sorts: {
        priceAsc: { label: 'Giá tăng', fn: (a, b) => a.price - b.price },
        priceDesc: { label: 'Giá giảm', fn: (a, b) => b.price - a.price }
      }
    })

    expect(pg.total.value).toBe(5)
    expect(pg.pages.value).toBe(3)
    expect(pg.items.value.map(x => x.id)).toEqual([2, 1])

    pg.page.value = 2
    expect(pg.items.value.map(x => x.id)).toEqual([5])

    pg.sort.value = 'priceDesc'
    expect(pg.items.value.map(x => x.id)).toEqual([2])

    pg.q.value = 'dia hinh'
    await Promise.resolve()
    expect(pg.page.value).toBe(0)
    expect(pg.total.value).toBe(1)
    expect(pg.items.value[0].id).toBe(3)
  })
})

describe('api.js SWR caching, error extraction and 401 handling', () => {
  beforeEach(() => {
    setupDomMocks()
  })

  it('extracts readable error messages from Axios error payloads', async () => {
    const { errMsg } = await import('../src/api.js')
    expect(errMsg(null)).toContain('Có lỗi xảy ra')
    expect(errMsg('Lỗi trực tiếp')).toBe('Lỗi trực tiếp')
    expect(errMsg({ response: { data: 'Không hợp lệ' } })).toBe('Không hợp lệ')
    expect(errMsg({ response: { data: { message: 'Hết tồn kho' } } })).toBe('Hết tồn kho')
    expect(errMsg({ response: { data: { detail: 'Bad request' } } })).toBe('Bad request')
    expect(errMsg({ message: 'Timeout' })).toBe('Timeout')
  })

  it('caches cacheable public GETs and invalidates cache on mutation', async () => {
    const apiMod = await import('../src/api.js')
    const api = apiMod.default
    apiMod.invalidateApiCache()

    const prevAdapter = api.defaults.adapter
    let getCalls = 0
    api.defaults.adapter = async cfg => {
      if ((cfg.method || 'get').toLowerCase() === 'get') getCalls++
      return { data: [{ id: getCalls }], status: 200, statusText: 'OK', headers: {}, config: cfg }
    }

    const first = await api.get('/categories')
    expect(first.status).toBe(200)
    expect(getCalls).toBe(1)

    const cached = await api.get('/categories')
    expect(cached.cached).toBe(true)
    expect(cached.data).toEqual([{ id: 1 }])
    expect(getCalls).toBe(1)

    await api.post('/cart/check', { ok: true })
    const afterMutation = await api.get('/categories')
    expect(afterMutation.cached).toBeUndefined()
    expect(getCalls).toBe(2)
    api.defaults.adapter = prevAdapter
  })

  it('clears token and redirects to login when 401 occurs with stored token', async () => {
    const { ls } = setupDomMocks()
    ls.set('token', 'expired-jwt')
    ls.set('user', '{"id":1}')

    const apiMod = await import('../src/api.js')
    const api = apiMod.default
    const prevAdapter = api.defaults.adapter
    api.defaults.adapter = async cfg => {
      const err = new Error('Unauthorized')
      err.config = cfg
      err.response = { status: 401, data: { message: 'Unauthorized' } }
      throw err
    }

    try {
      await expect(api.get('/account/orders', { noDedupe: true })).rejects.toThrow('Unauthorized')
      expect(localStorage.getItem('token')).toBeNull()
      expect(localStorage.getItem('user')).toBeNull()
      expect(globalThis.location.href).toBe('/login?expired=1')
    } finally {
      api.defaults.adapter = prevAdapter
    }
  })
})

describe('router.js route definitions and navigation guards', () => {
  beforeEach(() => {
    setupDomMocks()
    setActivePinia(createPinia())
  })

  it('registers customer, admin and fallback routes with expected auth metadata', async () => {
    const routerMod = await import('../src/router.js')
    const router = routerMod.default
    const routes = router.getRoutes()
    const byPath = Object.fromEntries(routes.map(r => [r.path, r]))

    expect(byPath['/'].meta.darkHero).toBe(true)
    expect(byPath['/account'].meta.auth).toBe(true)
    expect(byPath['/checkout'].meta.auth).toBeUndefined()
    expect(byPath['/admin'].meta.admin).toBe(true)
    expect(byPath['/admin/bots'].meta.adminOnly).toBe(true)
  })

  it('redirects unauthenticated users from protected routes and enforces adminOnly', async () => {
    const routerMod = await import('../src/router.js')
    const router = routerMod.default
    const { useAuth } = await import('../src/stores/auth.js')
    const auth = useAuth()
    auth.ready = true
    auth.token = null
    auth.user = null

    await router.push('/account')
    expect(router.currentRoute.value.path).toBe('/login')
    expect(router.currentRoute.value.query.redirect).toBe('/account')

    auth.token = 'staff-jwt'
    auth.user = { id: 2, role: 'STAFF' }
    await router.push('/admin/bots')
    expect(router.currentRoute.value.path).toBe('/admin')
  })
})
