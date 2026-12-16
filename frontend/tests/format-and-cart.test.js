import { describe, it, expect, beforeEach, vi } from 'vitest'
import { computed, ref } from 'vue'
import { createPinia, setActivePinia } from 'pinia'
import {
  vnd,
  dt,
  d,
  k,
  ty,
  TYPES,
  catalog,
  loadCatalog,
  isAcc,
  ORDER_STATUS,
  PAY_METHOD,
  PAY_STATUS,
  RETURN_STATUS,
  TICKET_STATUS,
  AUCTION_STATUS,
  VOUCHER_KIND,
  HOTLINE,
  AGES,
  stripPlace,
  toShipCity,
  ago,
  dateLong
} from '../src/format.js'
import { FAQS } from '../src/faqs.js'
import { useProductGallery } from '../src/product-gallery.js'
import { saleTimestamp, flashPhase, countdownParts } from '../src/flash-countdown.js'
import { prepareSavedCart } from '../src/saved-cart-restore.js'

function mockBrowserGlobals() {
  const ls = new Map()
  const ss = new Map()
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
  globalThis.location = { pathname: '/', href: 'http://localhost/' }
  return { ls, ss }
}

describe('format.js currency, number, date and label helpers', () => {
  it('formats Vietnamese currency and compact K / tr amounts', () => {
    expect(vnd(0)).toBe('0đ')
    expect(vnd(null)).toBe('0đ')
    expect(vnd(250000)).toContain('250')
    expect(vnd(250000).endsWith('đ')).toBe(true)

    expect(k(50000)).toBe('50K')
    expect(k(1500000)).toContain('tr')
    expect(ty(2500000)).toBe(k(2500000))
    expect(k(undefined)).toBe('0K')
  })

  it('formats dates and gracefully handles empty inputs', () => {
    expect(dt('')).toBe('')
    expect(dt(null)).toBe('')
    expect(d('')).toBe('')
    expect(dateLong('')).toBe('')

    const iso = '2026-11-20T09:30:00+07:00'
    expect(dt(iso)).toContain('2026')
    expect(d(iso)).toContain('2026')
    expect(dateLong(iso)).toContain('2026')
  })

  it('formats relative Vietnamese timestamps across all buckets', () => {
    expect(ago('')).toBe('')
    const now = Date.now()
    expect(ago(new Date(now - 10_000).toISOString())).toBe('vừa xong')
    expect(ago(new Date(now - 5 * 60_000).toISOString())).toBe('5 phút trước')
    expect(ago(new Date(now - 3 * 3600_000).toISOString())).toBe('3 giờ trước')
    expect(ago(new Date(now - 30 * 3600_000).toISOString())).toBe('hôm qua')
    expect(ago(new Date(now - 5 * 86400_000).toISOString())).toBe('5 ngày trước')
    expect(ago(new Date(now - 45 * 86400_000).toISOString())).toContain('2026')
  })

  it('normalizes Vietnamese province names and maps shipping cities', () => {
    expect(stripPlace('Thành phố Hồ Chí Minh')).toBe('ho chi minh')
    expect(stripPlace('Tỉnh Đồng Nai')).toBe('dong nai')
    expect(stripPlace('TP. Hà Nội')).toBe('ha noi')
    expect(stripPlace('Đà Nẵng')).toBe('da nang')
    expect(stripPlace('')).toBe('')

    const cities = ['Hà Nội', 'TP. Hồ Chí Minh', 'Hải Phòng', 'Tỉnh khác']
    expect(toShipCity('Thành phố Hà Nội', cities)).toBe('Hà Nội')
    expect(toShipCity('Tỉnh Hải Dương', cities)).toBe('Tỉnh khác')
    expect(toShipCity('Thành phố Hồ Chí Minh', cities)).toBe('TP. Hồ Chí Minh')
    expect(toShipCity('', cities)).toBe('')
    expect(toShipCity('Đà Nẵng', ['Hà Nội', 'Hải Phòng'])).toBe('Đà Nẵng')
  })

  it('exposes complete domain lookup tables and accessory predicate', () => {
    expect(isAcc({ grp: 'ACCESSORY' })).toBe(true)
    expect(isAcc({ grp: 'VEHICLE' })).toBe(false)
    expect(isAcc(null)).toBe(false)

    expect(HOTLINE).toBe('1900 6868')
    expect(Object.keys(ORDER_STATUS)).toEqual(['PENDING', 'CONFIRMED', 'SHIPPING', 'COMPLETED', 'CANCELLED', 'RETURNED'])
    expect(Object.keys(PAY_METHOD)).toEqual(['COD', 'ZALOPAY', 'ONEPAY', 'VNPAY', 'MOMO', 'BANK_QR', 'INSTALLMENT'])
    expect(Object.keys(PAY_STATUS)).toEqual(['UNPAID', 'PAID', 'PARTIAL', 'REFUNDED'])
    expect(Object.keys(RETURN_STATUS)).toEqual(['PENDING', 'APPROVED', 'REJECTED', 'REFUNDED'])
    expect(Object.keys(TICKET_STATUS)).toEqual(['OPEN', 'ANSWERED', 'CLOSED'])
    expect(Object.keys(AUCTION_STATUS)).toEqual(['SCHEDULED', 'LIVE', 'ENDED', 'CANCELLED'])
    expect(Object.keys(VOUCHER_KIND)).toEqual(['PERCENT', 'FIXED', 'FREESHIP'])
    expect(AGES[14]).toBe('Từ 14 tuổi')
  })

  it('loads catalog options once unless forced and recovers after failure', async () => {
    mockBrowserGlobals()
    const apiMod = await import('../src/api.js')
    const getSpy = vi.spyOn(apiMod.default, 'get')
      .mockRejectedValue(new Error('network down'))

    await loadCatalog(true)
    expect(catalog.loaded).toBe(false)

    getSpy.mockImplementation(url => {
      if (url === '/categories') return Promise.resolve({ data: [{ code: 'DRIFT', name: 'Xe Drift' }] })
      if (url === '/brands') return Promise.resolve({ data: [{ id: 1, name: 'Tamiya' }] })
      return Promise.resolve({ data: { cities: ['Hải Phòng', 'Hà Nội'], scales: ['1:10', '1:64'] } })
    })

    await loadCatalog(true)
    expect(catalog.loaded).toBe(true)
    expect(TYPES.DRIFT).toBe('Xe Drift')
    expect(catalog.brands).toHaveLength(1)
    expect(catalog.options.scales).toEqual(['1:10', '1:64'])

    const callsBefore = getSpy.mock.calls.length
    await loadCatalog()
    expect(getSpy.mock.calls.length).toBe(callsBefore)
    getSpy.mockRestore()
  })
})

describe('faqs.js dataset integrity', () => {
  it('contains non-empty category, question and answer tuples across topics', () => {
    expect(Array.isArray(FAQS)).toBe(true)
    expect(FAQS.length).toBeGreaterThanOrEqual(10)
    const categories = new Set()
    for (const row of FAQS) {
      expect(row).toHaveLength(3)
      const [cat, q, a] = row
      expect(cat.trim().length).toBeGreaterThan(0)
      expect(q.trim().length).toBeGreaterThan(5)
      expect(a.trim().length).toBeGreaterThan(10)
      categories.add(cat)
    }
    expect(categories.has('Mua hàng')).toBe(true)
    expect(categories.has('Thanh toán')).toBe(true)
    expect(categories.has('Vận chuyển')).toBe(true)
    expect(categories.has('Đổi trả')).toBe(true)
  })
})

describe('cartAdd.js addById helper', () => {
  beforeEach(() => {
    mockBrowserGlobals()
    setActivePinia(createPinia())
  })

  it('adds a simple active product with flash sale pricing and clamps quantity to stock', async () => {
    const apiMod = await import('../src/api.js')
    const { addById } = await import('../src/cartAdd.js')
    const { useCart } = await import('../src/stores/cart.js')

    const getSpy = vi.spyOn(apiMod.default, 'get').mockResolvedValue({
      data: {
        product: { id: 10, name: 'Mini GT R34', active: true, stock: 3, price: 450000, oldPrice: 500000, hasVariants: false, images: ['/img/r34.jpg'] },
        variants: [],
        flash: [{ variantId: null, salePrice: 390000 }]
      }
    })

    const cart = useCart()
    const ok = await addById(10, 5, null, { id: 99, title: 'Combo JDM' })
    expect(ok).toBe(true)
    expect(cart.items).toHaveLength(1)
    expect(cart.items[0]).toMatchObject({
      productId: 10,
      unitPrice: 390000,
      oldPrice: 450000,
      quantity: 3,
      stock: 3,
      flash: true,
      bundleId: 99,
      bundleTitle: 'Combo JDM'
    })
    getSpy.mockRestore()
  })

  it('picks specified variant or cheapest active in-stock variant', async () => {
    const apiMod = await import('../src/api.js')
    const { addById } = await import('../src/cartAdd.js')
    const { useCart } = await import('../src/stores/cart.js')

    const getSpy = vi.spyOn(apiMod.default, 'get').mockResolvedValue({
      data: {
        product: { id: 20, name: 'Traxxas Slash', active: true, stock: 8, price: 7500000, hasVariants: true, images: ['/img/slash.jpg'] },
        variants: [
          { id: 1, name: 'Đỏ', active: true, stock: 0, price: 7000000 },
          { id: 2, name: 'Xanh', active: true, stock: 4, price: 7800000, image: '/img/slash-blue.jpg' },
          { id: 3, name: 'Cam', active: true, stock: 2, price: 7500000, oldPrice: 7900000 }
        ],
        flash: [{ variantId: 2, salePrice: 7200000 }]
      }
    })

    const cart = useCart()
    expect(await addById(20, 1)).toBe(true)
    expect(cart.items[0].variantId).toBe(3)
    expect(cart.items[0].unitPrice).toBe(7500000)

    expect(await addById(20, 2, 2)).toBe(true)
    expect(cart.items[1]).toMatchObject({
      variantId: 2,
      variantName: 'Xanh',
      image: '/img/slash-blue.jpg',
      unitPrice: 7200000,
      oldPrice: 7800000,
      flash: true,
      quantity: 2
    })
    getSpy.mockRestore()
  })

  it('returns false for inactive, out-of-stock or no-available-variant products', async () => {
    const apiMod = await import('../src/api.js')
    const { addById } = await import('../src/cartAdd.js')

    const getSpy = vi.spyOn(apiMod.default, 'get')
      .mockResolvedValueOnce({ data: { product: { id: 1, active: false, stock: 5 } } })
      .mockResolvedValueOnce({ data: { product: { id: 2, active: true, stock: 0 } } })
      .mockResolvedValueOnce({
        data: {
          product: { id: 3, active: true, stock: 5, hasVariants: true },
          variants: [{ id: 11, active: false, stock: 5 }, { id: 12, active: true, stock: 0 }]
        }
      })

    expect(await addById(1)).toBe(false)
    expect(await addById(2)).toBe(false)
    expect(await addById(3)).toBe(false)
    getSpy.mockRestore()
  })
})

describe('product-gallery.js useProductGallery composable', () => {
  it('deduplicates images, wraps step navigation, and syncs unique variant thumbnails', () => {
    const product = ref({ id: 1, images: ['/a.jpg', '/b.jpg', '/a.jpg'] })
    const variants = ref([
      { id: 101, image: '/b.jpg' },
      { id: 102, image: '/c.jpg' },
      { id: 103, image: '/shared.jpg' },
      { id: 104, image: '/shared.jpg' }
    ])
    const variantId = ref(101)
    const variant = computed(() => variants.value.find(v => v.id === variantId.value) || null)
    const quantity = ref(3)

    const gallery = useProductGallery(product, variants, variant, variantId, quantity)
    expect(gallery.imgs.value).toEqual(['/a.jpg', '/b.jpg', '/c.jpg', '/shared.jpg'])
    expect(gallery.curImg.value).toBe('/a.jpg')

    gallery.pickVariant(variants.value[1])
    expect(variantId.value).toBe(102)
    expect(quantity.value).toBe(1)
    expect(gallery.view.value).toBe(2)
    expect(gallery.curImg.value).toBe('/c.jpg')

    gallery.step(1)
    expect(gallery.view.value).toBe(3)
    expect(variantId.value).toBe(102)

    gallery.step(1)
    expect(gallery.view.value).toBe(0)

    gallery.selectThumb('/b.jpg', 1)
    expect(variantId.value).toBe(101)
    expect(gallery.view.value).toBe(1)

    gallery.step(-1)
    expect(gallery.view.value).toBe(0)
  })
})

describe('flash-countdown.js & saved-cart-restore.js edge cases', () => {
  it('parses explicit timezone offsets and pads multi-hour countdowns', () => {
    const ts = saleTimestamp('2026-12-01T10:00:00Z')
    expect(ts).toBe(Date.parse('2026-12-01T10:00:00Z'))
    expect(Number.isNaN(saleTimestamp(''))).toBe(true)

    const parts = countdownParts(100_000 + 3_725_000, 100_000)
    expect(parts).toEqual([
      { label: 'Giờ', value: '01' },
      { label: 'Phút', value: '02' },
      { label: 'Giây', value: '05' }
    ])
    expect(countdownParts(null)).toEqual([
      { label: 'Giờ', value: '00' },
      { label: 'Phút', value: '00' },
      { label: 'Giây', value: '00' }
    ])
    expect(flashPhase([{ flash: { active: false, startTime: '2026-01-01T00:00:00', endTime: '2026-01-02T00:00:00' } }]).status).toBe('empty')
  })

  it('handles 404 products, missing variants, discontinued bundles and non-404 errors', async () => {
    const notFoundErr = Object.assign(new Error('Not Found'), { response: { status: 404 } })
    const res = await prepareSavedCart(
      [
        { isBundle: true, bundleId: 999, name: 'Old Combo', quantity: 1 },
        { productId: 404, name: 'Ghost Item', quantity: 2 },
        { productId: 50, variantId: 77, name: 'Variant Missing', quantity: 1 },
        { productId: 51, name: 'Need Variant', quantity: 1 }
      ],
      {
        getBundles: async () => [],
        getProduct: async id => {
          if (id === 404) throw notFoundErr
          if (id === 50) return { product: { id: 50, active: true, stock: 5, price: 100 }, variants: [{ id: 88, active: true, stock: 5 }] }
          return { product: { id: 51, active: true, stock: 5, hasVariants: true, price: 200 }, variants: [] }
        }
      }
    )

    expect(res.lines).toHaveLength(4)
    expect(res.lines[0].unavailableReason).toBe('Combo không còn được bán')
    expect(res.lines[1].unavailableReason).toBe('Sản phẩm không còn trong danh mục')
    expect(res.lines[2].unavailableReason).toBe('Biến thể đã lưu không còn được bán')
    expect(res.lines[3].unavailableReason).toBe('Vui lòng chọn lại biến thể trước khi thanh toán')
    expect(res.warnings).toHaveLength(4)

    await expect(
      prepareSavedCart([{ productId: 1, quantity: 1 }], {
        getBundles: async () => [],
        getProduct: async () => { throw Object.assign(new Error('Server Error'), { response: { status: 500 } }) }
      })
    ).rejects.toThrow('Server Error')
  })
})
